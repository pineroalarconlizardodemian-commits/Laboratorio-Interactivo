package com.pineroalarconlizardodemian.laboratoriointeractivo.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pineroalarconlizardodemian.laboratoriointeractivo.R
import com.pineroalarconlizardodemian.laboratoriointeractivo.model.PeriodicElement

class PeriodicTableAdapter(
    private val elements: List<PeriodicElement>,
    private val onElementClick: (PeriodicElement, Int) -> Unit
) : RecyclerView.Adapter<PeriodicTableAdapter.ElementViewHolder>() {

    private val tapCounts = mutableMapOf<Int, Int>()
    private val selectedCounts = mutableMapOf<Int, Int>()

    inner class ElementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvSymbol: TextView = itemView.findViewById(R.id.tvElementSymbol)
        val tvNumber: TextView = itemView.findViewById(R.id.tvAtomicNumber)
        val tvSelectedQty: TextView = itemView.findViewById(R.id.tvSelectedQuantity)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ElementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_periodic_element, parent, false)
        return ElementViewHolder(view)
    }

    override fun onBindViewHolder(holder: ElementViewHolder, position: Int) {
        val element = elements[position]
        holder.tvNumber.text = element.atomicNumber.toString()
        holder.tvSymbol.text = element.symbol

        val qty = selectedCounts[element.atomicNumber] ?: 0
        if (qty > 0) {
            holder.tvSelectedQty.visibility = View.VISIBLE
            holder.tvSelectedQty.text = qty.toString()
            holder.itemView.alpha = 1.0f
        } else {
            holder.tvSelectedQty.visibility = View.GONE
            holder.itemView.alpha = 0.9f
        }

        holder.itemView.setOnClickListener {
            val nextTap = (tapCounts[element.atomicNumber] ?: 0) + 1
            tapCounts[element.atomicNumber] = nextTap
            onElementClick(element, nextTap)
        }
    }

    override fun getItemCount(): Int = elements.size

    fun updateSelectionCounts(newCounts: Map<Int, Int>) {
        selectedCounts.clear()
        selectedCounts.putAll(newCounts)
        notifyDataSetChanged()
    }
}
