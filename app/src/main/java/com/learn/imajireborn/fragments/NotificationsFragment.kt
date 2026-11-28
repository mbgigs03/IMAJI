package com.learn.imajireborn.fragments

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.learn.imajireborn.R
import com.learn.imajireborn.connect.RetrofitClient
import com.learn.imajireborn.utils.NotificationAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class NotificationsFragment : Fragment() {

    private lateinit var notificationAdapter: NotificationAdapter
    private lateinit var recyclerView: RecyclerView
    private val supabaseApi = RetrofitClient.api

    private val userId: String? by lazy {
        requireContext().getSharedPreferences("user_session", Context.MODE_PRIVATE)
            .getString("user_id", null)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_notifications, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.notificationRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        notificationAdapter = NotificationAdapter(emptyList()) { notification ->
            markAsRead(notification.id)
        }

        recyclerView.adapter = notificationAdapter
        fetchNotifications()
    }

    private fun fetchNotifications() {
        userId?.let { uid ->
            lifecycleScope.launch {
                try {
                    val notifications = withContext(Dispatchers.IO) {
                        supabaseApi.getNotifications(uid)
                    }
                    notificationAdapter.updateData(notifications)
                } catch (e: Exception) {
                    Log.e("NotificationsFragment", "Gagal mengambil notifikasi", e)
                }
            }
        }
    }

    private fun markAsRead(notificationId: String) {
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    supabaseApi.markAsRead(
                        id = "eq.$notificationId",
                        body = mapOf("is_read" to true)
                    )
                }
            } catch (e: Exception) {
                Log.e("NotificationsFragment", "Gagal update is_read", e)
            }
        }
    }
}
