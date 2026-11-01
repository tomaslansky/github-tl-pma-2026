package com.example.myapp007bfragmentsexample1

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.myapp007bfragmentsexample1.databinding.FragmentDetailBinding

class DetailFragment : Fragment() {

    companion object {
        const val ARG_KNIFE_INDEX = "KNIFE_INDEX"
    }

    // binding existuje jen mezi onCreateView a onDestroyView
    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // pozice nože přišla v argumentech (Bundle), argumenty přežijí i otočení displeje
        val index = arguments?.getInt(ARG_KNIFE_INDEX) ?: 0
        val knife = knives[index]

        binding.ivKnife.setImageResource(knife.image)
        binding.tvName.text = knife.name
        binding.tvPrice.text = getString(R.string.price_label, knife.price)
        binding.tvDescription.text = knife.description

        // stejné jako systémové tlačítko Zpět – vrátí předchozí fragment (seznam)
        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
