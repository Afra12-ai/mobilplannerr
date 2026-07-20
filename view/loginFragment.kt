package com.example.mobileplaner.view

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import androidx.navigation.fragment.findNavController
import com.example.mobileplaner.databinding.FragmentLoginBinding

import android.widget.Toast
import com.example.mobileplaner.R
import com.google.firebase.auth.FirebaseAuth

class loginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth

    companion object {
        private const val PREFS_NAME = "login_prefs"
        private const val KEY_REMEMBER = "remember_me"
        private const val KEY_EMAIL = "saved_email"
        private const val KEY_PASSWORD = "saved_password"
    }

    private val sharedPref by lazy {
        requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        auth = FirebaseAuth.getInstance()

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Başlangıçta splash görünür, form gizli
        binding.splashLayout.visibility = View.VISIBLE
        binding.loginLayout.visibility = View.GONE

        checkRememberedLogin()

        // Navigate to registration fragment
        binding.btnRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_kayitFragment)
        }

        // Login button
        binding.btnLogin.setOnClickListener {
            val emailInput = binding.etEmail.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString() ?: ""

            if (emailInput.isEmpty()) {
                binding.etEmail.error = "E-posta veya kullanıcı adı giriniz."
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                binding.etPassword.error = "Şifre giriniz."
                return@setOnClickListener
            }

            val email = if (emailInput.contains("@")) emailInput else "$emailInput@mobileplaner.com"

            performLogin(email, password, autoLogin = false)
        }
    }

    private fun checkRememberedLogin() {
        val rememberMe = sharedPref.getBoolean(KEY_REMEMBER, false)
        val savedEmail = sharedPref.getString(KEY_EMAIL, "") ?: ""
        val savedPassword = sharedPref.getString(KEY_PASSWORD, "") ?: ""

        if (rememberMe && savedEmail.isNotEmpty() && savedPassword.isNotEmpty()) {
            // Otomatik giriş denenecek, splash açık kalır
            binding.etEmail.setText(savedEmail)
            binding.etPassword.setText(savedPassword)
            binding.cbRememberMe.isChecked = true
            performLogin(savedEmail, savedPassword, autoLogin = true)
        } else {
            // Kayıtlı giriş yok, splash'i kapat login formunu göster
            showLoginForm()
        }
    }

    private fun showLoginForm() {
        binding.splashLayout.visibility = View.GONE
        binding.loginLayout.visibility = View.VISIBLE
    }

    private fun performLogin(email: String, password: String, autoLogin: Boolean) {
        if (!autoLogin) {
            binding.btnLogin.isEnabled = false
        }

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(requireActivity()) { task ->
                if (!autoLogin) {
                    binding.btnLogin.isEnabled = true
                }

                if (task.isSuccessful) {
                    if (binding.cbRememberMe.isChecked) {
                        sharedPref.edit()
                            .putBoolean(KEY_REMEMBER, true)
                            .putString(KEY_EMAIL, email)
                            .putString(KEY_PASSWORD, password)
                            .apply()
                    } else {
                        sharedPref.edit().clear().apply()
                    }

                    if (!autoLogin) {
                        Toast.makeText(requireContext(), "Giriş başarılı!", Toast.LENGTH_SHORT).show()
                    }
                    // Splash halen görünür durumda geçiş yapılıyor, kullanıcı formu görmüyor
                    findNavController().navigate(R.id.action_loginFragment_to_FirstFragment)
                } else {
                    if (autoLogin) {
                        // Otomatik giriş başarısız oldu, kayıtlı bilgileri temizle
                        // ve login formunu göster
                        sharedPref.edit().clear().apply()
                        showLoginForm()
                    } else {
                        Toast.makeText(requireContext(), "Hatalı giriş! Kullanıcı adı veya şifre yanlış.", Toast.LENGTH_LONG).show()
                    }
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}