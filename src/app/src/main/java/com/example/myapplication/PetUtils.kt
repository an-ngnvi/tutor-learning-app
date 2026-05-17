package com.example.myapplication

import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object PetUtils {

    const val MAX_LEVEL = 7

    fun getExpForNextLevel(level: Int): Int {
        if (level >= MAX_LEVEL) return 0
        return (level + 1) * 100
    }

    fun addExp(userId: String, expToAdd: Int) {
        val db = FirebaseFirestore.getInstance()
        val petRef = db.collection("user_pets").document(userId)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(petRef)
            val pet = snapshot.toObject(Pet::class.java)
            if (pet != null && pet.level < MAX_LEVEL) {
                var currentExp = pet.exp + expToAdd
                var currentLevel = pet.level

                var expForNext = getExpForNextLevel(currentLevel)

                while (expForNext > 0 && currentExp >= expForNext && currentLevel < MAX_LEVEL) {
                    currentExp -= expForNext
                    currentLevel++
                    expForNext = getExpForNextLevel(currentLevel)
                }

                if (currentLevel >= MAX_LEVEL) {
                    currentExp = 0 // Cap EXP at max level
                }

                transaction.update(petRef, mapOf(
                    "level" to currentLevel,
                    "exp" to currentExp // Lưu ý: 'exp' trong Pet là Int, đảm bảo không lưu dạng Double nếu không muốn crash khi đọc
                ))
            }
        }.addOnFailureListener {
            // Handle failure
        }
    }
}
