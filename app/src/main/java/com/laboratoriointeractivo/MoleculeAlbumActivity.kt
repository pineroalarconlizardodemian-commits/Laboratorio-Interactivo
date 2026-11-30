package com.pineroalarconlizardodemian.laboratoriointeractivo

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

data class SavedMolecule(
    val name: String,
    val formula: String,
    val summary: String
)

object MoleculeAlbumStore {
    const val MAX_ALBUM_SIZE = 35_000
    val items = mutableListOf<SavedMolecule>()

    fun addMolecule(name: String, formula: String, summary: String) {
        items.removeAll { it.name == name && it.formula == formula }
        if (items.size >= MAX_ALBUM_SIZE) {
            items.removeAt(0)
        }
        items.add(0, SavedMolecule(name, formula, summary))
    }
}

class MoleculeAlbumActivity : AppCompatActivity() {

    private val selectedIndices = mutableSetOf<Int>()
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_molecule_album)

        val btnDelete = findViewById<Button>(R.id.btnDeleteSelected)
        val btnMix = findViewById<Button>(R.id.btnMixSelected)
        val tvError = findViewById<TextView>(R.id.tvAlbumError)
        val lvMolecules = findViewById<ListView>(R.id.lvAlbumMolecules)
        lvMolecules.choiceMode = ListView.CHOICE_MODE_MULTIPLE

        fun refresh() {
            val rows = MoleculeAlbumStore.items.mapIndexed { i, mol ->
                val prefix = if (selectedIndices.contains(i)) "[Seleccionada] " else ""
                "$prefix${mol.name} (${mol.formula})"
            }
            lvMolecules.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, rows)
            val showActions = selectedIndices.isNotEmpty()
            btnDelete.visibility = if (showActions) View.VISIBLE else View.GONE
            btnMix.visibility = if (showActions) View.VISIBLE else View.GONE
        }

        refresh()

        lvMolecules.setOnItemClickListener { _, _, position, _ ->
            if (selectedIndices.isNotEmpty()) {
                toggle(position, tvError)
                refresh()
            } else if (position in MoleculeAlbumStore.items.indices) {
                val mol = MoleculeAlbumStore.items[position]
                startActivity(
                    Intent(this, MoleculeDetailActivity::class.java).apply {
                        putExtra(MoleculeDetailActivity.EXTRA_NAME, mol.name)
                        putExtra(MoleculeDetailActivity.EXTRA_FORMULA, mol.formula)
                        putExtra(MoleculeDetailActivity.EXTRA_SUMMARY, mol.summary)
                    }
                )
            }
        }

        lvMolecules.setOnItemLongClickListener { _, _, position, _ ->
            toggle(position, tvError)
            refresh()
            true
        }

        btnDelete.setOnClickListener {
            selectedIndices.sortedDescending().forEach { idx ->
                if (idx in MoleculeAlbumStore.items.indices) {
                    MoleculeAlbumStore.items.removeAt(idx)
                }
            }
            selectedIndices.clear()
            tvError.visibility = View.GONE
            refresh()
        }

        btnMix.setOnClickListener {
            tvError.visibility = View.GONE
            handler.postDelayed({
                tvError.visibility = View.VISIBLE
                tvError.text = "Error: la mezcla de moléculas que quieres hacer formarían una molécula inexistente, es imposible tanto en la vida real como en la aplicación."
            }, 3000L)
        }
    }

    private fun toggle(position: Int, tvError: TextView) {
        if (selectedIndices.contains(position)) {
            selectedIndices.remove(position)
        } else {
            if (selectedIndices.size >= MoleculeAlbumStore.MAX_ALBUM_SIZE) {
                tvError.visibility = View.VISIBLE
                tvError.text = "Máximo de ${MoleculeAlbumStore.MAX_ALBUM_SIZE} moléculas seleccionadas."
                return
            }
            selectedIndices.add(position)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
