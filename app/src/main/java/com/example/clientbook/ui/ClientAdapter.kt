package com.example.clientbook.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.clientbook.R
import com.example.clientbook.model.Category
import com.example.clientbook.model.Client

class ClientAdapter(
    private val getCategoryTitle: (Int) -> String,
    private val onItemClick: (Int) -> Unit,
    private val onDeleteClick: (Int) -> Unit
) : ListAdapter<Client, ClientAdapter.ClientViewHolder>(ClientDiffCallback()) {

    class ClientViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val root: View = view.findViewById(R.id.client_item_root)
        val nameText: TextView = view.findViewById(R.id.text_client_name)
        val contactText: TextView = view.findViewById(R.id.text_client_contact)
        val typeText: TextView = view.findViewById(R.id.text_client_type)
        val categoryText: TextView = view.findViewById(R.id.text_client_category)
        val deleteButton: Button = view.findViewById(R.id.button_delete_client)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClientViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_client, parent, false)
        return ClientViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClientViewHolder, position: Int) {
        val client = getItem(position)

        holder.nameText.text = client.name
        holder.contactText.text = buildContactText(client)
        holder.typeText.text = client.type.displayName()
        holder.categoryText.text = getCategoryTitle(client.categoryId)

        holder.root.setOnClickListener {
            onItemClick(client.id)
        }

        holder.deleteButton.setOnClickListener {
            onDeleteClick(client.id)
        }
    }

    private fun buildContactText(client: Client): String {
        val parts = listOf(client.email, client.phone).filter { it.isNotBlank() }
        return if (parts.isEmpty()) "No contact info" else parts.joinToString(" • ")
    }

    private class ClientDiffCallback : DiffUtil.ItemCallback<Client>() {
        override fun areItemsTheSame(oldItem: Client, newItem: Client): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Client, newItem: Client): Boolean {
            return oldItem == newItem
        }
    }
}
