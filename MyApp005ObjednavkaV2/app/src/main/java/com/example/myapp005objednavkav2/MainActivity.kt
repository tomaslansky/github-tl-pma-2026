package com.example.myapp005objednavkav2

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapp005objednavkav2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    // Ceny v Kč (orientační ceny ze Steam Marketu, stejné jako v #4)
    companion object {
        const val PRICE_BUTTERFLY = 65_000
        const val PRICE_KARAMBIT = 53_000
        const val PRICE_SKELETON = 21_000
        const val PRICE_STATTRAK = 10_000
        const val PRICE_NAME_TAG = 50
        const val PRICE_FACTORY_NEW = 6_000
    }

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

        // Změna nože – nový obrázek a přepočet ceny
        // (lambda výrazy jako posluchače událostí, parametry nepotřebujeme -> _)
        binding.rgKnives.setOnCheckedChangeListener { _, _ ->
            updateImage()
            updatePrice()
        }

        // Kalkulace ceny – přepočet při každé změně výbavy
        binding.cbStatTrak.setOnCheckedChangeListener { _, _ -> updatePrice() }
        binding.cbNameTag.setOnCheckedChangeListener { _, _ -> updatePrice() }
        binding.cbFactoryNew.setOnCheckedChangeListener { _, _ -> updatePrice() }

        // výchozí cena hned po spuštění
        updatePrice()

        // Odeslání objednávky – výběr a cena se předají přes Intent na obrazovku rekapitulace
        binding.btnOrder.setOnClickListener {
            val intent = Intent(this, SummaryActivity::class.java)
            intent.putExtra("KNIFE", selectedKnife().text.toString())
            intent.putExtra("STATTRAK", binding.cbStatTrak.isChecked)
            intent.putExtra("NAME_TAG", binding.cbNameTag.isChecked)
            intent.putExtra("FACTORY_NEW", binding.cbFactoryNew.isChecked)
            intent.putExtra("PRICE", calculatePrice())
            startActivity(intent)
        }
    }

    // který nůž je vybraný (RadioGroup vrací id zaškrtnutého RadioButtonu, rbKnife1 je výchozí)
    private fun selectedKnife() = when (binding.rgKnives.checkedRadioButtonId) {
        binding.rbKnife2.id -> binding.rbKnife2
        binding.rbKnife3.id -> binding.rbKnife3
        else -> binding.rbKnife1
    }

    // obrázek podle vybraného nože
    private fun updateImage() {
        val image = when (selectedKnife()) {
            binding.rbKnife2 -> R.drawable.img_knife_karambit
            binding.rbKnife3 -> R.drawable.img_knife_skeleton
            else -> R.drawable.img_knife_butterfly
        }
        binding.ivKnife.setImageResource(image)
    }

    // cena vybraného nože + zaškrtnuté výbavy
    private fun calculatePrice(): Int {
        var price = when (selectedKnife()) {
            binding.rbKnife2 -> PRICE_KARAMBIT
            binding.rbKnife3 -> PRICE_SKELETON
            else -> PRICE_BUTTERFLY
        }

        if (binding.cbStatTrak.isChecked) price += PRICE_STATTRAK
        if (binding.cbNameTag.isChecked) price += PRICE_NAME_TAG
        if (binding.cbFactoryNew.isChecked) price += PRICE_FACTORY_NEW

        return price
    }

    private fun updatePrice() {
        binding.tvPrice.text = getString(R.string.price_label, calculatePrice())
    }
}
