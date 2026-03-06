package com.example.dailyplannerapp

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView

class PlanAdapter(
    private val context: Context,
    private val plans: MutableList<Plan>,
    private val onDeleteClickListener: (Int) -> Unit
) : BaseAdapter() {

    private val expandedPositions = mutableSetOf<Int>()

    override fun getCount(): Int = plans.size
    override fun getItem(position: Int): Any = plans[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_plan, parent, false)
        val plan = plans[position]

        val summaryContainer = view.findViewById<LinearLayout>(R.id.summaryContainer)
        val textTitleSummary = view.findViewById<TextView>(R.id.textTitleSummary)
        val textExecutionTimeSummary = view.findViewById<TextView>(R.id.textExecutionTimeSummary)
        val deletePlanButton = view.findViewById<ImageButton>(R.id.deletePlanButton)

        val detailsContainer = view.findViewById<LinearLayout>(R.id.detailsContainer)
        val textTitleDetail = view.findViewById<TextView>(R.id.textTitleDetail)
        val textDescription = view.findViewById<TextView>(R.id.textDescription)
        val textCreationTimeDetail = view.findViewById<TextView>(R.id.textCreationTimeDetail)
        val textExecutionTimeDetail = view.findViewById<TextView>(R.id.textExecutionTimeDetail)

        // Populate Collapsed View
        textTitleSummary.text = plan.title
        textExecutionTimeSummary.text = plan.executionTime

        // Populate Expanded View
        textTitleDetail.text = plan.title
        textDescription.text = plan.description
        textCreationTimeDetail.text = "Created: ${plan.creationTime}"
        textExecutionTimeDetail.text = "Scheduled on: ${plan.executionTime}"

        // Handle expansion state
        if (expandedPositions.contains(position)) {
            detailsContainer.visibility = View.VISIBLE
            summaryContainer.visibility = View.VISIBLE // Keep summary visible for title/delete button
            textTitleSummary.visibility = View.GONE // Hide summary title when expanded if desired, or keep it
        } else {
            detailsContainer.visibility = View.GONE
            summaryContainer.visibility = View.VISIBLE
            textTitleSummary.visibility = View.VISIBLE
        }

        view.setOnClickListener {
            if (expandedPositions.contains(position)) {
                expandedPositions.remove(position)
            } else {
                expandedPositions.add(position)
            }
            notifyDataSetChanged()
        }

        deletePlanButton.setOnClickListener {
            onDeleteClickListener(position)
        }

        return view
    }
}
