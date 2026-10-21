package com.example.myapp005objednavkav2

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapp005objednavkav2.databinding.ActivitySummaryBinding

class SummaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySummaryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //enableEdgeToEdge()

        // Inicializace ViewBindingu
        binding = ActivitySummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ochrana před překryvem systémovými lištami
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Přidá vnitřní okraj (padding) odpovídající velikosti horní a spodní systémové lišty
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Načtení dat z Intentu (klíče musí odpovídat putExtra v MainActivity)
        val knife = intent.getStringExtra("KNIFE")
        val statTrak = intent.getBooleanExtra("STATTRAK", false)
        val nameTag = intent.getBooleanExtra("NAME_TAG", false)
        val factoryNew = intent.getBooleanExtra("FACTORY_NEW", false)
        val price = intent.getIntExtra("PRICE", 0)

        // Sestavení textového přehledu – každá zaškrtnutá výbava na vlastní řádek
        val extras = mutableListOf<String>()
        if (statTrak) extras.add("- StatTrak™ počítadlo zabití")
        if (nameTag) extras.add("- vlastní jmenovka (Name Tag)")
        if (factoryNew) extras.add("- stav Factory New")
        if (extras.isEmpty()) extras.add("- žádná")

        binding.tvSelectedKnife.text = getString(R.string.summary_knife, knife)
        binding.tvExtras.text = getString(R.string.summary_extras, extras.joinToString("\n"))
        binding.tvFinalPrice.text = getString(R.string.price_label, price)

        // Zpět k úpravě – ukončí tuto aktivitu a vrátí se na MainActivity (výběr zůstane zachovaný)
        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}
