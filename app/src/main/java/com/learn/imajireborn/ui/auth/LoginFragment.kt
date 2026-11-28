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

class LoginFragment : Fragment() {

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = inflater.inflate(R.layout.fragment_login, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val emailEditText = view.findViewById<EditText>(R.id.emailEditText)
        val passwordEditText = view.findViewById<EditText>(R.id.passwordEditText)
        val loginButton = view.findViewById<Button>(R.id.loginButton)
        val errorTextView = view.findViewById<TextView>(R.id.errorTextView)

        val registerRedirectText = view.findViewById<TextView>(R.id.registerRedirectText)
        registerRedirectText.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }


        loginButton.setOnClickListener {
            val email = emailEditText.text.toString()
            val password = passwordEditText.text.toString()

            if (email.isNotBlank() && password.isNotBlank()) {
                viewModel.login(email, password)
            } else {
                errorTextView.text = "Email dan password tidak boleh kosong"
                errorTextView.visibility = View.VISIBLE
            }
        }

        // Lifecycle-aware and modern
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.authState.collectLatest { state ->
                    when (state) {
                        is AuthViewModel.AuthState.Success -> {
                            errorTextView.visibility = View.GONE

                            if (isAdded) {
                                val userId = viewModel.getCurrentUserId()
                                if (!userId.isNullOrEmpty()) {
                                    SharedPrefUtils.saveUserId(requireContext(), userId)
                                } else {
                                    Toast.makeText(requireContext(), "User ID tidak tersedia", Toast.LENGTH_SHORT).show()
                                }
                            }

                            when (state.role) {
                                "admin" -> findNavController().navigate(R.id.action_loginFragment_to_monitoringFragment)
                                "user" -> findNavController().navigate(R.id.action_loginFragment_to_homeFragment)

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
