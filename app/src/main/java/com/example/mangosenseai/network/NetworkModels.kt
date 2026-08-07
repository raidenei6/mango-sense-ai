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
