package com.learn.imajireborn.models


data class TemplateGambar(
    val nama_template: String,
    val deskripsi: String,
    val file_template: String
)

data class TemplateUploadRequest(
    val fileBase64: String,
    val fileName: String,
    val templateName: String,
    val category: String,
    val step: Int,
    val description: String
)

data class UploadImageResponse(
    val url: String
)
