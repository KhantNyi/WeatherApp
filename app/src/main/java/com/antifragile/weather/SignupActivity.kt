package com.antifragile.weather


import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SignupActivity : AppCompatActivity() {
    private val TAG = "SignupActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        val emailEt = findViewById<EditText>(R.id.etEmail)
        val passEt = findViewById<EditText>(R.id.etPassword)
        val signupBtn = findViewById<Button>(R.id.btnSignup)

        signupBtn.setOnClickListener {
            val email = emailEt.text.toString().trim()
            val pass = passEt.text.toString()
            Log.d(TAG, "Signup button clicked for: $email")
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter email and password", Toast.LENGTH_SHORT).show()
                Log.w(TAG, "Empty email or password")
                return@setOnClickListener
            }

            AuthManager.signUp(email, pass, onSuccess = {
                Log.d(TAG, "Signup success for: $email")
                Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }, onFailure = { e ->
                Log.w(TAG, "Signup failed for: $email", e)
                Toast.makeText(this, "Sign-up failed: ${e.message}", Toast.LENGTH_LONG).show()
            })
        }
    }
}
