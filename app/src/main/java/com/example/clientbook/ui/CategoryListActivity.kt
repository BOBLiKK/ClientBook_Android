package com.example.clientbook.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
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
import com.example.clientbook.viewmodel.CategoryContract.Effect
import com.example.clientbook.viewmodel.CategoryContract.Intent
import com.example.clientbook.viewmodel.CategoryContract.State
import com.example.clientbook.viewmodel.CategoryViewModel
import com.google.android.material.navigation.NavigationView
import kotlinx.coroutines.launch

class CategoryListActivity : AppCompatActivity() {

    private val viewModel: CategoryViewModel by viewModels {
        (application as ClientBookApplication).appContainer.categoryViewModelFactory
    }

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var adapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_category_list)

        setupEdgeToEdge()
        setupDrawer()
        setupRecyclerView()
        bindClicks()
        observeMvi()
        setupBackHandler()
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
            checkedItemId = R.id.nav_categories
        )
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.recycler_view_categories)
        adapter = CategoryAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun bindClicks() {
        findViewById<Button>(R.id.button_save_all).setOnClickListener {
            viewModel.accept(Intent.SaveCategoriesClicked(adapter.getEditedCategories()))
            adapter.clearEditMode()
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
        adapter.submitList(state.categories)
        supportActionBar?.title = state.toolbarTitle
    }

    private fun handleEffect(effect: Effect) {
        when (effect) {
            is Effect.ShowMessage -> Toast.makeText(this, effect.message, Toast.LENGTH_SHORT).show()
        }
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
