package com.pineroalarconlizardodemian.laboratoriointeractivo

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.pineroalarconlizardodemian.laboratoriointeractivo.render.FormationCanvasView
import com.pineroalarconlizardodemian.laboratoriointeractivo.render.PythonBridge

class MoleculeFormationActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ATOM_MAP = "extra_atom_map"
        private const val BOND_DURATION_MS = 3000L
        private const val TICK_MS = 25L
    }

    private val handler = Handler(Looper.getMainLooper())
    private var startHoldMs = 0L
    private var isHolding = false

    private lateinit var progressBonding: LinearProgressIndicator
    private lateinit var tvStatusMessage: TextView
    private var canvasView: FormationCanvasView? = null
    private var atomCounts: Map<String, Int> = emptyMap()

    private val bondingRunnable = object : Runnable {
        override fun run() {
            if (!isHolding) return
            val elapsed = SystemClock.elapsedRealtime() - startHoldMs
            val clamped = elapsed.coerceAtMost(BOND_DURATION_MS)
            progressBonding.progress = clamped.toInt()
            canvasView?.setMergeProgress(clamped.toFloat() / BOND_DURATION_MS.toFloat())

            if (elapsed >= BOND_DURATION_MS) {
                isHolding = false
                finishBonding()
            } else {
                handler.postDelayed(this, TICK_MS)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_molecule_formation)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val tvSelectedAtomsValue = findViewById<TextView>(R.id.tvSelectedAtomsValue)
        val btnHoldToFormMolecule = findViewById<MaterialButton>(R.id.btnHoldToFormMolecule)
        progressBonding = findViewById(R.id.progressBonding)
        tvStatusMessage = findViewById(R.id.tvStatusMessage)

        @Suppress("UNCHECKED_CAST")
        atomCounts = (intent.getSerializableExtra(EXTRA_ATOM_MAP) as? HashMap<String, Int>) ?: emptyMap()

        tvSelectedAtomsValue.text = if (atomCounts.isEmpty()) {
            "Sin átomos seleccionados"
        } else {
            atomCounts.entries.joinToString(" + ") { (sym, qty) ->
                if (qty in 2..300_000) "$sym ($qty)" else sym
            }
        }

        btnBack.setOnClickListener { finish() }

        btnHoldToFormMolecule.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startBonding()
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (isHolding) {
                        cancelBonding()
                        view.performClick()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun startBonding() {
        handler.removeCallbacks(bondingRunnable)
        isHolding = true
        startHoldMs = SystemClock.elapsedRealtime()
        progressBonding.progress = 0
        canvasView?.setMergeProgress(0f)
        tvStatusMessage.setTextColor(Color.parseColor("#38BDF8"))
        tvStatusMessage.text = "Formando enlace... mantén presionado 3 segundos."
        handler.post(bondingRunnable)
    }

    private fun cancelBonding() {
        isHolding = false
        handler.removeCallbacks(bondingRunnable)
        progressBonding.progress = 0
        canvasView?.setMergeProgress(0f)
        tvStatusMessage.setTextColor(Color.parseColor("#94A3B8"))
        tvStatusMessage.text = "Se soltó antes de los 3 segundos. Intenta de nuevo."
    }

    private fun finishBonding() {
        val result = try {
            PythonBridge.validateAtomMix(this, atomCounts)
        } catch (_: Exception) {
            null
        }

        if (result == null || !result.valid) {
            tvStatusMessage.setTextColor(Color.parseColor("#EF4444"))
            tvStatusMessage.text = result?.reason
                ?: "Error: la mezcla de átomos que quieres hacer formarían una molécula inexistente, es imposible tanto en la vida real como en la aplicación."
            return
        }

        tvStatusMessage.setTextColor(Color.parseColor("#22C55E"))
        tvStatusMessage.text = "Molécula formada: ${result.name} (${result.formula})"

        startActivity(
            Intent(this, MoleculeDetailActivity::class.java).apply {
                putExtra(MoleculeDetailActivity.EXTRA_NAME, result.name)
                putExtra(MoleculeDetailActivity.EXTRA_FORMULA, result.formula)
                putExtra(MoleculeDetailActivity.EXTRA_SUMMARY, result.summary)
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(bondingRunnable)
    }
}
