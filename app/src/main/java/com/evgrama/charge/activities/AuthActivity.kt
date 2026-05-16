package com.evgrama.charge.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.evgrama.charge.R
import com.evgrama.charge.databinding.ActivityAuthBinding
import com.evgrama.charge.fragments.LoginFragment

class AuthActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuthBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.authContainer, LoginFragment())
                .commit()
        }
    }
}
