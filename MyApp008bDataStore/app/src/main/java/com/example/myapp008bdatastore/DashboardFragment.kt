package com.example.myapp008bdatastore

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp008bdatastore.databinding.FragmentDashboardBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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

        // Výpis uložených dat z DataStore (asynchronně)
        viewLifecycleOwner.lifecycleScope.launch {
            val preferences = requireContext().dataStore.data.first()
            val name = preferences[NICKNAME_KEY] ?: ""
            val hardcore = preferences[HARDCORE_KEY] ?: false

            if (name.isEmpty()) {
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
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
