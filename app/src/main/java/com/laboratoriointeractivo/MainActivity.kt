package com.pineroalarconlizardodemian.laboratoriointeractivo

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    companion object {
        const val MAX_ATOMS_PER_ELEMENT = 300_000
        const val TOTAL_ELEMENTS = 118
    }

    private lateinit var tvErrorBanner: TextView
    private lateinit var etAtomCount: EditText
    private lateinit var btnMix: Button
    private lateinit var rvPeriodicTable: RecyclerView

    private val selectedAtoms = mutableMapOf<Int, Int>()
    private var activeAtomicNumber: Int? = null
    private var isUpdatingInput = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvErrorBanner = findViewById(R.id.tvErrorBanner)
        etAtomCount = findViewById(R.id.etAtomCount)
        btnMix = findViewById(R.id.btnMix)
        rvPeriodicTable = findViewById(R.id.rvPeriodicTable)

        rvPeriodicTable.layoutManager = GridLayoutManager(this, 18)
        setupCountInputListener()
        setupMixButton()
    }

    fun onAtomTapped(atomicNumber: Int, tapCountForAtom: Int) {
        val previousAtomic = activeAtomicNumber
        activeAtomicNumber = atomicNumber

        val currentCount = selectedAtoms[atomicNumber] ?: 0
        if (currentCount < MAX_ATOMS_PER_ELEMENT) {
            selectedAtoms[atomicNumber] = (currentCount + 1).coerceAtMost(MAX_ATOMS_PER_ELEMENT)
        }

        val showNumericBox = tapCountForAtom >= 2 || (previousAtomic != null && previousAtomic != atomicNumber)
        etAtomCount.visibility = if (showNumericBox) View.VISIBLE else View.GONE

        syncInputWithActiveAtom()
        updateMixButtonVisibility()
    }

    private fun setupCountInputListener() {
        etAtomCount.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                if (isUpdatingInput) return
                val atomic = activeAtomicNumber ?: return
                val raw = s?.toString()?.trim().orEmpty()

                if (raw.isEmpty()) {
                    selectedAtoms.remove(atomic)
                    updateMixButtonVisibility()
                    return
                }

                val parsed = raw.toIntOrNull()
                if (parsed == null) {
                    setInputText(selectedAtoms[atomic]?.toString() ?: "")
                    return
                }

                if (parsed > MAX_ATOMS_PER_ELEMENT) {
                    setInputText(MAX_ATOMS_PER_ELEMENT.toString())
                    selectedAtoms[atomic] = MAX_ATOMS_PER_ELEMENT
                } else {
                    selectedAtoms[atomic] = parsed
                }

                updateMixButtonVisibility()
            }
        })
    }

    private fun setInputText(value: String) {
        isUpdatingInput = true
        etAtomCount.setText(value)
        etAtomCount.setSelection(etAtomCount.text.length)
        isUpdatingInput = false
    }

    private fun syncInputWithActiveAtom() {
        val atomic = activeAtomicNumber ?: return
        setInputText((selectedAtoms[atomic] ?: 0).toString())
    }

    private fun updateMixButtonVisibility() {
        val totalAtoms = selectedAtoms.values.sum()
        btnMix.visibility = if (totalAtoms >= 2) View.VISIBLE else View.GONE
    }

    private fun setupMixButton() {
        btnMix.setOnClickListener {
            tvErrorBanner.visibility = View.GONE
            val isValidCombination = evaluateAtomCombination(selectedAtoms)
            if (!isValidCombination) {
                tvErrorBanner.visibility = View.VISIBLE
            } else {
                // Aquí navegamos a la pantalla de formación de molécula (~3s)
            }
        }
    }

    private fun evaluateAtomCombination(atoms: Map<Int, Int>): Boolean {
        // Conectará con el motor químico en Python para validar los 118 elementos
        return atoms.isNotEmpty()
    }
}
