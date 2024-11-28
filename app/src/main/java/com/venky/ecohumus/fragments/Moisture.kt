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
import com.venky.ecohumus.databinding.FragmentMoistureBinding
import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlin.coroutines.CoroutineContext

data class MoistureData(
    val soilMoisture: Int? = null
)

class MoistureFragment : Fragment(), CoroutineScope {

    private var _binding: FragmentMoistureBinding? = null
    private val binding get() = _binding!!

    private val client = OkHttpClient()
    private val job = Job()

    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoistureBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fetchMoistureData()
    }

    private fun fetchMoistureData() {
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
                            Log.e("MoistureFragment", "Response body is null")
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(requireContext(), "Error fetching data: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                        Log.e("MoistureFragment", "Error fetching data: ${e.message}", e)
                    }
                }
            }
        } else {
            Toast.makeText(requireContext(), "No internet connection", Toast.LENGTH_SHORT).show()
            Log.e("MoistureFragment", "Network is not available")
        }
    }

    private suspend fun parseAndDisplayData(responseData: String) {
        try {
            val gson = Gson()
            val moistureData = gson.fromJson(responseData, MoistureData::class.java)

            withContext(Dispatchers.Main) {
                binding.moistureTextView.text = getString(R.string.soil_moisture_format, moistureData.soilMoisture ?: "N/A")
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(requireContext(), "Error parsing data: ${e.message}", Toast.LENGTH_SHORT).show()
            }
            Log.e("MoistureFragment", "Error parsing data: ${e.message}", e)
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