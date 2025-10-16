package com.example.lifescore

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView

/**
 * Splash screen activity with LifeScore branding and loading animation
 */
class SplashActivity : AppCompatActivity() {

    private lateinit var lottieAnimation: LottieAnimationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Hide action bar for full screen experience
        supportActionBar?.hide()

        // Initialize Lottie animation
        lottieAnimation = findViewById(R.id.lottie_loading)

        // Start loading animation
        lottieAnimation.playAnimation()

        // Navigate to main activity after 3 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            // Add smooth transition
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, 3000)
    }

    /**
     * Disable back button on splash screen.
     * The @Suppress annotation prevents the IDE warning about overriding a deprecated method.
     */
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        // Do nothing
    }
}
