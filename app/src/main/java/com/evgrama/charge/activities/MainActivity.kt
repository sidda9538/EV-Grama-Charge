package com.evgrama.charge.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.evgrama.charge.R
import com.evgrama.charge.databinding.ActivityMainBinding
import com.evgrama.charge.fragments.BookingsFragment
import com.evgrama.charge.fragments.CalculatorFragment
import com.evgrama.charge.fragments.HomeMapFragment
import com.evgrama.charge.fragments.ProfileFragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.mainContainer, HomeMapFragment())
                .commit()
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_home -> HomeMapFragment()
                R.id.nav_bookings -> BookingsFragment()
                R.id.nav_calculator -> CalculatorFragment()
                R.id.nav_profile -> ProfileFragment()
                else -> HomeMapFragment()
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.mainContainer, fragment)
                .commit()
            true
        }
    }
}
