package com.learn.imajireborn.fragments

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.bumptech.glide.Glide
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.learn.imajireborn.R
import com.learn.imajireborn.connect.RetrofitClient
import com.learn.imajireborn.databinding.FragmentHomeBinding
import com.learn.imajireborn.models.TemplateGambar
import com.learn.imajireborn.ui.TemplateAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: TemplateAdapter
    private val templateList = mutableListOf<TemplateGambar>()

    private val gambarInspirasi = listOf(
        "https://i.pinimg.com/originals/5f/4d/2e/5f4d2e760c4f7f8ed0419be9c660feec.jpg",
        "https://i.pinimg.com/originals/3b/2c/d3/3b2cd3b1c9be0c1e6b6fd6e5c31ec47b.jpg",
        "https://i.pinimg.com/originals/d4/1d/3a/d41d3aa9055c1cc94d221a2066c6dd1e.jpg"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ambil nama dari SharedPreferences
        val prefs = requireContext().getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val fullName = prefs.getString("full_name", "Nama Pengguna") ?: "Nama Pengguna"
        binding.titleHome.text = "👋 Hai, $fullName"

        // Setup RecyclerView
        binding.recyclerViewTemplates.layoutManager =
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        adapter = TemplateAdapter(templateList) { template ->
            val templateName = template.nama_template
            if (!templateName.isNullOrBlank()) {
                val action =
                    HomeFragmentDirections.actionHomeFragmentToCameraFragment(templateName)
                findNavController().navigate(action)
            } else {
                showToast("Template tidak valid atau kosong")
            }
        }
        binding.recyclerViewTemplates.adapter = adapter

        // Load content
        fetchTemplates()
        setupGrafikLatihan()
        loadGambarInspirasi()

        // Navigasi ke semua latihan
        binding.buttonLihatSemua.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_latihanFragment)
        }
    }

    private fun fetchTemplates() {
        viewLifecycleOwner.lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = RetrofitClient.api.getTemplates()
                withContext(Dispatchers.Main) {
                    templateList.clear()
                    templateList.addAll(response)
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showToast("Gagal mengambil data: ${e.localizedMessage}")
                }
            }
        }
    }

    private fun setupGrafikLatihan() {
        val dataLatihan = listOf(
            BarEntry(0f, 2f), // Senin
            BarEntry(1f, 3f), // Selasa
            BarEntry(2f, 1f), // Rabu
            BarEntry(3f, 4f), // Kamis
            BarEntry(4f, 0f), // Jumat
            BarEntry(5f, 2f), // Sabtu
            BarEntry(6f, 1f), // Minggu
        )

        val labelHari = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
        val dataSet = BarDataSet(dataLatihan, "Jumlah Latihan (kali)").apply {
            color = resources.getColor(R.color.blue_light, null)
            valueTextColor = Color.BLACK
            valueTextSize = 10f
        }

        binding.chartLatihanHarian.apply {
            data = BarData(dataSet)
            xAxis.apply {
                valueFormatter = IndexAxisValueFormatter(labelHari)
                granularity = 1f
                setDrawGridLines(false)
                textColor = Color.DKGRAY
            }
            axisLeft.textColor = Color.DKGRAY
            axisRight.isEnabled = false
            description = Description().apply { text = "" }
            legend.isEnabled = false
            setScaleEnabled(false)
            animateY(800)
            invalidate()
        }
    }

    private fun loadGambarInspirasi() {
        val randomUrl = gambarInspirasi.random()
        Glide.with(this)
            .load(randomUrl)
            .placeholder(R.drawable.sample_inspirasi)
            .centerCrop()
            .into(binding.imageInspirasi)
    }

    private fun showToast(message: String) {
        if (isAdded) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
