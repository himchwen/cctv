package com.cctv.player

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.GestureDetector
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.math.abs
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class PlayerActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var channelInfo: TextView
    private lateinit var channelListOverlay: ScrollView
    private lateinit var rootLayout: FrameLayout
    private var channelListVisible = false
    private val channelButtons = mutableListOf<View>()
    private var httpError = false
    private var currentChannel = 4
    private var currentUrlIndex = 0
    private val handler = Handler(Looper.getMainLooper())
    private var channelInputBuffer = ""
    private var channelInputRunnable: Runnable? = null

    private val channels = listOf(
        Channel("CCTV-1 综合", listOf("https://tv.cctv.com/live/cctv1/?spm=C28340.PlzJnpThRAqb.ExidtyEJcS5K.1", "https://tv.cctv.com/live/cctv1/index.shtml")),
        Channel("CCTV-2 财经", listOf("https://tv.cctv.com/live/cctv2/index.shtml")),
        Channel("CCTV-3 综艺", listOf("https://tv.cctv.com/live/cctv3/?spm=C28340.PoakR0uYBKgp.ExidtyEJcS5K.14", "https://tv.cctv.com/live/cctv3/index.shtml")),
        Channel("CCTV-4 中文国际", listOf("https://tv.cctv.com/live/cctv4/index.shtml")),
        Channel("CCTV-5 体育", listOf("https://tv.cctv.com/live/cctv5/index.shtml")),
        Channel("CCTV-5+ 体育赛事", listOf("https://tv.cctv.com/live/cctv5plus/index.shtml")),
        Channel("CCTV-6 电影", listOf("https://tv.cctv.com/live/cctv6/?spm=C28340.PKIUk5AmVMT8.ExidtyEJcS5K.18", "https://tv.cctv.com/live/cctv6/index.shtml")),
        Channel("CCTV-7 国防军事", listOf("https://tv.cctv.com/live/cctv7/index.shtml")),
        Channel("CCTV-8 电视剧", listOf("https://tv.cctv.com/live/cctv8/?spm=C28340.PTEkg7XmjUgN.ExidtyEJcS5K.20", "https://tv.cctv.com/live/cctv8/index.shtml")),
        Channel("CCTV-9 纪录", listOf("https://tv.cctv.com/live/cctvjilu/index.shtml", "https://tv.cctv.com/live/cctv9/index.shtml")),
        Channel("CCTV-10 科教", listOf("https://tv.cctv.com/live/cctv10/index.shtml")),
        Channel("CCTV-11 戏曲", listOf("https://tv.cctv.com/live/cctv11/index.shtml")),
        Channel("CCTV-12 社会与法", listOf("https://tv.cctv.com/live/cctv12/index.shtml")),
        Channel("CCTV-13 新闻", listOf("https://tv.cctv.com/live/cctv13/index.shtml")),
        Channel("CCTV-14 少儿", listOf("https://tv.cctv.com/live/cctvchild/index.shtml", "https://tv.cctv.com/live/cctv14/index.shtml")),
        Channel("CCTV-15 音乐", listOf("https://tv.cctv.com/live/cctv15/index.shtml")),
        Channel("CCTV-16 奥林匹克", listOf("https://tv.cctv.com/live/cctv16/index.shtml")),
        Channel("CCTV-17 农业农村", listOf("https://tv.cctv.com/live/cctv17/index.shtml"))
    )

    data class Channel(val name: String, val urls: List<String>)

    companion object {
        private const val TAG = "CCTVPlayer"
        private const val JS_SPOOF = """
        (function() {
            var origNav = Object.getOwnPropertyDescriptor(window, 'navigator');
            if (origNav && origNav.configurable) {
                Object.defineProperty(window, 'navigator', {
                    value: new Proxy(origNav.value || navigator, {
                        get: function(target, prop) {
                            if (prop === 'userAgent') return 'Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36';
                            if (prop === 'platform') return 'Linux armv81';
                            if (prop === 'vendor') return 'Google Inc.';
                            if (prop === 'webdriver') return false;
                            if (prop === 'maxTouchPoints') return 5;
                            return typeof target[prop] === 'function' ? target[prop].bind(target) : target[prop];
                        }
                    }),
                    configurable: true
                });
            }
            if (window.chrome === undefined) window.chrome = {runtime:{},loadTimes:function(){},csi:function(){},app:{}};
        })();
        """

        // 页面加载完成后：隐藏一切元素，全屏视频
        private const val JS_FULLSCREEN = """
        (function() {
            function go() {
                var v = document.querySelector('video');
                if (!v) return false;
                document.documentElement.style.setProperty('background', 'transparent', 'important');
                document.body.style.setProperty('background', 'transparent', 'important');
                document.body.style.setProperty('margin', '0', 'important');
                document.body.style.setProperty('padding', '0', 'important');
                document.body.style.setProperty('overflow', 'hidden', 'important');
                var all = document.body.querySelectorAll('*');
                for (var i = 0; i < all.length; i++) {
                    all[i].style.setProperty('visibility', 'hidden', 'important');
                }
                v.style.setProperty('position', 'fixed', 'important');
                v.style.setProperty('top', '0', 'important');
                v.style.setProperty('left', '0', 'important');
                v.style.setProperty('width', '100vw', 'important');
                v.style.setProperty('height', '100vh', 'important');
                v.style.setProperty('visibility', 'visible', 'important');
                v.style.setProperty('z-index', '0', 'important');
                if (v.paused) v.play().catch(function(){});
                return true;
            }
            var btns = document.querySelectorAll('.play_btn,.player_play,[class*="play"],[class*="Play"],.vjs-big-play-button,.prism-big-play-btn');
            for (var i = 0; i < btns.length; i++) btns[i].click();
            if (go()) return;
            var t = setInterval(function() { if (go()) clearInterval(t); }, 500);
            setTimeout(function() { clearInterval(t); }, 15000);
        })();
        """

        private val BLOCKED_DOMAINS = listOf(
            "hm.baidu.com", "cpro.baidu.com", "pos.baidu.com",
            "cnzz.com", "google-analytics.com", "doubleclick.net",
            "log.mmstat.com", "beacon.sina.com", "ad.", "analytics."
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )

        rootLayout = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
        }

        progressBar = ProgressBar(this).apply {
            visibility = View.GONE
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }

        channelInfo = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 18f
            setShadowLayer(4f, 0f, 0f, Color.BLACK)
            gravity = Gravity.CENTER
            setPadding(24, 16, 24, 16)
            setBackgroundColor(0x99000000.toInt())
            visibility = View.GONE
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.CENTER_HORIZONTAL
            ).apply { topMargin = 48 }
        }

        buildWebView()
        rootLayout.addView(webView)
        rootLayout.addView(progressBar)
        rootLayout.addView(channelInfo)
        setContentView(rootLayout)

        buildChannelListOverlay()
        setupGestureDetector()
        loadChannel(currentChannel)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun buildWebView() {
        webView = WebView(this).apply wv@{
            setBackgroundColor(Color.TRANSPARENT)
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                mediaPlaybackRequiresUserGesture = false
                loadWithOverviewMode = true
                useWideViewPort = true
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                cacheMode = WebSettings.LOAD_DEFAULT
                // 允许自动播放媒体
                allowContentAccess = true
                userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            }
            CookieManager.getInstance().apply {
                setAcceptCookie(true)
                setAcceptThirdPartyCookies(this@wv, true)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun loadChannel(index: Int, urlIndex: Int = 0) {
        currentChannel = index
        currentUrlIndex = urlIndex
        httpError = false
        progressBar.visibility = View.VISIBLE
        showChannelInfo()

        val channel = channels[index]
        val url = channel.urls.getOrElse(urlIndex) { channel.urls[0] }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                view?.evaluateJavascript(JS_SPOOF, null)
            }

            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                val reqUrl = request?.url?.toString()?.lowercase() ?: ""
                for (domain in BLOCKED_DOMAINS) {
                    if (reqUrl.contains(domain)) return WebResourceResponse("text/plain", "utf-8", null)
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun onReceivedHttpError(view: WebView?, request: WebResourceRequest?, errorResponse: WebResourceResponse?) {
                super.onReceivedHttpError(view, request, errorResponse)
                if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 0) >= 400) {
                    httpError = true
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (httpError) {
                    httpError = false
                    val ch = channels[currentChannel]
                    val next = currentUrlIndex + 1
                    if (next < ch.urls.size) {
                        handler.postDelayed({ loadChannel(currentChannel, next) }, 800)
                    } else {
                        channelInfo.text = "${ch.name}\n暂无法播放"
                        channelInfo.visibility = View.VISIBLE
                        progressBar.visibility = View.GONE
                    }
                } else {
                    // 页面加载完，注入全屏脚本
                    view?.evaluateJavascript(JS_FULLSCREEN, null)
                    handler.postDelayed({ progressBar.visibility = View.GONE }, 3000)
                    // 持续注入，确保video元素出来后能全屏
                    handler.postDelayed({ view?.evaluateJavascript(JS_FULLSCREEN, null) }, 3000)
                    handler.postDelayed({ view?.evaluateJavascript(JS_FULLSCREEN, null) }, 6000)
                    handler.postDelayed({ view?.evaluateJavascript(JS_FULLSCREEN, null) }, 10000)
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (newProgress >= 100) {
                    progressBar.visibility = View.GONE
                }
            }
        }

        webView.loadUrl(url)
    }

    private fun showChannelInfo() {
        channelInfo.text = "${channels[currentChannel].name}\n${currentChannel + 1}/${channels.size}"
        channelInfo.visibility = View.VISIBLE
        handler.postDelayed({ channelInfo.visibility = View.GONE }, 3000)
    }

    private fun switchChannel(offset: Int) {
        currentChannel = (currentChannel + offset + channels.size) % channels.size
        loadChannel(currentChannel)
    }

    private fun showExitDialog() {
        AlertDialog.Builder(this)
            .setTitle("退出")
            .setMessage("确定要退出吗？")
            .setPositiveButton("退出") { _, _ -> finish() }
            .setNegativeButton("返回") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    // --- 遥控器 ---
    override fun dispatchKeyEvent(event: KeyEvent?): Boolean {
        if (event?.action != KeyEvent.ACTION_DOWN) return super.dispatchKeyEvent(event)

        if (channelListVisible) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_BACK -> { hideChannelList(); return true }
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                    return super.dispatchKeyEvent(event)
                }
            }
        }

        when (event.keyCode) {
            KeyEvent.KEYCODE_CHANNEL_UP, KeyEvent.KEYCODE_PAGE_UP -> { switchChannel(1); return true }
            KeyEvent.KEYCODE_CHANNEL_DOWN, KeyEvent.KEYCODE_PAGE_DOWN -> { switchChannel(-1); return true }
            KeyEvent.KEYCODE_DPAD_UP -> { switchChannel(-1); return true }
            KeyEvent.KEYCODE_DPAD_DOWN -> { switchChannel(1); return true }
            KeyEvent.KEYCODE_DPAD_LEFT -> { switchChannel(-1); return true }
            KeyEvent.KEYCODE_DPAD_RIGHT -> { switchChannel(1); return true }
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> { showChannelList(); return true }
            KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_SETTINGS, KeyEvent.KEYCODE_INFO -> { return true }
            KeyEvent.KEYCODE_BACK -> { showExitDialog(); return true }
            else -> {
                val digit = keyCodeToDigit(event.keyCode)
                if (digit >= 0) { handleDigitInput(digit); return true }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun keyCodeToDigit(keyCode: Int): Int {
        return when (keyCode) {
            KeyEvent.KEYCODE_0 -> 0; KeyEvent.KEYCODE_1 -> 1; KeyEvent.KEYCODE_2 -> 2
            KeyEvent.KEYCODE_3 -> 3; KeyEvent.KEYCODE_4 -> 4; KeyEvent.KEYCODE_5 -> 5
            KeyEvent.KEYCODE_6 -> 6; KeyEvent.KEYCODE_7 -> 7; KeyEvent.KEYCODE_8 -> 8
            KeyEvent.KEYCODE_9 -> 9; else -> -1
        }
    }

    private fun handleDigitInput(digit: Int) {
        channelInputRunnable?.let { handler.removeCallbacks(it) }
        channelInputBuffer += digit.toString()
        channelInfo.text = "频道: $channelInputBuffer"
        channelInfo.visibility = View.VISIBLE
        channelInputRunnable = Runnable {
            val channelNum = channelInputBuffer.toIntOrNull()
            channelInputBuffer = ""
            if (channelNum != null && channelNum in 1..channels.size) loadChannel(channelNum - 1)
            else channelInfo.visibility = View.GONE
        }
        handler.postDelayed(channelInputRunnable!!, 1500)
    }

    // --- 手势 ---
    private fun setupGestureDetector() {
        val gestureDetector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean = true
            override fun onFling(e1: MotionEvent?, e2: MotionEvent, velocityX: Float, velocityY: Float): Boolean {
                if (e1 == null) return false
                val dx = e2.x - e1.x
                if (abs(dx) > 100 && abs(velocityX) > 100) {
                    if (dx > 0) switchChannel(-1) else switchChannel(1)
                    return true
                }
                return false
            }
            override fun onDoubleTap(e: MotionEvent): Boolean { showChannelList(); return true }
        })
        webView.setOnTouchListener { _, event ->
            gestureDetector.onTouchEvent(event)
            false
        }
    }

    // --- 频道列表 ---
    private fun buildChannelListOverlay() {
        channelListOverlay = ScrollView(this).apply {
            setBackgroundColor(0xDD000000.toInt())
            visibility = View.GONE
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 48, 32, 48)
        }
        container.addView(TextView(this).apply {
            text = "选择频道"; setTextColor(Color.WHITE); textSize = 24f
            gravity = Gravity.CENTER; setPadding(0, 0, 0, 32)
        })
        var row = createChannelRow()
        for (i in channels.indices) {
            if (i % 3 == 0 && i > 0) { container.addView(row); row = createChannelRow() }
            val btn = TextView(this).apply {
                text = "${i + 1}. ${channels[i].name}"; setTextColor(Color.WHITE); textSize = 16f
                gravity = Gravity.CENTER; setBackgroundColor(0x33FFFFFF); setPadding(24, 20, 24, 20)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { setMargins(6, 6, 6, 6) }
                isClickable = true; isFocusable = true
                setOnFocusChangeListener { v, has -> v.setBackgroundColor(if (has) 0x66FF6600.toInt() else 0x33FFFFFF) }
                setOnClickListener { loadChannel(i); hideChannelList() }
            }
            channelButtons.add(btn); row.addView(btn)
        }
        val rem = channels.size % 3
        if (rem != 0) { for (j in rem until 3) { row.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f).apply { setMargins(6, 6, 6, 6) } }) } }
        container.addView(row)
        container.addView(TextView(this).apply {
            text = "按OK键选择频道 · 按返回键关闭"; setTextColor(0xFF888888.toInt())
            textSize = 14f; gravity = Gravity.CENTER; setPadding(0, 32, 0, 0)
        })
        channelListOverlay.addView(container)
        channelListOverlay.setOnClickListener { hideChannelList() }
        rootLayout.addView(channelListOverlay)
    }

    private fun createChannelRow() = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { setMargins(0, 4, 0, 4) }
    }

    private fun showChannelList() {
        channelListVisible = true; channelListOverlay.visibility = View.VISIBLE
        if (currentChannel < channelButtons.size) channelButtons[currentChannel].requestFocus()
    }

    private fun hideChannelList() { channelListVisible = false; channelListOverlay.visibility = View.GONE }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        webView.destroy()
        super.onDestroy()
    }
}
