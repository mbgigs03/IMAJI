package com.learn.imajireborn.fragments

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.learn.imajireborn.R
import com.learn.imajireborn.SplashScreenActivity

class ProfileFragment : Fragment() {

    private lateinit var tvEmail: TextView
    private lateinit var tvRole: TextView
    private lateinit var btnLogout: Button
    private lateinit var btnMonitoring: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        // Binding view
        tvEmail = view.findViewById(R.id.tvEmail)
        tvRole = view.findViewById(R.id.tvRole)
        btnLogout = view.findViewById(R.id.btnLogout)
        btnMonitoring = view.findViewById(R.id.btnMonitoring)

        // Ambil data dari SharedPreferences
        val prefs = requireContext().getSharedPreferences("user_session", AppCompatActivity.MODE_PRIVATE)
        val email = prefs.getString("email", "-") ?: "-"
        val role = prefs.getString("role", "pengguna") ?: "pengguna"

        // Tampilkan informasi
        tvEmail.text = "Email: $email"
        tvRole.text = "Role: $role"

        // Jika admin, tampilkan tombol menuju monitoring
        if (role == "admin") {
            btnMonitoring.visibility = View.VISIBLE
            btnMonitoring.setOnClickListener {
                findNavController().navigate(R.id.action_profileFragment_to_monitoringFragment)
            }
        } else {
            btnMonitoring.visibility = View.GONE
        }

        // Logout handler
        btnLogout.setOnClickListener {
            prefs.edit().clear().apply()
            val intent = Intent(requireContext(), SplashScreenActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        return view
    }
}
