package com.venky.ecohumus.fragments

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.gson.Gson
import com.venky.ecohumus.R
import com.venky.ecohumus.databinding.FragmentTempratureBinding
import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.coroutines.CoroutineContext

data class SensorData(
    val temperature: Float? = null,
    val humidity: Float? = null,
    val soilMoisture: Int? = null,
    val gasValue: Int? = null,
    val pHValue: Float? = null
)

class TemperatureFragment : Fragment(), CoroutineScope {

    private var _binding: FragmentTempratureBinding? = null
    private val binding get() = _binding!!

    private val client = OkHttpClient()
    private val job = Job()

    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTempratureBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchSensorData()
    }

    private fun fetchSensorData() {
        val connectivityManager = requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val isConnected = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ?: false

        if (isConnected) {
            launch {
                val request = Request.Builder()
                    .url("http://192.168.172.156/") // Replace with your ESP32 IP
                    .build()

                withContext(Dispatchers.IO) {
                    try {
                        val response = client.newCall(request).execute()
                        val responseData = response.body?.string()

                        if (responseData != null) {
                            withContext(Dispatchers.Main) {
                                parseAndDisplayData(responseData)
                            }
                        } else {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(requireContext(), "Empty response from server", Toast.LENGTH_SHORT).show()
                            }
                            Log.e("TemperatureFragment", "Response body is null")
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "Error fetching data: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                        Log.e("TemperatureFragment", "Error fetching data: ${e.message}", e)
                    }
                }
            }
        } else {
            Toast.makeText(requireContext(), "No internet connection", Toast.LENGTH_SHORT).show()
            Log.e("TemperatureFragment", "Network is not available")
        }
    }

    private suspend fun parseAndDisplayData(responseData: String) {
        try {
            val gson = Gson()
            val sensorData = gson.fromJson(responseData, SensorData::class.java)

            withContext(Dispatchers.Main) {
                binding.temperatureTextView.text = getString(R.string.temperature_format, sensorData.temperature ?: "N/A")
                binding.humidityTextView.text = getString(R.string.humidity_format, sensorData.humidity ?: "N/A")
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(requireContext(), "Error parsing data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
            Log.e("TemperatureFragment", "Error parsing data: ${e.message}", e)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onDestroy() {
        super.onDestroy()
        job.cancel()
    }
}
