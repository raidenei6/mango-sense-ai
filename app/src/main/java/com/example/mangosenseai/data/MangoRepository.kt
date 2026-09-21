package com.example.mangosenseai.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import com.example.mangosenseai.models.*
import com.example.mangosenseai.network.ApiService
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.util.*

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
                            variety = doc.getString("variety") ?: "",
                            lengthCm = doc.getString("length_cm") ?: "",
                            widthCm = doc.getString("width_cm") ?: "",
                            confidence = (doc.get("confidence") as? Number)?.toFloat() ?: 0f,
                            width = "",
                            height = "",
                            area = "",
                            diameter = "",
                            predictionTime = "",
                            apiTime = "",
                            modelVersion = "",
                            timestamp = doc.getDate("timestamp") ?: Date()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()

                trySend(records)
            }
        awaitClose { subscription.remove() }
    }

    suspend fun classifyImage(uri: Uri): Result<MangoRecord> {
        return try {
            val file = getCompressedFileFromUri(uri) ?: return Result.failure(Exception("Failed to process image"))
            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
            val body = MultipartBody.Part.createFormData("file", file.name, requestFile)
            
            val response = apiService.classifyImage(body)
            
            if (response.success && response.data != null) {
                val data = response.data
                val topLabel = data.top ?: ""
                val confidence = (data.confidence ?: 0f) * 100f
                
                val ripeness = when {
                    topLabel.contains("unripe", ignoreCase = true) -> Ripeness.Unripe
                    topLabel.contains("partially", ignoreCase = true) -> Ripeness.PartiallyRipe
                    topLabel.contains("overripe", ignoreCase = true) -> Ripeness.Overripe
                    else -> Ripeness.Ripe
                }

                Result.success(
                    MangoRecord(
                        id = UUID.randomUUID().toString(),
                        image = uri.toString(),
                        ripeness = ripeness,
                        grade = Grade.GradeA,
                        size = Size.Medium,
                        variety = "Unknown",
                        lengthCm = "--",
                        widthCm = "--",
                        confidence = confidence,
                        width = "",
                        height = "",
                        area = "",
                        diameter = "",
                        predictionTime = "0.5s",
                        apiTime = "0.3s",
                        modelVersion = "v2.4.1",
                        timestamp = Date()
                    )
                )
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Log.e("MangoRepository", "Error in classifyImage", e)
            Result.failure(e)
        }
    }

    suspend fun uploadAndSave(uri: Uri, record: MangoRecord): Result<Unit> {
        return try {
            val file = getCompressedFileFromUri(uri) ?: return Result.failure(Exception("Failed to process image"))
            
            // 1. Upload to FastAPI -> Cloudinary
            val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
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
                    "variety" to record.variety,
                    "length_cm" to record.lengthCm,
                    "width_cm" to record.widthCm,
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

    private fun getCompressedFileFromUri(uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            // Resize if too large (max 1024px)
            val maxDimension = 1024
            val width = originalBitmap.width
            val height = originalBitmap.height
            
            val resizedBitmap = if (width > maxDimension || height > maxDimension) {
                val scale = maxDimension.toFloat() / Math.max(width, height)
                val matrix = Matrix().apply { postScale(scale, scale) }
                Bitmap.createBitmap(originalBitmap, 0, 0, width, height, matrix, true)
            } else {
                originalBitmap
            }

            val file = File(context.cacheDir, "compressed_upload_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            outputStream.flush()
            outputStream.close()

            if (resizedBitmap != originalBitmap) {
                resizedBitmap.recycle()
            }
            originalBitmap.recycle()

            file
        } catch (e: Exception) {
            Log.e("MangoRepository", "Image compression failed", e)
            null
        }
    }
}
