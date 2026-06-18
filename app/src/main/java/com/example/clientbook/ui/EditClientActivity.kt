package com.example.clientbook.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.clientbook.ClientBookApplication
import com.example.clientbook.R
import com.example.clientbook.model.Category
import com.example.clientbook.model.ClientType
import com.example.clientbook.viewmodel.ClientFormContract.Effect
import com.example.clientbook.viewmodel.ClientFormContract.Intent
import com.example.clientbook.viewmodel.ClientFormContract.State
import com.example.clientbook.viewmodel.ClientFormViewModel
import kotlinx.coroutines.launch

class EditClientActivity : AppCompatActivity() {

    private val viewModel: ClientFormViewModel by viewModels {
        (application as ClientBookApplication).appContainer.clientFormViewModelFactory(
            intent.getIntExtra(EXTRA_CLIENT_ID, ClientFormViewModel.NEW_CLIENT_ID)
        )
    }

    private lateinit var titleTextView: TextView
    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var notesEditText: EditText
    private lateinit var typeRadioGroup: RadioGroup
    private lateinit var individualRadioButton: RadioButton
    private lateinit var companyRadioButton: RadioButton
    private lateinit var categorySpinner: Spinner
    private lateinit var deleteButton: Button

    private var categories: List<Category> = emptyList()
    private var formRendered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_client)

        setupEdgeToEdge()
        bindViews()
        bindClicks()
        observeMvi()
    }

    private fun setupEdgeToEdge() {
        val rootView = findViewById<View>(R.id.edit_client_root)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun bindViews() {
        titleTextView = findViewById(R.id.text_form_title)
        nameEditText = findViewById(R.id.edit_text_name)
        emailEditText = findViewById(R.id.edit_text_email)
        phoneEditText = findViewById(R.id.edit_text_phone)
        notesEditText = findViewById(R.id.edit_text_notes)
        typeRadioGroup = findViewById(R.id.radio_group_client_type)
        individualRadioButton = findViewById(R.id.radio_individual)
        companyRadioButton = findViewById(R.id.radio_company)
        categorySpinner = findViewById(R.id.spinner_category)
        deleteButton = findViewById(R.id.button_delete)
    }

    private fun bindClicks() {
        findViewById<ImageButton>(R.id.button_back).setOnClickListener {
            viewModel.accept(Intent.BackClicked)
        }

        findViewById<Button>(R.id.button_cancel).setOnClickListener {
            viewModel.accept(Intent.CancelClicked)
        }

        findViewById<Button>(R.id.button_save).setOnClickListener {
            sendSaveIntent()
        }

        deleteButton.setOnClickListener {
            viewModel.accept(Intent.DeleteClicked)
        }
    }

    private fun observeMvi() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect(::render)
                }
                launch {
                    viewModel.effect.collect(::handleEffect)
                }
            }
        }
    }

    private fun render(state: State) {
        categories = state.categories
        titleTextView.text = state.toolbarTitle
        deleteButton.visibility = if (state.isDeleteVisible) View.VISIBLE else View.GONE
        setClientTypeEnabled(state.isClientTypeEnabled)
        setupCategorySpinner(state.categories)

        if (!formRendered) {
            fillFields(state)
            formRendered = true
        }
    }

    private fun setupCategorySpinner(categories: List<Category>) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories.map { category -> category.title }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter
    }

    private fun fillFields(state: State) {
        nameEditText.setText(state.name)
        emailEditText.setText(state.email)
        phoneEditText.setText(state.phone)
        notesEditText.setText(state.notes)

        when (state.type) {
            ClientType.INDIVIDUAL -> individualRadioButton.isChecked = true
            ClientType.COMPANY -> companyRadioButton.isChecked = true
        }

        val categoryIndex = categories.indexOfFirst { category -> category.id == state.categoryId }
        if (categoryIndex != -1) {
            categorySpinner.setSelection(categoryIndex)
        }
    }

    private fun sendSaveIntent() {
        nameEditText.error = null

        val selectedCategoryId = categories
            .getOrNull(categorySpinner.selectedItemPosition)
            ?.id

        viewModel.accept(
            Intent.SaveClicked(
                name = nameEditText.text.toString(),
                email = emailEditText.text.toString(),
                phone = phoneEditText.text.toString(),
                type = ClientType.fromRadio(companyRadioButton.isChecked),
                categoryId = selectedCategoryId,
                notes = notesEditText.text.toString()
            )
        )
    }

    private fun handleEffect(effect: Effect) {
        when (effect) {
            Effect.CloseScreen -> finish()
            is Effect.ShowMessage -> Toast.makeText(this, effect.message, Toast.LENGTH_SHORT).show()
            is Effect.ShowNameError -> nameEditText.error = effect.message
        }
    }

    private fun setClientTypeEnabled(enabled: Boolean) {
        individualRadioButton.isEnabled = enabled
        companyRadioButton.isEnabled = enabled
        typeRadioGroup.isEnabled = enabled
    }

    companion object {
        const val EXTRA_CLIENT_ID = "extra_client_id"
    }
}
