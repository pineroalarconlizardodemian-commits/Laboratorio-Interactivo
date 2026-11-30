package com.pineroalarconlizardodemian.laboratoriointeractivo

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.pineroalarconlizardodemian.laboratoriointeractivo.render.FormationCanvasView

class MoleculeDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NAME = "extra_name"
        const val EXTRA_FORMULA = "extra_formula"
        const val EXTRA_SUMMARY = "extra_summary"
        private const val MAX_NAME_CHARS = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_molecule_detail)

        val fullName = intent.getStringExtra(EXTRA_NAME) ?: "Molécula"
        val formula = intent.getStringExtra(EXTRA_FORMULA) ?: ""
        val summary = intent.getStringExtra(EXTRA_SUMMARY) ?: "Sin información disponible."

        val btnBackToAlbum = findViewById<ImageButton>(R.id.btnBackToAlbum)
        val tvTitle = findViewById<TextView>(R.id.tvMoleculeTitle)
        val tvFormula = findViewById<TextView>(R.id.tvMoleculeFormula)
        val tvSummary = findViewById<TextView>(R.id.tvMoleculeSummary)
        val btnExpandName = findViewById<ImageButton>(R.id.btnExpandName)
        val scrollFullName = findViewById<HorizontalScrollView>(R.id.scrollFullName)
        val tvFullNameScrollable = findViewById<TextView>(R.id.tvFullNameScrollable)
        val btnCloseFullName = findViewById<ImageButton>(R.id.btnCloseFullName)
        val canvas = findViewById<FormationCanvasView>(R.id.canvasMoleculeDetail)

        tvTitle.text = if (fullName.length > MAX_NAME_CHARS) {
            fullName.take(MAX_NAME_CHARS) + "..."
        } else {
            fullName
        }
        tvFormula.text = formula
        tvSummary.text = summary
        tvFullNameScrollable.text = fullName

        btnExpandName.setOnClickListener { scrollFullName.visibility = View.VISIBLE }
        btnCloseFullName.setOnClickListener { scrollFullName.visibility = View.GONE }

        btnBackToAlbum.setOnClickListener {
            MoleculeAlbumStore.addMolecule(fullName, formula, summary)
            startActivity(Intent(this, MoleculeAlbumActivity::class.java))
            finish()
        }

        canvas.setNodes(
            listOf(FormationCanvasView.AtomNode(formula.ifEmpty { "M" }, 1, Color.parseColor("#0284C7")))
        )
        canvas.setMergeProgress(1f)
    }
}
