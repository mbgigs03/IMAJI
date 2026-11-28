package com.learn.imajireborn.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.learn.imajireborn.connect.RetrofitClient
import com.learn.imajireborn.databinding.FragmentLatihanBinding
import com.learn.imajireborn.models.TemplateGambar
import com.learn.imajireborn.ui.TemplateAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LatihanFragment : Fragment() {

    private var _binding: FragmentLatihanBinding? = null
    private val binding get() = _binding!!

    private val templateList = mutableListOf<TemplateGambar>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLatihanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = TemplateAdapter(templateList) { selected ->
            // Navigasi yang benar via Navigation Component
            val action = LatihanFragmentDirections.actionLatihanFragmentToCameraFragment(selected.nama_template)
            findNavController().navigate(action)
        }

        binding.rvTemplates.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvTemplates.adapter = adapter

        fetchTemplates(adapter)
    }

    private fun fetchTemplates(adapter: TemplateAdapter) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitClient.api.getTemplates()
                withContext(Dispatchers.Main) {
                    templateList.clear()
                    templateList.addAll(response)
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Gagal memuat data: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
