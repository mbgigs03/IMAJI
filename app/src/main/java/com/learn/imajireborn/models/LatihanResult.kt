package com.learn.imajireborn.models

import com.google.gson.annotations.SerializedName

data class LatihanResult(
    @SerializedName("user_id")
    val user_id: String,

    @SerializedName("template_name")
    val template_name: String,

    @SerializedName("step")
    val step: Int,

    @SerializedName("score")
    val score: Double,

    @SerializedName("image_url")
    val image_url: String,

    @SerializedName("created_at")
    val created_at: String
)