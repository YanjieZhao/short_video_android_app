package com.yanjie.shortvideoapp.ui.entry

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.yanjie.shortvideoapp.data.AuthStore
import com.yanjie.shortvideoapp.databinding.ActivityEntryBinding
import com.yanjie.shortvideoapp.ui.feed.FeedActivity
import com.yanjie.shortvideoapp.ui.login.LoginActivity

class EntryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEntryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val token = AuthStore(this).getToken()
        val intent = if (token.isNullOrBlank()) {
            Intent(this, LoginActivity::class.java)
        } else {
            Intent(this, FeedActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}
