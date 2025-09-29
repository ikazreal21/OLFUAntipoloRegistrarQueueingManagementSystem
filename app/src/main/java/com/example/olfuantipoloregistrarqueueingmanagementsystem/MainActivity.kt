package com.example.olfuantipoloregistrarqueueingmanagementsystem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.replace
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.bottomnavigation.BottomNavigationView
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var inputEmail: EditText
    private lateinit var inputPassword: EditText
    private lateinit var btnLogin: AppCompatButton
    private lateinit var txtSwitchToRegister: TextView
    private lateinit var overlayView: View
    private lateinit var bottomNav: BottomNavigationView

    private lateinit var userBundle: Bundle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Bind views
        inputEmail = findViewById(R.id.inputEmail)
        inputPassword = findViewById(R.id.inputPassword)
        btnLogin = findViewById(R.id.btnLogin)
        txtSwitchToRegister = findViewById(R.id.txtSwitchToRegister)
        overlayView = findViewById(R.id.overlayView)
        bottomNav = findViewById(R.id.bottomNav)

        // Switch to registration
        txtSwitchToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Login button
        btnLogin.setOnClickListener {
            val email = inputEmail.text.toString().trim()
            val password = inputPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show()
            } else {
                loginUser(email, password)
            }
        }

        // Bottom navigation
        bottomNav.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_form -> FormFragment()
                R.id.nav_queue -> QueueFragment()
                R.id.nav_settings -> SettingsFragment()
                else -> HomeFragment()
            }
            // Pass the user bundle to all fragments
            fragment.arguments = userBundle
            supportFragmentManager.commit {
                replace(R.id.fragmentContainer, fragment)
            }
            true
        }
    }

    private fun loginUser(email: String, password: String) {
        val url = "https://olfu-registrar.ellequin.com/api/login.php"
        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    val status = json.getString("status")
                    val message = json.getString("message")

                    if (status == "success") {
                        val user = json.getJSONObject("user")
                        userBundle = Bundle().apply {
                            putInt("user_id", user.getInt("id"))
                            putString("first_name", user.getString("first_name"))
                            putString("last_name", user.getString("last_name"))
                            putString("email", user.getString("email"))
                            putString("role", user.getString("role"))
                            putInt("department_id", user.optInt("department_id", -1))
                            putInt("counter_no", user.optInt("counter_no", -1))
                        }

                        // Hide login form
                        findViewById<LinearLayout>(R.id.formBox).visibility = View.GONE
                        findViewById<TextView>(R.id.title).visibility = View.GONE
                        findViewById<TextView>(R.id.schoolTitle).visibility = View.GONE
                        overlayView.visibility = View.GONE

                        // Show fragment container and bottom nav
                        findViewById<androidx.fragment.app.FragmentContainerView>(R.id.fragmentContainer).visibility = View.VISIBLE
                        bottomNav.visibility = View.VISIBLE

                        // Load HomeFragment initially
                        supportFragmentManager.commit {
                            replace(R.id.fragmentContainer, HomeFragment().apply { arguments = userBundle })
                        }

                    } else {
                        Toast.makeText(this, "Login failed: $message", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Response parsing error", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "email" to email,
                    "password" to password
                )
            }
        }
        Volley.newRequestQueue(this).add(request)
    }
}
