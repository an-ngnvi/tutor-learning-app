package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.FieldValue

open class BaseActivity : AppCompatActivity() {

    private var challengeListener: ListenerRegistration? = null
    private val db = FirebaseFirestore.getInstance()
    private var currentUserId: String? = null
    private var activeChallengeDialog: AlertDialog? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    }

    override fun onResume() {
        super.onResume()
        if (currentUserId != null) {
            setupChallengeListener()
        }
    }

    override fun onPause() {
        super.onPause()
        challengeListener?.remove()
        activeChallengeDialog?.dismiss()
    }

    private fun setupChallengeListener() {
        challengeListener?.remove()
        
        val challengeRef = db.collection("users").document(currentUserId!!).collection("challenges")
        challengeListener = challengeRef.addSnapshotListener { snapshots, e ->
            if (e != null) {
                Log.w("BaseActivity", "Listen failed.", e)
                return@addSnapshotListener
            }

            for (dc in snapshots!!.documentChanges) {
                val challenge = dc.document.toObject(Challenge::class.java)
                val challengeId = dc.document.id
                
                when (dc.type) {
                    DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> {
                        when (challenge.status) {
                            "pending" -> {
                                showChallengeDialog(challenge, challengeId)
                            }
                            "accepted" -> {
                                challenge.matchId?.let { navigateToFriendMatch(it) }
                                dc.document.reference.delete()
                            }
                            "rejected" -> {
                                Toast.makeText(this, "Đối thủ đã từ chối lời mời.", Toast.LENGTH_LONG).show()
                                dc.document.reference.delete()
                            }
                        }
                    }
                    DocumentChange.Type.REMOVED -> {}
                }
            }
        }
    }

    private fun showChallengeDialog(challenge: Challenge, challengeDocId: String) {
        if (activeChallengeDialog != null && activeChallengeDialog!!.isShowing) {
            return
        }

        activeChallengeDialog = AlertDialog.Builder(this)
            .setTitle("Lời mời thách đấu!")
            .setMessage("${challenge.challengerName} muốn thách đấu bạn với mức cược ${challenge.betAmount} xu. Bạn có đồng ý không?")
            .setPositiveButton("Đồng ý") { dialog, _ ->
                acceptChallenge(challenge, challengeDocId)
                dialog.dismiss()
            }
            .setNegativeButton("Từ chối") { dialog, _ ->
                rejectChallenge(challenge, challengeDocId)
                dialog.dismiss()
            }
            .setCancelable(false)
            .show()
    }

    private fun acceptChallenge(challenge: Challenge, challengeDocId: String) {
        val opponentId = challenge.challengerId
        val myId = currentUserId!!
        
        val matchRef = db.collection("friend_matches").document()
        val newMatch = FriendMatch(
            playerIds = listOf(myId, opponentId),
            betAmount = challenge.betAmount,
            scores = mapOf(myId to -1L, opponentId to -1L),
            status = "pending"
        )

        db.runTransaction { transaction ->
            val opponentChallengeRef = db.collection("users").document(opponentId).collection("challenges").document(myId)
            transaction.update(opponentChallengeRef, "status", "accepted", "matchId", matchRef.id)

            transaction.set(matchRef, newMatch)
            
            val myChallengeRef = db.collection("users").document(myId).collection("challenges").document(challengeDocId)
            transaction.delete(myChallengeRef)

            null
        }.addOnSuccessListener {
            navigateToFriendMatch(matchRef.id)
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Không thể bắt đầu trận đấu: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun rejectChallenge(challenge: Challenge, challengeDocId: String) {
        val opponentChallengeRef = db.collection("users").document(challenge.challengerId).collection("challenges").document(currentUserId!!)
        opponentChallengeRef.update("status", "rejected")

        val myChallengeRef = db.collection("users").document(currentUserId!!).collection("challenges").document(challengeDocId)
        myChallengeRef.delete()
    }
    
    private fun navigateToFriendMatch(matchId: String) {
        val intent = Intent(this, RealTalkActivity::class.java).apply {
            putExtra("IS_ARENA_MODE", true)
            putExtra("IS_FRIEND_MATCH", true)
            putExtra("FRIEND_MATCH_ID", matchId)
            putExtra("TOPIC_NAME", "Daily Life") 
        }
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
    }
}
