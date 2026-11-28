package com.learn.imajireborn.ui.auth

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.learn.imajireborn.R
import com.learn.imajireborn.viewmodel.AuthViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest
import androidx.lifecycle.Lifecycle
import com.learn.imajireborn.utils.SharedPrefUtils

class RegisterFragment : Fragment() {

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_register, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val fullNameEditText = view.findViewById<EditText>(R.id.fullNameEditText)
        val emailEditText = view.findViewById<EditText>(R.id.emailEditText)
        val passwordEditText = view.findViewById<EditText>(R.id.passwordEditText)
        val roleGroup = view.findViewById<RadioGroup>(R.id.roleRadioGroup)
        val registerButton = view.findViewById<Button>(R.id.registerButton)
        val errorTextView = view.findViewById<TextView>(R.id.errorTextView)
        val loginRedirectText = view.findViewById<TextView>(R.id.loginRedirectText)

        loginRedirectText.setOnClickListener {
            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }

        registerButton.setOnClickListener {
            val fullName = fullNameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            val role = when (roleGroup.checkedRadioButtonId) {
                R.id.adminRadioButton -> "admin"
                else -> "user"
            }

            if (fullName.isNotBlank() && email.isNotBlank() && password.isNotBlank()) {
                viewModel.register(email, password, fullName, role)
            } else {
                errorTextView.text = "Semua field harus diisi"
                errorTextView.visibility = View.VISIBLE
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.authState.collectLatest { state ->
                    when (state) {
                        is AuthViewModel.AuthState.Success -> {
                            errorTextView.visibility = View.GONE

                            val userId = viewModel.getCurrentUserId()
                            if (!userId.isNullOrEmpty()) {
                                SharedPrefUtils.saveUserId(requireContext(), userId)
                            } else {
                                Toast.makeText(requireContext(), "User ID tidak tersedia", Toast.LENGTH_SHORT).show()
                            }

                            when (state.role) {
                                "admin" -> findNavController().navigate(R.id.action_registerFragment_to_monitoringFragment)
                                "user" -> findNavController().navigate(R.id.action_registerFragment_to_homeFragment)
                                else -> Toast.makeText(requireContext(), "Role tidak dikenali", Toast.LENGTH_SHORT).show()
                            }
                        }
                        is AuthViewModel.AuthState.Error -> {
                            errorTextView.text = state.message
                            errorTextView.visibility = View.VISIBLE
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}
