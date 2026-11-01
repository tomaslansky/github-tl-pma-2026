package com.example.myapp007bfragmentsexample1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import com.example.myapp007bfragmentsexample1.databinding.FragmentKnivesBinding

class KnivesFragment : Fragment() {

    // binding existuje jen mezi onCreateView a onDestroyView
    private var _binding: FragmentKnivesBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKnivesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // do seznamu stačí jednoduché řádky – název a pod ním cena
        val rows = knives.map { "${it.name}\n${getString(R.string.price_label, it.price)}" }
        binding.lvKnives.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            rows
        )

        // kliknutí na nůž – detail otevře aktivita, které předáme pozici v seznamu
        binding.lvKnives.setOnItemClickListener { _, _, position, _ ->
            (activity as? MainActivity)?.showDetail(position)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
