package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object FirebaseService {
    private const val TAG = "FirebaseService"

    fun initialize(context: Context) {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                val app = try {
                    FirebaseApp.initializeApp(context.applicationContext)
                } catch (e: Exception) {
                    null
                }
                
                if (app == null || FirebaseApp.getApps(context).isEmpty()) {
                    val options = FirebaseOptions.Builder()
                        .setApplicationId("1:700253701078:android:bodhikij0123456")
                        .setApiKey("AIzaSyDummyKeyForBodhikijSabhaFirebaseApp")
                        .setProjectId("bodhikijsabha-app")
                        .build()
                    FirebaseApp.initializeApp(context.applicationContext, options)
                    Log.i(TAG, "FirebaseApp initialized with default fallback options")
                } else {
                    Log.i(TAG, "FirebaseApp initialized successfully")
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "FirebaseApp initialization status: ${e.message}")
        }
    }

    val auth: FirebaseAuth?
        get() {
            return try {
                FirebaseAuth.getInstance()
            } catch (e: Throwable) {
                Log.w(TAG, "FirebaseAuth status: ${e.message}")
                null
            }
        }

    val db: FirebaseFirestore?
        get() {
            return try {
                FirebaseFirestore.getInstance()
            } catch (e: Throwable) {
                Log.w(TAG, "FirebaseFirestore status: ${e.message}")
                null
            }
        }

    val currentUser: FirebaseUser?
        get() = auth?.currentUser

    val isFirebaseAvailable: Boolean
        get() = auth != null && db != null

    // === User Profile Sync ===
    suspend fun saveUserProfile(userId: String, name: String, email: String, role: String): Boolean {
        return try {
            val firestore = db ?: return false
            val userMap = hashMapOf(
                "userId" to userId,
                "name" to name,
                "email" to email,
                "role" to role,
                "lastLogin" to System.currentTimeMillis()
            )
            firestore.collection("users").document(userId).set(userMap).await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving user profile to Firestore: ${e.message}")
            false
        }
    }

    // === Sync Bookmarks to Firestore ===
    suspend fun syncBookmarkToFirestore(userId: String, bookmark: BookmarkEntity): Boolean {
        return try {
            val firestore = db ?: return false
            firestore.collection("users")
                .document(userId)
                .collection("bookmarks")
                .document(bookmark.id)
                .set(bookmark)
                .await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing bookmark: ${e.message}")
            false
        }
    }

    suspend fun deleteBookmarkFromFirestore(userId: String, bookmarkId: String): Boolean {
        return try {
            val firestore = db ?: return false
            firestore.collection("users")
                .document(userId)
                .collection("bookmarks")
                .document(bookmarkId)
                .delete()
                .await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting bookmark: ${e.message}")
            false
        }
    }

    suspend fun fetchBookmarksFromFirestore(userId: String): List<BookmarkEntity> {
        return try {
            val firestore = db ?: return emptyList()
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("bookmarks")
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    BookmarkEntity(
                        id = doc.getString("id") ?: doc.id,
                        docId = (doc.getLong("docId") ?: 1L).toInt(),
                        title = doc.getString("title") ?: "",
                        content = doc.getString("content") ?: "",
                        category = doc.getString("category") ?: "ทั่วไป",
                        timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching bookmarks from Firestore: ${e.message}")
            emptyList()
        }
    }

    // === Sync Notes to Firestore ===
    suspend fun syncNoteToFirestore(userId: String, note: NoteEntity): Boolean {
        return try {
            val firestore = db ?: return false
            val noteIdStr = if (note.id != 0L) note.id.toString() else System.currentTimeMillis().toString()
            firestore.collection("users")
                .document(userId)
                .collection("notes")
                .document(noteIdStr)
                .set(note)
                .await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing note: ${e.message}")
            false
        }
    }

    suspend fun fetchNotesFromFirestore(userId: String): List<NoteEntity> {
        return try {
            val firestore = db ?: return emptyList()
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("notes")
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    NoteEntity(
                        id = doc.getLong("id") ?: 0L,
                        title = doc.getString("title") ?: "",
                        content = doc.getString("content") ?: "",
                        relatedTopic = doc.getString("relatedTopic") ?: "",
                        timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching notes from Firestore: ${e.message}")
            emptyList()
        }
    }

    // === Sync Precept Logs to Firestore ===
    suspend fun syncPreceptLogToFirestore(userId: String, preceptLog: PreceptLogEntity): Boolean {
        return try {
            val firestore = db ?: return false
            firestore.collection("users")
                .document(userId)
                .collection("precept_logs")
                .document(preceptLog.dateIso)
                .set(preceptLog)
                .await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing precept log: ${e.message}")
            false
        }
    }

    suspend fun fetchPreceptLogsFromFirestore(userId: String): List<PreceptLogEntity> {
        return try {
            val firestore = db ?: return emptyList()
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("precept_logs")
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    PreceptLogEntity(
                        dateIso = doc.getString("dateIso") ?: doc.id,
                        preceptCount = (doc.getLong("preceptCount") ?: 5L).toInt(),
                        p1Kept = doc.getBoolean("p1Kept") ?: true,
                        p2Kept = doc.getBoolean("p2Kept") ?: true,
                        p3Kept = doc.getBoolean("p3Kept") ?: true,
                        p4Kept = doc.getBoolean("p4Kept") ?: true,
                        p5Kept = doc.getBoolean("p5Kept") ?: true,
                        p6Kept = doc.getBoolean("p6Kept") ?: true,
                        p7Kept = doc.getBoolean("p7Kept") ?: true,
                        p8Kept = doc.getBoolean("p8Kept") ?: true,
                        reflectionText = doc.getString("reflectionText") ?: "",
                        timestamp = doc.getLong("timestamp") ?: System.currentTimeMillis()
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching precept logs from Firestore: ${e.message}")
            emptyList()
        }
    }
}
