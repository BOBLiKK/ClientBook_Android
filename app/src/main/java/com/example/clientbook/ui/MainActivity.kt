package com.example.clientbook.ui

import android.content.Intent as AndroidIntent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.clientbook.ClientBookApplication
import com.example.clientbook.R
import com.example.clientbook.model.Category
import com.example.clientbook.viewmodel.ClientListContract.Effect
import com.example.clientbook.viewmodel.ClientListContract.Intent
import com.example.clientbook.viewmodel.ClientListContract.State
import com.example.clientbook.viewmodel.ClientListViewModel
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: ClientListViewModel by viewModels {
        (application as ClientBookApplication).appContainer.clientListViewModelFactory
    }

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var adapter: ClientAdapter
    private lateinit var emptyTextView: TextView

    private var categories: List<Category> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        setupEdgeToEdge()
        setupDrawer()
        setupRecyclerView()
        setupAddButton()
        observeMvi()
        setupBackHandler()
    }

    override fun onResume() {
        super.onResume()
        viewModel.accept(Intent.LoadClients)
    }

    private fun setupEdgeToEdge() {
        val mainView = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupDrawer() {
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        drawerLayout = findViewById(R.id.drawer_layout)
        navigationView = findViewById(R.id.nav_view)
        toggle = DrawerNavigator.setup(
            activity = this,
            drawerLayout = drawerLayout,
            navigationView = navigationView,
            toolbar = toolbar,
            checkedItemId = R.id.nav_clients
        )
    }

    private fun setupRecyclerView() {
        emptyTextView = findViewById(R.id.text_empty_clients)
        val recyclerView = findViewById<RecyclerView>(R.id.recycler_view_clients)
        adapter = ClientAdapter(
            getCategoryTitle = { categoryId ->
                categories.find { category -> category.id == categoryId }?.title ?: "NO CATEGORY"
            },
            onItemClick = { clientId ->
                viewModel.accept(Intent.EditClientClicked(clientId))
            },
            onDeleteClick = { clientId ->
                viewModel.accept(Intent.DeleteClientClicked(clientId))
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun setupAddButton() {
        findViewById<Button>(R.id.button_add_client).setOnClickListener {
            viewModel.accept(Intent.AddClientClicked)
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
        adapter.submitList(state.clients)
        emptyTextView.visibility = if (state.isEmpty) View.VISIBLE else View.GONE
        supportActionBar?.title = state.toolbarTitle
    }

    private fun handleEffect(effect: Effect) {
        when (effect) {
            Effect.OpenAddClientScreen -> openClientForm(null)
            is Effect.OpenEditClientScreen -> openClientForm(effect.clientId)
            is Effect.ShowMessage -> Toast.makeText(this, effect.message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun openClientForm(clientId: Int?) {
        val intent = AndroidIntent(this, EditClientActivity::class.java)
        if (clientId != null) {
            intent.putExtra(EditClientActivity.EXTRA_CLIENT_ID, clientId)
        }
        startActivity(intent)
    }

    private fun setupBackHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }
}
