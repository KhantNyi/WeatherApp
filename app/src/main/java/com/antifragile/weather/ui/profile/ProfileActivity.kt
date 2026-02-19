package com.antifragile.weather.ui.profile

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.antifragile.weather.AuthManager
import com.antifragile.weather.LoginActivity
import com.antifragile.weather.R
import com.antifragile.weather.databinding.ActivityProfileBinding
import coil.load
import coil.transform.CircleCropTransformation
import android.view.MenuItem

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        loadProfile()

        binding.btnSignOut.setOnClickListener {
            AuthManager.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun loadProfile() {
        val user = AuthManager.getCurrentUser()
        binding.tvName.text = user?.displayName ?: ""
        binding.tvEmail.text = user?.email ?: ""
        val photoUrl = user?.photoUrl
        if (photoUrl != null) {
            binding.ivAvatar.load(photoUrl) { transformations(CircleCropTransformation()) }
        } else {
            binding.ivAvatar.setImageResource(R.drawable.ic_account_circle)
        }
    }
}
