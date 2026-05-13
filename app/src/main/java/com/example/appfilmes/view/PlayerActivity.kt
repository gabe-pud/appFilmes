package com.example.appfilmes.view

import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.example.appfilmes.R

class PlayerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        val videoId = intent.getStringExtra("VIDEO_ID") ?: return
        val webView = findViewById<WebView>(R.id.webView_player)

        setupWebView(webView, videoId)
    }

    private fun setupWebView(webView: WebView, videoId: String) {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            userAgentString = "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/116.0.0.0 Mobile Safari/537.36"
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                return false
            }
        }
        webView.webChromeClient = WebChromeClient()

        val watchUrl = "https://m.youtube.com/watch?v=$videoId"
        
        val extraHeaders = mapOf(
            "Referer" to "https://m.youtube.com",
            "Origin" to "https://m.youtube.com"
        )

        webView.loadUrl(watchUrl, extraHeaders)
    }

    override fun onDestroy() {
        val webView = findViewById<WebView>(R.id.webView_player)
        webView.destroy()
        super.onDestroy()
    }
}
