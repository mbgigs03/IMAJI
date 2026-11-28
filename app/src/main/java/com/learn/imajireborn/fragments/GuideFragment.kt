package com.learn.imajireborn.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.learn.imajireborn.R
import com.learn.imajireborn.connect.RetrofitClient
import com.learn.imajireborn.utils.StepPagerAdapter
import com.learn.imajireborn.utils.StepRepository
import com.learn.imajireborn.viewmodel.GuideViewModel
import com.learn.imajireborn.viewmodel.GuideViewModelFactory

class GuideFragment : Fragment() {

    private val viewModel: GuideViewModel by viewModels {
        GuideViewModelFactory(StepRepository(RetrofitClient.api))
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val templateName = arguments?.getString("templateName") ?: return

        val viewPager = view.findViewById<ViewPager2>(R.id.stepPager)
        val button = view.findViewById<Button>(R.id.startDrawingButton)

        viewModel.steps.observe(viewLifecycleOwner) { steps ->
            viewPager.adapter = StepPagerAdapter(steps)
        }

        viewModel.loadSteps(templateName)

        button.setOnClickListener {
            val action = GuideFragmentDirections.actionGuideFragmentToCameraFragment(templateName)
            findNavController().navigate(action)
        }
    }
}
