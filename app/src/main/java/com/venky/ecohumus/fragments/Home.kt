package com.venky.ecohumus.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.card.MaterialCardView
import com.venky.ecohumus.R

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        val moistureCardView = view.findViewById<MaterialCardView>(R.id.moisturecardview)
        val tipsCardView = view.findViewById<MaterialCardView>(R.id.tipscardview)
        val tempCardView = view.findViewById<MaterialCardView>(R.id.tempcardview)
        val phLevelCardView = view.findViewById<MaterialCardView>(R.id.phlevelcardview)
        val materialsCardView = view.findViewById<MaterialCardView>(R.id.materialscardView)
        val gasCardView = view.findViewById<MaterialCardView>(R.id.gascardview)


        moistureCardView.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_moisture2)
        }
        tipsCardView.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_tips2)
        }
        tempCardView.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_temperature)
        }
        phLevelCardView.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_ph)
        }
        materialsCardView.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_materials)
        }
        gasCardView.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_gas)
        }
        return view
    }
}