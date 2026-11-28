package com.learn.imajireborn.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.learn.imajireborn.R
import com.learn.imajireborn.databinding.FragmentResultBinding
import com.learn.imajireborn.fragments.ResultFragmentArgs

class ResultFragment : Fragment() {

    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ Ambil data dari Safe Args
        val args = ResultFragmentArgs.fromBundle(requireArguments())
        val template = args.templateName
        val accuracy = args.mse
        val imageUrl = args.imageUrl

        // ✅ Format dan tampilkan
        val similarityText = "Kemiripan: ${(accuracy * 100).toInt()}%"
        val templateText = "Template: ${template.replaceFirstChar { it.uppercase() }}"


        binding.tvSimilarity.text = similarityText
        binding.tvTemplateInfo.text = templateText

        Glide.with(this)
            .load(imageUrl)
            .placeholder(R.drawable.ic_template)
            .centerCrop()
            .into(binding.imageResult)

        // ✅ Kembali ke beranda
        binding.btnFinish.setOnClickListener {
            findNavController().navigate(R.id.action_resultFragment_to_homeFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
