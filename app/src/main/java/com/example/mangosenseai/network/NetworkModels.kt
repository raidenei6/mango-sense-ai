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
    @SerializedName("is_mango")
    val isMango: Boolean? = null,

    @SerializedName("mango_confidence")
    val mangoConfidence: Float? = null,

    @SerializedName("non_mango_confidence")
    val nonMangoConfidence: Float? = null,

    val variety: String = "",

    @SerializedName("variety_confidence")
    val varietyConfidence: Float = 0f,

    val ripeness: String = "",

    @SerializedName("ripeness_confidence")
    val ripenessConfidence: Float = 0f,

    val grade: String = "",

    @SerializedName("grade_confidence")
    val gradeConfidence: Float = 0f,

    val size: String = "",

    @SerializedName("size_confidence")
    val sizeConfidence: Float = 0f,

    @SerializedName("length_cm")
    val lengthCm: Float = 0f,

    @SerializedName("width_cm")
    val widthCm: Float = 0f
)
