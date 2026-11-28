package com.learn.imajireborn.models
// Untuk kirim notifikasi ke Supabase (POST)
data class NotificationPost(
    val title: String,
    val message: String,
    val created_at: String,
    val is_read: Boolean,
    val user_id: String
)

// Untuk GET notifikasi dari Supabase (dengan id)
data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val created_at: String,
    val is_read: Boolean,
    val user_id: String
)
