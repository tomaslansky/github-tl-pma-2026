package com.example.myapp008asharedpref

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.myapp008asharedpref.databinding.FragmentDashboardBinding

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Výpis uložených dat ze stejného "trezoru" jako v Nastavení
        val sharedPref = requireActivity().getSharedPreferences("GameProfile", Context.MODE_PRIVATE)
        val name = sharedPref.getString("NICKNAME", "")
        val hardcore = sharedPref.getBoolean("HARDCORE", false)

        if (name.isNullOrEmpty()) {
            binding.tvNickname.text = "Přezdívka: (nezadáno)"
        } else {
            binding.tvNickname.text = "Přezdívka: $name"
        }

        if (hardcore) {
            binding.tvHardcore.text = "Hardcore režim: zapnutý"
        } else {
            binding.tvHardcore.text = "Hardcore režim: vypnutý"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
