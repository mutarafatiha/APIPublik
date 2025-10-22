package edu.mutiarafatiha.apipublik

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.google.gson.Gson
import edu.mutiarafatiha.apipublik.databinding.ActivityMainBinding
import okhttp3.*
import java.io.IOException
class MainActivity : AppCompatActivity() {

    // View Binding instance
    private lateinit var binding: ActivityMainBinding

    private val client = OkHttpClient()
    private val gson = Gson()

    // API Configuration
    private val apiToken = "0447b5c37cc35c6011764ddf5944752b"
    private val heroId = "241" // Emma Frost ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        fetchSuperheroData()
    }

    private fun fetchSuperheroData() {
        val url = "https://superheroapi.com/api/$apiToken/$heroId"

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    hideLoading()
                    showError("Gagal memuat data: ${e.message}")
                }
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    response.body?.let { responseBody ->
                        try {
                            val superhero = gson.fromJson(responseBody.string(), SuperheroResponse::class.java)
                            runOnUiThread {
                                hideLoading()
                                displaySuperheroData(superhero)
                            }
                        } catch (e: Exception) {
                            runOnUiThread {
                                hideLoading()
                                showError("Error parsing data: ${e.message}")
                            }
                        }
                    }
                } else {
                    runOnUiThread {
                        hideLoading()
                        showError("Server error: ${response.code}")
                    }
                }
            }
        })
    }

    private fun displaySuperheroData(superhero: SuperheroResponse) {
        binding.apply {
            // Load hero image using Glide
            Glide.with(this@MainActivity)
                .load(superhero.image.url)
                .centerCrop()
                .into(ivHeroImage)

            // Set hero basic information
            tvHeroName.text = superhero.name
            tvFullName.text = "Full Name: ${superhero.biography.fullName.ifEmpty { "Unknown" }}"
            tvPublisher.text = "Publisher: ${superhero.biography.publisher.ifEmpty { "Unknown" }}"
            tvAlignment.text = "Alignment: ${superhero.biography.alignment.ifEmpty { "Unknown" }}"

            // Set appearance information
            tvGender.text = "Gender: ${superhero.appearance.gender.ifEmpty { "Unknown" }}"
            tvHeight.text = "Height: ${if (superhero.appearance.height.isNotEmpty()) superhero.appearance.height[0] else "Unknown"}"
            tvEyeColor.text = "Eyes: ${superhero.appearance.eyeColor.ifEmpty { "Unknown" }}"
            tvHairColor.text = "Hair: ${superhero.appearance.hairColor.ifEmpty { "Unknown" }}"

            // Set power stats with null checks
            tvIntelligence.text = superhero.powerstats.intelligence.takeIf { it != "null" } ?: "0"
            tvStrength.text = superhero.powerstats.strength.takeIf { it != "null" } ?: "0"
            tvSpeed.text = superhero.powerstats.speed.takeIf { it != "null" } ?: "0"
            tvDurability.text = superhero.powerstats.durability.takeIf { it != "null" } ?: "0"
            tvPower.text = superhero.powerstats.power.takeIf { it != "null" } ?: "0"
            tvCombat.text = superhero.powerstats.combat.takeIf { it != "null" } ?: "0"

            // Show content layout
            contentLayout.visibility = View.VISIBLE
        }

        Log.d("SuperheroApp", "Successfully loaded data for: ${superhero.name}")
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        Log.e("SuperheroApp", message)
    }

    override fun onDestroy() {
        super.onDestroy()
        // No need to nullify binding as it's handled automatically
    }
}