package com.example.suplaihub.data.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import android.view.View
import android.widget.ImageView
import androidx.annotation.DrawableRes
import com.example.suplaihub.data.api.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

object ProductImageLoader {

    private val imageCache = LruCache<String, Bitmap>(64)

    fun resolveUrl(rawUrl: String?): String? {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        return if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "${ApiClient.BASE_URL.trimEnd('/')}/${trimmed.trimStart('/')}"
        }
    }

    fun load(
        imageView: ImageView,
        rawUrl: String?,
        @DrawableRes fallbackResId: Int,
        scope: CoroutineScope
    ) {
        val fullUrl = resolveUrl(rawUrl)
        if (fullUrl == null) {
            imageView.tag = null
            imageView.setImageResource(fallbackResId)
            return
        }

        imageView.tag = fullUrl
        imageCache.get(fullUrl)?.let { cached ->
            imageView.setImageBitmap(cached)
            return
        }

        imageView.setImageResource(fallbackResId)
        scope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    URL(fullUrl).openStream().use { input ->
                        BitmapFactory.decodeStream(input)
                    }
                } catch (_: Exception) {
                    null
                }
            }

            if (bitmap != null) {
                imageCache.put(fullUrl, bitmap)
                if (imageView.tag == fullUrl) {
                    imageView.setImageBitmap(bitmap)
                }
            }
        }
    }

    fun loadOptional(
        imageView: ImageView,
        placeholderView: View?,
        rawUrl: String?,
        scope: CoroutineScope
    ) {
        val fullUrl = resolveUrl(rawUrl)
        if (fullUrl == null) {
            imageView.tag = null
            imageView.setImageDrawable(null)
            imageView.visibility = View.GONE
            placeholderView?.visibility = View.VISIBLE
            return
        }

        imageView.tag = fullUrl
        imageCache.get(fullUrl)?.let { cached ->
            imageView.setImageBitmap(cached)
            imageView.visibility = View.VISIBLE
            placeholderView?.visibility = View.GONE
            return
        }

        imageView.setImageDrawable(null)
        imageView.visibility = View.GONE
        placeholderView?.visibility = View.VISIBLE

        scope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                try {
                    URL(fullUrl).openStream().use { input ->
                        BitmapFactory.decodeStream(input)
                    }
                } catch (_: Exception) {
                    null
                }
            }

            if (bitmap != null) {
                imageCache.put(fullUrl, bitmap)
                if (imageView.tag == fullUrl) {
                    imageView.setImageBitmap(bitmap)
                    imageView.visibility = View.VISIBLE
                    placeholderView?.visibility = View.GONE
                }
            }
        }
    }
}
