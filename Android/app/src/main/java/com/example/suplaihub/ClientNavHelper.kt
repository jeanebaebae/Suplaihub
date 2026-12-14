package com.example.suplaihub

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat

object ClientNavHelper {

    enum class Tab { HOME, SEARCH, ACCOUNT, NONE }

    fun setActiveTab(activity: Activity, activeTab: Tab) {
        val navHomePill = activity.findViewById<View>(R.id.navHomePill) ?: return
        val navSearchPill = activity.findViewById<View>(R.id.navSearchPill) ?: return
        val navAccountPill = activity.findViewById<View>(R.id.navAccountPill) ?: return

        val ivNavHome = activity.findViewById<ImageView>(R.id.ivNavHome) ?: return
        val ivNavSearch = activity.findViewById<ImageView>(R.id.ivNavSearch) ?: return
        val ivNavAccount = activity.findViewById<ImageView>(R.id.ivNavAccount) ?: return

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

        styleTab(navHomePill, ivNavHome, activeTab == Tab.HOME)
        styleTab(navSearchPill, ivNavSearch, activeTab == Tab.SEARCH)
        styleTab(navAccountPill, ivNavAccount, activeTab == Tab.ACCOUNT)
    }
}
