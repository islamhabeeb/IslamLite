package com.islamlite.browser

import android.webkit.WebView

/** One independently navigable browser tab. */
data class BrowserTab(
    val id: Long,
    val webView: WebView,
    var title: String = "New tab",
    var url: String = "about:blank"
)
