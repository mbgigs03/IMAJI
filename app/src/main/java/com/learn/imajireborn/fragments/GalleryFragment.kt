package com.learn.imajireborn.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.learn.imajireborn.R
import com.learn.imajireborn.connect.RetrofitClient
import com.learn.imajireborn.models.LatihanResult
import com.learn.imajireborn.utils.GalleryAdapter
import com.learn.imajireborn.utils.SharedPrefUtils
import kotlinx.coroutines.launch

class GalleryFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GalleryAdapter
    private val latihanResults = mutableListOf<LatihanResult>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_gallery, container, false)

        recyclerView = view.findViewById(R.id.galleryRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        adapter = GalleryAdapter(latihanResults)
        recyclerView.adapter = adapter

        fetchGalleryImages()

        return view
    }

    private fun fetchGalleryImages() {
        lifecycleScope.launch {
            try {
                val userId = SharedPrefUtils.getUserId(requireContext())
                if (userId.isNullOrBlank()) {
                    Toast.makeText(requireContext(), "User ID tidak ditemukan", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val response = RetrofitClient.api.getGalleryImagesByUser(
                    userId = "eq.$userId",
                    select = "*",
                    order = "created_at.desc"
                )


                adapter.updateData(response.toMutableList()) // jika pakai updateData()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(requireContext(), "Gagal memuat galeri", Toast.LENGTH_SHORT).show()
            }
        }
    }

}
