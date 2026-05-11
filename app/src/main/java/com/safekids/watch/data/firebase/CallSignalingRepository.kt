package com.safekids.watch.data.firebase

import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.safekids.watch.data.model.CallInviteFields
import com.safekids.watch.data.model.CallSessionFields
import com.safekids.watch.data.model.FirestorePaths
import com.safekids.watch.data.model.IceCandidateFields
import com.safekids.watch.data.model.WatchCallRequestFields
import com.safekids.watch.model.CallInvite
import com.safekids.watch.model.WatchCallRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import org.webrtc.IceCandidate
import java.util.UUID

private const val COL_ICE_FROM_CALLER = "ice_from_caller"
private const val COL_ICE_FROM_CALLEE = "ice_from_callee"

class CallSignalingRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {

    private fun inviteRef(childId: String) =
        firestore
            .collection(FirestorePaths.CHILDREN)
            .document(childId)
            .collection(FirestorePaths.CALL_INVITE_COLL)
            .document(FirestorePaths.CALL_INVITE_DOC_ID)

    private fun callRef(parentId: String, callId: String) =
        firestore
            .collection(FirestorePaths.PARENTS)
            .document(parentId)
            .collection(FirestorePaths.CALLS)
            .document(callId)

    private fun watchCallRequestRef(parentId: String) =
        firestore
            .collection(FirestorePaths.PARENTS)
            .document(parentId)
            .collection(FirestorePaths.WATCH_CALL_REQUEST_COLL)
            .document(FirestorePaths.WATCH_CALL_REQUEST_DOC_ID)

    suspend fun createCallAndInvite(parentId: String, childId: String, type: String): CallInvite {
        val callId = UUID.randomUUID().toString()
        val nowMs = System.currentTimeMillis()
        callRef(parentId, callId)
            .set(
                hashMapOf(
                    CallSessionFields.PARENT_ID to parentId,
                    CallSessionFields.CHILD_ID to childId,
                    CallSessionFields.TYPE to type,
                    CallSessionFields.STATE to CallSessionFields.STATE_OFFERING,
                    CallSessionFields.CREATED_AT to FieldValue.serverTimestamp(),
                ),
            )
            .await()
        inviteRef(childId)
            .set(
                hashMapOf(
                    CallInviteFields.PARENT_ID to parentId,
                    CallInviteFields.CALL_ID to callId,
                    CallInviteFields.TYPE to type,
                    CallInviteFields.CLIENT_TIME_MS to nowMs,
                ),
            )
            .await()
        return CallInvite(
            parentId = parentId,
            callId = callId,
            type = type,
            clientTimeMs = nowMs,
        )
    }

    suspend fun setAnswerSdp(parentId: String, callId: String, sdp: String) {
        callRef(parentId, callId).update(CallSessionFields.ANSWER_SDP, sdp).await()
    }

    suspend fun setOfferSdp(parentId: String, callId: String, sdp: String) {
        callRef(parentId, callId).update(CallSessionFields.OFFER_SDP, sdp).await()
    }

    suspend fun markEnded(parentId: String, callId: String) {
        callRef(parentId, callId).update(CallSessionFields.STATE, CallSessionFields.STATE_ENDED).await()
    }

    suspend fun clearInvite(childId: String) {
        inviteRef(childId).delete().await()
    }

    suspend fun clearWatchCallRequest(parentId: String) {
        watchCallRequestRef(parentId).delete().await()
    }

    suspend fun addIceCandidate(
        parentId: String,
        callId: String,
        fromCaller: Boolean,
        candidate: IceCandidate,
    ) {
        val coll = if (fromCaller) COL_ICE_FROM_CALLER else COL_ICE_FROM_CALLEE
        val map = hashMapOf<String, Any>(
            IceCandidateFields.SDP to candidate.sdp,
            IceCandidateFields.SDP_M_LINE_INDEX to candidate.sdpMLineIndex,
        )
        candidate.sdpMid?.let { map[IceCandidateFields.SDP_MID] = it }
        callRef(parentId, callId)
            .collection(coll)
            .document(UUID.randomUUID().toString())
            .set(map)
            .await()
    }

