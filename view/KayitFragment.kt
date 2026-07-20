package com.example.mobileplaner.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.mobileplaner.databinding.KayitBinding

import android.widget.Toast
import com.example.mobileplaner.R
import com.google.firebase.auth.FirebaseAuth

class KayitFragment : Fragment() {

    private var _binding: KayitBinding? = null
    private val binding get() = _binding!!
    private lateinit var auth: FirebaseAuth

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = KayitBinding.inflate(inflater, container, false)
        auth = FirebaseAuth.getInstance()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // "Giriş Yap" link to go back to Login screen
        binding.btnLoginRedirect.setOnClickListener {
            findNavController().navigate(R.id.action_kayitFragment_to_loginFragment)
        }

        // "Kayıt Ol" button
        binding.btnRegisterSubmit.setOnClickListener {
            val username = binding.etUsername.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString() ?: ""
            val passwordRepeat = binding.etPasswordRepeat.text?.toString() ?: ""
            val isTermsChecked = binding.cbTerms.isChecked

            if (username.isEmpty()) {
                binding.etUsername.error = "Kullanıcı adı veya e-posta boş olamaz."
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                binding.etPassword.error = "Şifre boş olamaz."
                return@setOnClickListener
            }

            if (password.length < 6) {
                binding.etPassword.error = "Şifre en az 6 karakter olmalıdır."
                return@setOnClickListener
            }

            if (password != passwordRepeat) {
                binding.etPasswordRepeat.error = "Şifreler eşleşmiyor."
                return@setOnClickListener
            }

            if (!isTermsChecked) {
                Toast.makeText(requireContext(), "Lütfen kullanım koşullarını kabul edin.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Normalise username to email format
            val email = if (username.contains("@")) username else "$username@mobileplaner.com"

            binding.btnRegisterSubmit.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(requireActivity()) { task ->
                    binding.btnRegisterSubmit.isEnabled = true
                    if (task.isSuccessful) {
                        Toast.makeText(requireContext(), "Kayıt başarılı!", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_kayitFragment_to_FirstFragment)
                    } else {
                        val errorMessage = task.exception?.localizedMessage ?: "Kayıt oluşturulurken bir hata oluştu."
                        Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
