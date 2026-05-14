package com.nammashaale.inventory.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.nammashaale.inventory.data.db.dao.UserDao
import com.nammashaale.inventory.data.local.UserPreferences
import com.nammashaale.inventory.data.model.User
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val userDao: UserDao,
    private val userPreferences: UserPreferences
) {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun registerUser(user: User) {
        // 1. Create user in Firebase Auth
        auth.createUserWithEmailAndPassword(user.email, user.password).await()
        
        // 2. Save additional details in Firestore
        val userMap = mapOf(
            "username" to user.username,
            "email" to user.email,
            "teacherId" to user.teacherId,
            "profilePictureUri" to user.profilePictureUri
        )
        firestore.collection("users").document(user.username).set(userMap).await()
        
        // 3. Keep local copy for offline support
        userDao.registerUser(user)
    }

    suspend fun loginWithUsername(username: String, pass: String): User? {
        // 1. Find email from Firestore using username
        val doc = firestore.collection("users").document(username).get().await()
        if (!doc.exists()) return null
        
        val email = doc.getString("email") ?: return null
        
        // 2. Sign in with Firebase Auth using the found email
        val result = auth.signInWithEmailAndPassword(email, pass).await()
        if (result.user == null) return null

        val user = User(
            username = username,
            email = email,
            teacherId = doc.getString("teacherId") ?: "",
            password = pass,
            profilePictureUri = doc.getString("profilePictureUri")
        )
        // Sync to local
        userDao.registerUser(user)
        return user
    }

    suspend fun getUserByUsername(username: String): User? = userDao.getUserByUsername(username)

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
        // Also update firestore
        val userMap = mapOf(
            "email" to user.email,
            "teacherId" to user.teacherId,
            "profilePictureUri" to user.profilePictureUri
        )
        firestore.collection("users").document(user.username).update(userMap).await()
    }
    
    val loggedInUsername = userPreferences.loggedInUsername
    suspend fun saveSession(username: String) = userPreferences.saveUsername(username)
    suspend fun clearSession() {
        auth.signOut()
        userPreferences.clearSession()
    }
}
