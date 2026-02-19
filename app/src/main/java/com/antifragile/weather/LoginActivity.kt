package com.antifragile.weather

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.antifragile.weather.ui.MainActivity

class LoginActivity : AppCompatActivity() {
    private val TAG = "LoginActivity"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val emailEt = findViewById<EditText>(R.id.etEmail)
        val passEt = findViewById<EditText>(R.id.etPassword)
        val loginBtn = findViewById<Button>(R.id.btnLogin)
        val toSignUpBtn = findViewById<Button>(R.id.btnGoSignup)

        loginBtn.setOnClickListener {
            val email = emailEt.text.toString().trim()
            val pass = passEt.text.toString()
            Log.d(TAG, "Login button clicked for: $email")
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show()
                Log.w(TAG, "Empty email or password")
                return@setOnClickListener
            }

            AuthManager.signIn(email, pass, onSuccess = {
                Log.d(TAG, "Login success for: $email")
                Toast.makeText(this, "Signed in", Toast.LENGTH_SHORT).show()
                // Open main app
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }, onFailure = { e ->
                Log.w(TAG, "Login failed for: $email", e)
                Toast.makeText(this, "Sign-in failed: ${e.message}", Toast.LENGTH_LONG).show()
            })
        }

        toSignUpBtn.setOnClickListener {
            Log.d(TAG, "Navigate to SignupActivity")
            startActivity(Intent(this, SignupActivity::class.java))
        }
    }
}
