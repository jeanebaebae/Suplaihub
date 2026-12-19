package com.example.suplaihub

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_main)

        val rootLayout = findViewById<View>(R.id.rootLayout)
        val bottomNav = findViewById<View>(R.id.clientBottomNav)
        val baseBottomNavPadding = bottomNav.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            rootLayout.setPadding(bars.left, bars.top, bars.right, 0)
            bottomNav.setPadding(
                bottomNav.paddingLeft,
                bottomNav.paddingTop,
                bottomNav.paddingRight,
                baseBottomNavPadding + bars.bottom
            )
            insets
        }

        supportFragmentManager.addOnBackStackChangedListener {
            syncNavbarWithCurrentFragment()
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.clientFragmentContainer, HomeFragment())
                .commit()
            ClientNavHelper.setActiveTab(this, ClientNavHelper.Tab.HOME)
        } else {
            syncNavbarWithCurrentFragment()
        }

        findViewById<View>(R.id.navHomeContainer).setOnClickListener {
            switchToTab(HomeFragment(), ClientNavHelper.Tab.HOME)
        }

        findViewById<View>(R.id.navSearchContainer).setOnClickListener {
            switchToTab(SearchFragment(), ClientNavHelper.Tab.SEARCH)
        }

        findViewById<View>(R.id.navAccountContainer).setOnClickListener {
            switchToTab(ProfileFragment(), ClientNavHelper.Tab.ACCOUNT)
        }
    }

    private fun switchToTab(fragment: Fragment, tab: ClientNavHelper.Tab) {
        val current = supportFragmentManager.findFragmentById(R.id.clientFragmentContainer)
        if (current != null && current::class == fragment::class) {
            return
        }
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.clientFragmentContainer, fragment)
            .commit()
        ClientNavHelper.setActiveTab(this, tab)
    }

    fun openSearch(query: String = "", openSupplierTab: Boolean = false) {
        val fragment = SearchFragment.newInstance(query, openSupplierTab)
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(R.id.clientFragmentContainer, fragment)
            .addToBackStack("search")
            .commit()
        ClientNavHelper.setActiveTab(this, ClientNavHelper.Tab.SEARCH)
    }

    fun openSupplierDetail(supplierId: String? = null, supplierName: String? = null) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(
                R.id.clientFragmentContainer,
                SupplierDetailFragment.newInstance(supplierId, supplierName)
            )
            .addToBackStack("supplier_detail")
            .commit()
        ClientNavHelper.setActiveTab(this, ClientNavHelper.Tab.NONE)
    }

    fun openCart() {
        val current = supportFragmentManager.findFragmentById(R.id.clientFragmentContainer)
        if (current is CartFragment) return
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(R.id.clientFragmentContainer, CartFragment())
            .addToBackStack("cart")
            .commit()
        ClientNavHelper.setActiveTab(this, ClientNavHelper.Tab.NONE)
    }

    private fun syncNavbarWithCurrentFragment() {
        val tab = when (supportFragmentManager.findFragmentById(R.id.clientFragmentContainer)) {
            is HomeFragment -> ClientNavHelper.Tab.HOME
            is SearchFragment -> ClientNavHelper.Tab.SEARCH
            is ProfileFragment -> ClientNavHelper.Tab.ACCOUNT
            else -> ClientNavHelper.Tab.NONE
        }
        ClientNavHelper.setActiveTab(this, tab)
    }
}
