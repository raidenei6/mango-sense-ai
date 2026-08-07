package com.example.mangosenseai.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.mangosenseai.models.*
import com.example.mangosenseai.network.ApiService
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

class MangoRepository(private val context: Context) {
    private val apiService = ApiService.create()
    private val firestore = FirebaseFirestore.getInstance()

    fun getRecords(): Flow<List<MangoRecord>> = callbackFlow {
        val subscription = firestore.collection("mango_records")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val records = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        MangoRecord(
                            id = doc.id,
                            image = doc.getString("imageUrl") ?: "",
                            ripeness = Ripeness.fromLabel(doc.getString("ripeness") ?: ""),
                            grade = Grade.fromLabel(doc.getString("grade") ?: ""),
                            size = Size.fromLabel(doc.getString("size") ?: ""),
                            confidence = (doc.get("confidence") as? Number)?.toFloat() ?: 0f,
                            width = "",
                            height = "",
                            area = "",
                            diameter = "",
                            predictionTime = "",
                            apiTime = "",
                            modelVersion = "",
                            timestamp = doc.getDate("timestamp") ?: java.util.Date()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                trySend(records)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun uploadAndSave(uri: Uri, record: MangoRecord): Result<Unit> {
        return try {
            val file = getFileFromUri(uri) ?: return Result.failure(Exception("Failed to get file from URI"))
            
            // 1. Upload to FastAPI -> Cloudinary
            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
            
            val response = apiService.uploadImage(body)
            
            if (response.success && response.data != null) {
                val imageUrl = response.data.url
                
                // 2. Save to Firestore
                val recordData = hashMapOf(
                    "imageUrl" to imageUrl,
                    "ripeness" to record.ripeness.label,
                    "grade" to record.grade.label,
                    "size" to record.size.label,
                    "confidence" to record.confidence,
                    "timestamp" to record.timestamp
                )
                
                firestore.collection("mango_records")
                    .add(recordData)
                    .await()
                
                Result.success(Unit)
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Log.e("MangoRepository", "Error in uploadAndSave", e)
            Result.failure(e)
        }
    }

    private fun getFileFromUri(uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val file = File(context.cacheDir, "upload_image_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file
        } catch (e: Exception) {
            null
        }
    }
}