    fun listenInvite(childId: String): Flow<CallInvite?> = callbackFlow {
        val reg = inviteRef(childId).addSnapshotListener { snap, e ->
            if (e != null || snap == null || !snap.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            val parentId = snap.getString(CallInviteFields.PARENT_ID).orEmpty()
            val callId = snap.getString(CallInviteFields.CALL_ID).orEmpty()
            val type = snap.getString(CallInviteFields.TYPE).orEmpty()
            val clientMs = snap.getLong(CallInviteFields.CLIENT_TIME_MS) ?: 0L
            trySend(
                if (parentId.isBlank() || callId.isBlank()) null
                else CallInvite(parentId, callId, type, clientMs),
            )
        }
        awaitClose { reg.remove() }
    }

    fun listenOfferSdp(parentId: String, callId: String): Flow<String?> = callbackFlow {
        val reg = callRef(parentId, callId).addSnapshotListener { snap, e ->
            if (e != null || snap == null || !snap.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            trySend(snap.getString(CallSessionFields.OFFER_SDP)?.takeIf { it.isNotBlank() })
        }
        awaitClose { reg.remove() }
    }

    fun listenAnswerSdp(parentId: String, callId: String): Flow<String?> = callbackFlow {
        val reg = callRef(parentId, callId).addSnapshotListener { snap, e ->
            if (e != null || snap == null || !snap.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            trySend(snap.getString(CallSessionFields.ANSWER_SDP)?.takeIf { it.isNotBlank() })
        }
        awaitClose { reg.remove() }
    }

    fun listenCallEnded(parentId: String, callId: String): Flow<Boolean> = callbackFlow {
        val reg = callRef(parentId, callId).addSnapshotListener { snap, e ->
            if (e != null || snap == null || !snap.exists()) {
                trySend(true)
                return@addSnapshotListener
            }
            trySend(snap.getString(CallSessionFields.STATE) == CallSessionFields.STATE_ENDED)
        }
        awaitClose { reg.remove() }
    }

    fun listenWatchCallRequest(parentId: String): Flow<WatchCallRequest?> = callbackFlow {
        val reg = watchCallRequestRef(parentId).addSnapshotListener { snap, e ->
            if (e != null || snap == null || !snap.exists()) {
                trySend(null)
                return@addSnapshotListener
            }
            val childId = snap.getString(WatchCallRequestFields.CHILD_ID).orEmpty()
            val type = snap.getString(WatchCallRequestFields.TYPE).orEmpty()
            val clientTimeMs = snap.getLong(WatchCallRequestFields.CLIENT_TIME_MS) ?: 0L
            trySend(
                if (childId.isBlank() || type.isBlank()) null
                else WatchCallRequest(
                    parentId = parentId,
                    childId = childId,
                    type = type,
                    clientTimeMs = clientTimeMs,
                ),
            )
        }
        awaitClose { reg.remove() }
    }

    fun attachRemoteIceListener(
        parentId: String,
        callId: String,
        calleeSide: Boolean,
        onCandidate: (IceCandidate) -> Unit,
    ): ListenerRegistration {
        val coll = if (calleeSide) COL_ICE_FROM_CALLER else COL_ICE_FROM_CALLEE
        return callRef(parentId, callId)
            .collection(coll)
            .addSnapshotListener { snap, e ->
                if (e != null || snap == null) return@addSnapshotListener
                for (dc in snap.documentChanges) {
                    if (dc.type != DocumentChange.Type.ADDED) continue
                    val d = dc.document
                    val sdp = d.getString(IceCandidateFields.SDP) ?: continue
                    val mid = d.getString(IceCandidateFields.SDP_MID)
                    val idx = d.getLong(IceCandidateFields.SDP_M_LINE_INDEX)?.toInt() ?: 0
                    onCandidate(IceCandidate(mid, idx, sdp))
                }
            }
    }
}
