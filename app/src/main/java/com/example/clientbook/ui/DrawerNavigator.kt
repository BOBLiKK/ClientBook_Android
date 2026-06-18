package com.example.clientbook.ui

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.widget.Toolbar
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.example.clientbook.R
import com.google.android.material.navigation.NavigationView

object DrawerNavigator {

    fun setup(
        activity: Activity,
        drawerLayout: DrawerLayout,
        navigationView: NavigationView,
        toolbar: Toolbar,
        checkedItemId: Int
    ): ActionBarDrawerToggle {
        val toggle = ActionBarDrawerToggle(
            activity,
            drawerLayout,
            toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        navigationView.setCheckedItem(checkedItemId)
        navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_clients -> {
                    if (activity !is MainActivity) {
                        val intent = Intent(activity, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        activity.startActivity(intent)
                    }
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_categories -> {
                    if (activity !is CategoryListActivity) {
                        activity.startActivity(Intent(activity, CategoryListActivity::class.java))
                    }
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_about -> {
                    if (activity !is AboutActivity) {
                        activity.startActivity(Intent(activity, AboutActivity::class.java))
                    }
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                else -> false
            }
        }
        return toggle
    }
}
