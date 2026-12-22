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
import com.example.suplaihub.data.model.ProductDto

class SupplierDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_supplier_dashboard)

        val rootLayout = findViewById<View>(R.id.rootLayout)
        val bottomNav = findViewById<View>(R.id.supplierBottomNav)
        val baseBottomNavPadding = bottomNav.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val isImeVisible = insets.isVisible(WindowInsetsCompat.Type.ime())

            bottomNav.visibility = if (isImeVisible) View.GONE else View.VISIBLE
            rootLayout.setPadding(
                bars.left,
                bars.top,
                bars.right,
                if (isImeVisible) ime.bottom else 0
            )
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
                .replace(R.id.supplierFragmentContainer, SupplierDashboardFragment())
                .commit()
            SupplierNavHelper.setActiveTab(this, SupplierNavHelper.Tab.HOME)
        } else {
            syncNavbarWithCurrentFragment()
        }

        findViewById<View>(R.id.navSupplierHome).setOnClickListener {
            switchToTab(SupplierDashboardFragment(), SupplierNavHelper.Tab.HOME)
        }

        findViewById<View>(R.id.navSupplierAccount).setOnClickListener {
            switchToTab(SupplierProfileFragment(), SupplierNavHelper.Tab.ACCOUNT)
        }
    }

    private fun switchToTab(fragment: Fragment, tab: SupplierNavHelper.Tab) {
        val current = supportFragmentManager.findFragmentById(R.id.supplierFragmentContainer)
        if (current != null && current::class == fragment::class) {
            return
        }
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.supplierFragmentContainer, fragment)
            .commit()
        SupplierNavHelper.setActiveTab(this, tab)
    }

    fun openAddProduct() {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(R.id.supplierFragmentContainer, AddProductFragment())
            .addToBackStack("add_product")
            .commit()
        SupplierNavHelper.setActiveTab(this, SupplierNavHelper.Tab.NONE)
    }

    fun openEditProduct(product: ProductDto) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out,
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(R.id.supplierFragmentContainer, EditProductFragment.newInstance(product))
            .addToBackStack("edit_product")
            .commit()
        SupplierNavHelper.setActiveTab(this, SupplierNavHelper.Tab.NONE)
    }

    private fun syncNavbarWithCurrentFragment() {
        val tab = when (supportFragmentManager.findFragmentById(R.id.supplierFragmentContainer)) {
            is SupplierDashboardFragment -> SupplierNavHelper.Tab.HOME
            is SupplierProfileFragment -> SupplierNavHelper.Tab.ACCOUNT
            else -> SupplierNavHelper.Tab.NONE
        }
        SupplierNavHelper.setActiveTab(this, tab)
    }
}
