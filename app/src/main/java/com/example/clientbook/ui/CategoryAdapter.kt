package com.example.clientbook.ui

import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.clientbook.R
import com.example.clientbook.model.Category

class CategoryAdapter : ListAdapter<Category, CategoryAdapter.CategoryViewHolder>(CategoryDiffCallback()) {

    private val editedCategories = mutableMapOf<Int, Category>()

    class CategoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val contentLayout: LinearLayout = view.findViewById(R.id.layout_category_content)
        val titleText: TextView = view.findViewById(R.id.text_category_title)
        val cashbackText: TextView = view.findViewById(R.id.text_category_cashback)
        val editTitle: EditText = view.findViewById(R.id.edit_category_title)
        val editCashback: EditText = view.findViewById(R.id.edit_category_cashback)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = getItem(position)
        val displayCategory = editedCategories[category.id] ?: category

        holder.editTitle.removeTextChangedListener(holder.editTitle.tag as? TextWatcher)
        holder.editCashback.removeTextChangedListener(holder.editCashback.tag as? TextWatcher)

        holder.titleText.visibility = View.VISIBLE
        holder.cashbackText.visibility = View.VISIBLE
        holder.editTitle.visibility = View.GONE
        holder.editCashback.visibility = View.GONE

        holder.titleText.text = displayCategory.title
        holder.cashbackText.text = "Cashback: ${displayCategory.cashback}"
        holder.editTitle.setText(displayCategory.title)
        holder.editCashback.setText(displayCategory.cashback)

        val backgroundColor = when (displayCategory.title.uppercase()) {
            "VIP" -> R.color.category_vip
            "PREMIUM" -> R.color.category_premium
            else -> R.color.category_regular
        }
        holder.contentLayout.setBackgroundColor(
            ContextCompat.getColor(holder.itemView.context, backgroundColor)
        )

        holder.itemView.setOnClickListener {
            if (holder.editTitle.visibility == View.GONE) {
                holder.titleText.visibility = View.GONE
                holder.cashbackText.visibility = View.GONE
                holder.editTitle.visibility = View.VISIBLE
                holder.editCashback.visibility = View.VISIBLE
                holder.editTitle.requestFocus()
            }
        }

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                editedCategories[category.id] = category.copy(
                    title = holder.editTitle.text.toString(),
                    cashback = holder.editCashback.text.toString()
                )
            }
        }

        holder.editTitle.tag = watcher
        holder.editCashback.tag = watcher
        holder.editTitle.addTextChangedListener(watcher)
        holder.editCashback.addTextChangedListener(watcher)
    }

    fun getEditedCategories(): List<Category> {
        val updatedList = currentList.toMutableList()
        editedCategories.forEach { (id, editedCategory) ->
            val index = updatedList.indexOfFirst { it.id == id }
            if (index != -1) {
                updatedList[index] = editedCategory
            }
        }
        return updatedList
    }

    fun clearEditMode() {
        editedCategories.clear()
        notifyDataSetChanged()
    }

    private class CategoryDiffCallback : DiffUtil.ItemCallback<Category>() {
        override fun areItemsTheSame(oldItem: Category, newItem: Category): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Category, newItem: Category): Boolean {
            return oldItem == newItem
        }
    }
}
