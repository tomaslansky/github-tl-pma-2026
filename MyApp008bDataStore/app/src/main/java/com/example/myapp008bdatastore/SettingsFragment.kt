package com.example.myapp008bdatastore

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.myapp008bdatastore.databinding.FragmentSettingsBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// 1. Vytvoření instance DataStore na úrovni souboru (tzv. top-level)
val Context.dataStore by preferencesDataStore(name = "gamer_profile")

// 2. Definice klíčů (DataStore je na rozdíl od SharedPreferences typově bezpečný)
// jsou mimo třídu, aby je mohl použít i DashboardFragment
val NICKNAME_KEY = stringPreferencesKey("NICKNAME")
val HARDCORE_KEY = booleanPreferencesKey("HARDCORE")

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 3. Načtení uložených dat – asynchronně přes coroutine a Flow
        viewLifecycleOwner.lifecycleScope.launch {
            val preferences = requireContext().dataStore.data.first()
            binding.etNickname.setText(preferences[NICKNAME_KEY] ?: "")
            binding.switchHardcoreMode.isChecked = preferences[HARDCORE_KEY] ?: false
        }

        // 4. Reakce na kliknutí tlačítka Uložit
        binding.btnSave.setOnClickListener {
            val currentName = binding.etNickname.text.toString()
            val currentHardcore = binding.switchHardcoreMode.isChecked

            // Práce běží v coroutine, hlavní vlákno se neblokuje
            viewLifecycleOwner.lifecycleScope.launch {
                // A) zobrazíme kolečko a vypneme tlačítko (proti dvojitému kliknutí)
                binding.progressBar.visibility = View.VISIBLE
                binding.btnSave.isEnabled = false

                // B) simulace pomalého disku – delay jen odloží pokračování, vlákno zůstává volné
                delay(3000)

                // C) asynchronní zápis do DataStore
                requireContext().dataStore.edit { prefs ->
                    prefs[NICKNAME_KEY] = currentName
                    prefs[HARDCORE_KEY] = currentHardcore
                }

                // D) skryjeme kolečko a tlačítko zase povolíme
                binding.progressBar.visibility = View.INVISIBLE
                binding.btnSave.isEnabled = true

                // E) Snackbar s tlačítkem Zpět
                Snackbar.make(binding.root, "Uloženo přes DataStore", Snackbar.LENGTH_LONG)
                    .setAction("Zpět") {
                        // ukázka akce – data se tu nevrací, jen zobrazíme Toast
                        Toast.makeText(requireContext(), "Akce vrácena zpět!", Toast.LENGTH_SHORT).show()
                    }
                    .show()
            }
        }

        // Navazující úkol: počítadlo kliknutí, které s ukládáním nesouvisí
        var counter = 0
        binding.btnCounter.setOnClickListener {
            counter++
            binding.tvCounter.text = "Počet kliknutí: $counter"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
