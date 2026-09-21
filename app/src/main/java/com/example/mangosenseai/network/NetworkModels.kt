package com.example.mangosenseai.network

import com.google.gson.annotations.SerializedName

data class UploadResponse(
    val success: Boolean,
    val message: String,
    val data: UploadData?
)

data class UploadData(
    val url: String,
    @SerializedName("public_id")
    val publicId: String,
    val width: Int,
    val height: Int,
    val format: String
)

data class ClassifyResponse(
    val success: Boolean,
    val message: String,
    val data: ClassifyData?
)

data class ClassifyData(
    val top: String?,
    val confidence: Float?,
    val predictions: List<Prediction>?
)

data class Prediction(
    @SerializedName("class")
    val className: String?,
    @SerializedName("class_id")
    val classId: Int?,
    val confidence: Float
)
