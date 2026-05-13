package com.yanjie.shortvideoapp.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.yanjie.shortvideoapp.R
import com.yanjie.shortvideoapp.data.AuthStore
import com.yanjie.shortvideoapp.data.model.LoginRequest
import com.yanjie.shortvideoapp.data.network.NetworkModule
import com.yanjie.shortvideoapp.databinding.ActivityLoginBinding
import com.yanjie.shortvideoapp.ui.feed.FeedActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var authStore: AuthStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        authStore = AuthStore(this)

        binding.loginButton.setOnClickListener { login() }
        binding.passwordInput.setOnEditorActionListener { _, _, _ ->
            login()
            true
        }
    }

    private fun login() {
        val username = binding.usernameInput.text?.toString()?.trim().orEmpty()
        val password = binding.passwordInput.text?.toString()?.trim().orEmpty()

        if (username.isBlank() || password.isBlank()) {
            binding.errorText.text = getString(R.string.error_empty_credentials)
            binding.errorText.visibility = View.VISIBLE
            return
        }

        binding.errorText.visibility = View.GONE
        binding.loginProgress.visibility = View.VISIBLE
        binding.loginButton.isEnabled = false

        lifecycleScope.launch {
            try {
                val response = NetworkModule.unauthenticatedApi().login(LoginRequest(username, password))
                if (response.isSuccessful) {
                    val token = response.body()?.token
                    if (!token.isNullOrBlank()) {
                        authStore.saveToken(token)
                        startActivity(Intent(this@LoginActivity, FeedActivity::class.java))
                        finish()
                    } else {
                        showError("登录成功但未返回 token")
                    }
                } else {
                    showError("登录失败：HTTP ${response.code()} ${response.errorBody()?.string().orEmpty()}")
                }
            } catch (t: Throwable) {
                showError("登录失败：${t.message}")
            } finally {
                binding.loginProgress.visibility = View.GONE
                binding.loginButton.isEnabled = true
            }
        }
    }

    private fun showError(message: String) {
        binding.errorText.text = message
        binding.errorText.visibility = View.VISIBLE
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
