package com.example.myapp007bfragmentsexample1

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.myapp007bfragmentsexample1.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)

        //enableEdgeToEdge()
        setContentView(binding.root)

        // Ošetření systémových lišt – použije se přímo binding.main nebo binding.root
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // po spuštění se ukáže seznam nožů (jen poprvé, ne po otočení displeje)
        if (savedInstanceState == null) {
            showFragment(KnivesFragment())
        }

        // menu dole přepíná fragmenty
        binding.btnKnives.setOnClickListener { showFragment(KnivesFragment()) }
        binding.btnInfo.setOnClickListener { showFragment(InfoFragment()) }
    }

    // vymění obsah kontejneru za zadaný fragment
    private fun showFragment(fragment: Fragment) {
        // z menu se začíná "od nuly" – zahodí se otevřený detail v historii
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    // detail vybraného nože – volá se ze seznamu (KnivesFragment)
    fun showDetail(index: Int) {
        val detailFragment = DetailFragment()
        detailFragment.arguments = Bundle().apply {
            putInt(DetailFragment.ARG_KNIFE_INDEX, index)
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, detailFragment)
            // uloží se do historie, takže tlačítko Zpět vrátí seznam
            .addToBackStack(null)
            .commit()
    }
}
