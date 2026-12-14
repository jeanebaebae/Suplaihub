package com.example.suplaihub

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat

object SupplierNavHelper {

    enum class Tab { HOME, ACCOUNT, NONE }

    fun setActiveTab(activity: Activity, activeTab: Tab) {
        val homePill = activity.findViewById<View>(R.id.navSupplierHomePill) ?: return
        val accountPill = activity.findViewById<View>(R.id.navSupplierAccountPill) ?: return
        val ivHome = activity.findViewById<ImageView>(R.id.ivSupplierNavHome) ?: return
        val ivAccount = activity.findViewById<ImageView>(R.id.ivSupplierNavAccount) ?: return

        val white = ContextCompat.getColor(activity, R.color.white)
        val muted = ContextCompat.getColor(activity, R.color.client_text_muted)
        val activeElevation = activity.resources.displayMetrics.density * 2f

        fun styleTab(pill: View, icon: ImageView, isActive: Boolean) {
            if (isActive) {
                pill.setBackgroundResource(R.drawable.bg_circle_maroon)
                pill.elevation = activeElevation
                ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(white))
            } else {
                pill.setBackgroundColor(Color.TRANSPARENT)
                pill.elevation = 0f
                ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(muted))
            }
        }

        styleTab(homePill, ivHome, activeTab == Tab.HOME)
        styleTab(accountPill, ivAccount, activeTab == Tab.ACCOUNT)
    }
}
