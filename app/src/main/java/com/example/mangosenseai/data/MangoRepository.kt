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

class NonMangoException(message: String = "No mango detected.") : Exception(message)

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
                        val varietyConf = (doc.get("variety_confidence") as? Number)?.toFloat() ?: 0f
                        val ripenessConf = (doc.get("ripeness_confidence") as? Number)?.toFloat() ?: 0f
                        val gradeConf = (doc.get("grade_confidence") as? Number)?.toFloat() ?: 0f
                        val sizeConf = (doc.get("size_confidence") as? Number)?.toFloat() ?: 0f
                        val storedConf = (doc.get("confidence") as? Number)?.toFloat() ?: (varietyConf * 100f)

                        MangoRecord(
                            id = doc.id,
                            image = doc.getString("imageUrl") ?: "",
                            ripeness = Ripeness.fromLabel(doc.getString("ripeness") ?: ""),
                            grade = Grade.fromLabel(doc.getString("grade") ?: ""),
                            size = Size.fromLabel(doc.getString("size") ?: ""),
                            variety = doc.getString("variety") ?: "",
                            lengthCm = doc.getString("length_cm") ?: "",
                            widthCm = doc.getString("width_cm") ?: "",
                            confidence = storedConf,
                            varietyConfidence = varietyConf,
                            ripenessConfidence = ripenessConf,
                            gradeConfidence = gradeConf,
                            sizeConfidence = sizeConf,
                            width = "",
                            height = "",
                            area = "",
                            diameter = "",
                            predictionTime = doc.getString("prediction_time") ?: "0.5s",
                            apiTime = doc.getString("api_time") ?: "0.3s",
                            modelVersion = "v2.4.1",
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
            
            val startTimeMs = System.currentTimeMillis()
            val response = apiService.classifyImage(body)
            val endTimeMs = System.currentTimeMillis()
            val elapsedSec = (endTimeMs - startTimeMs) / 1000.0
            val formattedTime = String.format(Locale.US, "%.2fs", elapsedSec)
            
            if (response.success && response.data != null && response.data.isMango != false) {
                val data = response.data
                val ripeness = Ripeness.fromLabel(data.ripeness)
                val grade = Grade.fromLabel(data.grade)
                val size = Size.fromLabel(data.size)
                
                val lengthFormatted = String.format(Locale.US, "%.1f", data.lengthCm)
                val widthFormatted = String.format(Locale.US, "%.1f", data.widthCm)
                val overallConfidence = data.varietyConfidence * 100f

                Result.success(
                    MangoRecord(
                        id = UUID.randomUUID().toString(),
                        image = uri.toString(),
                        ripeness = ripeness,
                        grade = grade,
                        size = size,
                        variety = data.variety,
                        lengthCm = lengthFormatted,
                        widthCm = widthFormatted,
                        confidence = overallConfidence,
                        varietyConfidence = data.varietyConfidence,
                        ripenessConfidence = data.ripenessConfidence,
                        gradeConfidence = data.gradeConfidence,
                        sizeConfidence = data.sizeConfidence,
                        width = "$widthFormatted cm",
                        height = "$lengthFormatted cm",
                        area = "",
                        diameter = "",
                        predictionTime = formattedTime,
                        apiTime = formattedTime,
                        modelVersion = "v2.4.1",
                        timestamp = Date()
                    )
                )
            } else if (response.data?.isMango == false || response.message.contains("No mango", ignoreCase = true)) {
                val msg = if (response.message.isNotBlank()) response.message else "No mango detected. Please capture a mango and try again."
                Result.failure(NonMangoException(msg))
            } else {
                Result.failure(Exception(response.message))
            }
        } catch (e: Exception) {
            Log.e("MangoRepository", "Error in classifyImage", e)
            val friendlyError = when {
                e is NonMangoException -> e
                e is com.google.gson.stream.MalformedJsonException || e.message?.contains("JsonReader") == true -> {
                    Exception("Server returned non-JSON response (HTML). Please check Vercel Deployment Protection settings.")
                }
                else -> e
            }
            Result.failure(friendlyError)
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
                    "ripeness_confidence" to record.ripenessConfidence,
                    "grade" to record.grade.label,
                    "grade_confidence" to record.gradeConfidence,
                    "size" to record.size.label,
                    "size_confidence" to record.sizeConfidence,
                    "variety" to record.variety,
                    "variety_confidence" to record.varietyConfidence,
                    "length_cm" to record.lengthCm,
                    "width_cm" to record.widthCm,
                    "confidence" to record.confidence,
                    "api_time" to record.apiTime,
                    "prediction_time" to record.predictionTime,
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
