package com.islamlite.browser

import android.app.Activity
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.SafeBrowsingResponse
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private val tabs = mutableListOf<BrowserTab>()
    private var activeTabId = 0L
    private var nextTabId = 1L
    private var showingTabGrid = false

    private lateinit var root: LinearLayout
    private lateinit var address: EditText
    private lateinit var pageTitle: TextView
    private lateinit var browserHost: FrameLayout
    private lateinit var tabGridHost: FrameLayout
    private lateinit var bottomBar: LinearLayout
    private lateinit var tabButton: TextView

    private var palette = Palette(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySystemPalette()
        buildShell()
        createTab("https://www.google.com")
    }

    private fun applySystemPalette() {
        val night = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        palette = Palette(night)
        window.statusBarColor = palette.background
        window.navigationBarColor = palette.background
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            window.decorView.systemUiVisibility = if (night) 0 else
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applySystemPalette()
        buildShell(keepCurrentBrowser = true)
        if (showingTabGrid) showTabGrid() else showActiveTab()
    }

    private fun buildShell(keepCurrentBrowser: Boolean = false) {
        val current = if (keepCurrentBrowser) activeTab()?.webView else null
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(palette.background)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(9), dp(16), dp(8))
            setBackgroundColor(palette.background)
        }
        val brandRow = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }
        val brand = TextView(this).apply {
            text = "Islam Lite"
            textSize = 20f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setTextColor(palette.accent)
        }
        brandRow.addView(brand, LinearLayout.LayoutParams(0, dp(35), 1f))
        val privateHint = TextView(this).apply {
            text = "FAST  •  PRIVATE"
            textSize = 10f
            letterSpacing = 0.08f
            setTextColor(palette.muted)
        }
        brandRow.addView(privateHint)
        header.addView(brandRow)

        address = EditText(this).apply {
            hint = "Search or enter website"
            isSingleLine = true
            textSize = 14f
            setTextColor(palette.text)
            setHintTextColor(palette.muted)
            imeOptions = EditorInfo.IME_ACTION_GO
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                android.text.InputType.TYPE_TEXT_VARIATION_URI
            setPadding(dp(15), 0, dp(12), 0)
            background = rounded(palette.field, dp(15))
            setSelectAllOnFocus(false)
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                    navigate(text.toString()); true
                } else false
            }
        }
        val addressParams = LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(9) }
        header.addView(address, addressParams)
        root.addView(header)

        pageTitle = TextView(this).apply {
            textSize = 11f
            setTextColor(palette.muted)
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(dp(17), dp(2), dp(17), dp(5))
        }
        root.addView(pageTitle, LinearLayout.LayoutParams(-1, dp(22)))

        browserHost = FrameLayout(this)
        root.addView(browserHost, LinearLayout.LayoutParams(-1, 0, 1f))
        tabGridHost = FrameLayout(this).apply { visibility = View.GONE }
        root.addView(tabGridHost, LinearLayout.LayoutParams(-1, 0, 1f))

        bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(5), dp(5), dp(5), dp(5))
            setBackgroundColor(palette.bar)
            elevation = dp(8).toFloat()
        }
        addBottomAction("‹", "Back") { activeTab()?.webView?.let { if (it.canGoBack()) it.goBack() } }
        addBottomAction("›", "Forward") { activeTab()?.webView?.let { if (it.canGoForward()) it.goForward() } }
        addBottomAction("⌂", "Home") { navigate("https://www.google.com") }
        tabButton = addBottomAction("1", "Tabs") { toggleTabGrid() }
        addBottomAction("↻", "Reload") { activeTab()?.webView?.reload() }
        root.addView(bottomBar, LinearLayout.LayoutParams(-1, dp(64)))

        setContentView(root)
        if (current != null) {
            (current.parent as? ViewGroup)?.removeView(current)
            browserHost.addView(current, FrameLayout.LayoutParams(-1, -1))
        }
    }

    private fun addBottomAction(symbol: String, label: String, action: () -> Unit): TextView {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
            setPadding(dp(2), dp(3), dp(2), dp(2))
        }
        val icon = TextView(this).apply {
            text = symbol
            textSize = if (label == "Tabs") 18f else 23f
            gravity = Gravity.CENTER
            setTextColor(palette.accent)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        }
        item.addView(icon, LinearLayout.LayoutParams(-1, dp(30)))
        val caption = TextView(this).apply {
            text = label
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(palette.muted)
        }
        item.addView(caption)
        bottomBar.addView(item, LinearLayout.LayoutParams(0, -1, 1f))
        return icon
    }

    private fun createTab(initialUrl: String = "about:blank") {
        val web = WebView(this)
        configureWebView(web)
        val tab = BrowserTab(nextTabId++, web, "New tab", initialUrl)
        tabs.add(tab)
        activeTabId = tab.id
        showActiveTab()
        if (initialUrl != "about:blank") web.loadUrl(initialUrl)
        updateTabCount()
    }

    private fun configureWebView(web: WebView) {
        with(web.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            javaScriptCanOpenWindowsAutomatically = false
            setSupportMultipleWindows(false)
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            safeBrowsingEnabled = true
            setGeolocationEnabled(false)
            cacheMode = WebSettings.LOAD_DEFAULT
            builtInZoomControls = false
            displayZoomControls = false
            mediaPlaybackRequiresUserGesture = true
        }
        web.setBackgroundColor(palette.background)
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false)

        web.webChromeClient = object : WebChromeClient() {
            override fun onReceivedTitle(view: WebView?, title: String?) {
                val tab = tabs.firstOrNull { it.webView === view } ?: return
                tab.title = title?.takeIf { it.isNotBlank() } ?: hostOf(tab.url)
                if (tab.id == activeTabId) pageTitle.text = tab.title
                if (showingTabGrid) showTabGrid()
            }
        }
        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                return when (uri.scheme?.lowercase(Locale.ROOT)) {
                    "https" -> false
                    "http" -> true // cleartext traffic is intentionally disabled
                    else -> true
                }
            }

            override fun shouldInterceptRequest(
                view: WebView?, request: WebResourceRequest?
            ): WebResourceResponse? {
                val url = request?.url?.toString() ?: return null
                if (RustBridge.shouldBlock(url)) {
                    return WebResourceResponse("text/plain", "UTF-8", 204, "No Content", emptyMap(), null)
                }
                return null
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                val tab = tabs.firstOrNull { it.webView === view } ?: return
                tab.url = url.orEmpty()
                if (tab.id == activeTabId) address.setText(tab.url)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val tab = tabs.firstOrNull { it.webView === view } ?: return
                tab.url = url.orEmpty()
                if (tab.id == activeTabId) {
                    address.setText(tab.url)
                    pageTitle.text = tab.title
                }
            }

            override fun onSafeBrowsingHit(
                view: WebView?, request: WebResourceRequest?, threatType: Int,
                callback: SafeBrowsingResponse
            ) {
                callback.backToSafety(true)
            }
        }
    }

    private fun navigate(raw: String) {
        val input = raw.trim()
        if (input.isEmpty()) return
        val destination = when {
            input.startsWith("https://", true) -> input
            input.startsWith("http://", true) -> "https://" + input.substring(7)
            input.contains(" ") || !input.contains(".") ->
                "https://www.google.com/search?q=" + Uri.encode(input)
            else -> "https://$input"
        }
        showingTabGrid = false
        showActiveTab()
        activeTab()?.webView?.loadUrl(destination)
    }

    private fun showActiveTab() {
        showingTabGrid = false
        tabGridHost.visibility = View.GONE
        browserHost.visibility = View.VISIBLE
        browserHost.removeAllViews()
        val tab = activeTab() ?: return
        (tab.webView.parent as? ViewGroup)?.removeView(tab.webView)
        browserHost.addView(tab.webView, FrameLayout.LayoutParams(-1, -1))
        address.setText(tab.url.takeUnless { it == "about:blank" }.orEmpty())
        pageTitle.text = tab.title
        updateTabCount()
    }

    private fun toggleTabGrid() {
        if (showingTabGrid) showActiveTab() else showTabGrid()
    }

    private fun showTabGrid() {
        showingTabGrid = true
        browserHost.visibility = View.GONE
        tabGridHost.visibility = View.VISIBLE
        tabGridHost.removeAllViews()

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(18))
        }
        val heading = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val headingText = TextView(this).apply {
            text = "Your tabs (${tabs.size})"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(palette.text)
        }
        heading.addView(headingText, LinearLayout.LayoutParams(0, dp(45), 1f))
        val newTab = actionText("+ New tab", palette.accent) { createTab() }
        heading.addView(newTab)
        content.addView(heading)

        val grid = GridLayout(this).apply {
            columnCount = 2
            useDefaultMargins = false
        }
        tabs.toList().forEach { tab ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                background = rounded(if (tab.id == activeTabId) palette.selected else palette.card, dp(16))
                isClickable = true
                isFocusable = true
                setOnClickListener { activeTabId = tab.id; showActiveTab() }
            }
            val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
            val tabTitle = TextView(this).apply {
                text = tab.title.ifBlank { "New tab" }
                textSize = 13f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(palette.text)
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
            top.addView(tabTitle, LinearLayout.LayoutParams(0, dp(38), 1f))
            val close = TextView(this).apply {
                text = "×"
                textSize = 23f
                gravity = Gravity.CENTER
                setTextColor(palette.muted)
                setOnClickListener { closeTab(tab.id) }
            }
            top.addView(close, LinearLayout.LayoutParams(dp(32), dp(38)))
            card.addView(top)
            val host = TextView(this).apply {
                text = hostOf(tab.url)
                textSize = 11f
                setTextColor(palette.muted)
                maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
            }
            card.addView(host)
            if (tab.id == activeTabId) {
                val active = TextView(this).apply {
                    text = "ACTIVE"
                    textSize = 9f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(palette.accent)
                    setPadding(0, dp(8), 0, 0)
                }
                card.addView(active)
            }
            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = dp(112)
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(4), dp(5), dp(4), dp(5))
            }
            grid.addView(card, params)
        }
        content.addView(grid)
        scroll.addView(content)
        tabGridHost.addView(scroll, FrameLayout.LayoutParams(-1, -1))
        updateTabCount()
    }

    private fun closeTab(id: Long) {
        val index = tabs.indexOfFirst { it.id == id }
        if (index < 0) return
        val removed = tabs.removeAt(index)
        removed.webView.stopLoading()
        (removed.webView.parent as? ViewGroup)?.removeView(removed.webView)
        removed.webView.destroy()
        if (tabs.isEmpty()) {
            createTab("https://www.google.com")
            return
        }
        if (activeTabId == id) activeTabId = tabs[(index - 1).coerceAtLeast(0).coerceAtMost(tabs.lastIndex)].id
        if (showingTabGrid) showTabGrid() else showActiveTab()
    }

    private fun activeTab(): BrowserTab? = tabs.firstOrNull { it.id == activeTabId }

    private fun updateTabCount() {
        if (::tabButton.isInitialized) tabButton.text = tabs.size.toString()
    }

    private fun actionText(label: String, color: Int, action: () -> Unit): TextView = TextView(this).apply {
        text = label
        textSize = 13f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(color)
        gravity = Gravity.CENTER
        setPadding(dp(12), dp(8), dp(4), dp(8))
        setOnClickListener { action() }
    }

    private fun hostOf(raw: String): String = try {
        Uri.parse(raw).host ?: "New tab"
    } catch (_: Exception) { "New tab" }

    private fun rounded(color: Int, radius: Int): GradientDrawable = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    override fun onBackPressed() {
        if (showingTabGrid) {
            showActiveTab()
            return
        }
        val web = activeTab()?.webView
        if (web?.canGoBack() == true) web.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        tabs.forEach { tab ->
            tab.webView.stopLoading()
            (tab.webView.parent as? ViewGroup)?.removeView(tab.webView)
            tab.webView.destroy()
        }
        tabs.clear()
        super.onDestroy()
    }

    private data class Palette(val night: Boolean) {
        val background = if (night) Color.rgb(17, 23, 21) else Color.rgb(250, 252, 250)
        val bar = if (night) Color.rgb(25, 33, 30) else Color.rgb(242, 246, 243)
        val field = if (night) Color.rgb(37, 47, 43) else Color.rgb(237, 242, 239)
        val card = if (night) Color.rgb(32, 42, 38) else Color.WHITE
        val selected = if (night) Color.rgb(38, 65, 54) else Color.rgb(226, 240, 231)
        val text = if (night) Color.rgb(235, 242, 237) else Color.rgb(30, 42, 35)
        val muted = if (night) Color.rgb(157, 174, 164) else Color.rgb(105, 121, 111)
        val accent = if (night) Color.rgb(151, 215, 177) else Color.rgb(31, 103, 67)
    }
}
