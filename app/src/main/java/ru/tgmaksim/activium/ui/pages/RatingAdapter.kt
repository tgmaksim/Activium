package ru.tgmaksim.activium.ui.pages

import android.view.View
import android.view.ViewGroup
import android.view.LayoutInflater
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager

import androidx.appcompat.content.res.AppCompatResources

import ru.tgmaksim.activium.R
import ru.tgmaksim.activium.ui.core.toUi
import ru.tgmaksim.activium.utilities.Utilities
import ru.tgmaksim.activium.ui.core.UiMarksOther
import ru.tgmaksim.activium.databinding.ItemMarksRatingBinding

class RatingAdapter(
    private val showNumber: Boolean
) : ListAdapter<UiMarksOther, RecyclerView.ViewHolder>(Diff()) {
    companion object {
        private const val TYPE_PERSON = 0
        private const val TYPE_ELLIPSIS = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (getItem(position).isEllipsis)
            TYPE_ELLIPSIS
        else
            TYPE_PERSON
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        if (viewType == TYPE_ELLIPSIS) {
            val textView = android.widget.TextView(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                gravity = android.view.Gravity.CENTER
                text = "…"
                textSize = 20f
                setTextColor(
                    androidx.core.content.ContextCompat.getColor(
                        context,
                        R.color.text_primary
                    )
                )
                setPadding(0, 4.dp, 0, 4.dp)
            }

            return EllipsisViewHolder(textView)
        }

        val ui = ItemMarksRatingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(ui)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)

        if (holder is ViewHolder)
            holder.bind(item, showNumber)
    }

    class ViewHolder(val ui: ItemMarksRatingBinding) : RecyclerView.ViewHolder(ui.root) {
        init {
            ui.logs.layoutManager = LinearLayoutManager(
                ui.root.context,
                LinearLayoutManager.HORIZONTAL,
                false
            )
        }

        fun bind(item: UiMarksOther, showNumber: Boolean) {
            ui.studentName.text = item.name
            ui.number.text = item.number?.let { ui.root.context.getString(R.string.person_number, it + 1) }
            ui.number.visibility = if (showNumber) View.VISIBLE else View.GONE
            ui.infoButton.visibility = if (item.isOldMark) View.VISIBLE else View.GONE

            val adapter = (ui.logs.adapter as? MarkLogAdapter) ?: MarkLogAdapter().also {
                ui.logs.adapter = it
            }
            adapter.submitList(item.marks.toUi())

            if (item.isOldMark) {
                ui.root.background = AppCompatResources.getDrawable(ui.root.context, R.drawable.old_rating_mark_bg)
            } else {
                ui.root.background = null
            }

            ui.ratingArrowUp.visibility = if (item.isRatingUp == true) View.VISIBLE else View.GONE
            ui.ratingArrowDown.visibility = if (item.isRatingUp == false) View.VISIBLE else View.GONE

            ui.infoButton.setOnClickListener {
                Utilities.showText(ui.root.context, R.string.old_mark_info, long = true)
            }
        }
    }

    private val Int.dp: Int
        get() = (this * android.content.res.Resources.getSystem().displayMetrics.density).toInt()

    class EllipsisViewHolder(view: android.widget.TextView) :
        RecyclerView.ViewHolder(view)

    class Diff : DiffUtil.ItemCallback<UiMarksOther>() {
        override fun areItemsTheSame(a: UiMarksOther, b: UiMarksOther) = a == b
        override fun areContentsTheSame(a: UiMarksOther, b: UiMarksOther) = a == b
    }
}