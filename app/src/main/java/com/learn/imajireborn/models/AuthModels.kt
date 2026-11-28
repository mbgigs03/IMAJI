package com.learn.imajireborn.models

data class UserProfile(
    val id: String,
    val full_name: String,
    val photo_url: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val data: Map<String, String> // misalnya: {"role": "user"}
)

data class LoginResponse(
    val access_token: String,
    val token_type: String,
    val expires_in: Int,
    val refresh_token: String,
    val user: SupabaseUser
)

data class SupabaseUser(
    val id: String,
    val email: String,
    val user_metadata: Map<String, Any>?
)


data class UserMetadata(
    val role: String? = null,
    val name: String? = null
)
