package com.gtc.swapapp

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.customtabs.CustomTabsIntent

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var mainContentLayout: FrameLayout
    private lateinit var splashLayout: LinearLayout
    private lateinit var whatsappButton: Button

    private val websiteUrl = "https://786swap.onlinewebshop.net/Homepageindex.php"
    private val whatsappUrl = "https://chat.whatsapp.com/J7xKiNbZicPC7pLZ1VI1Wq?s=cl&p=a&iam=2"

    private var hasOpenedNewTab = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.myWebView)
        mainContentLayout = findViewById(R.id.mainContentLayout)
        splashLayout = findViewById(R.id.splashLayout)
        whatsappButton = findViewById(R.id.whatsappButton)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
        }
        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        whatsappButton.setOnClickListener {
            openWhatsAppLink()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        Handler(Looper.getMainLooper()).postDelayed({
            splashLayout.visibility = View.GONE
            mainContentLayout.visibility = View.VISIBLE

            if (!hasOpenedNewTab) {
                hasOpenedNewTab = true
                openWebsiteInNewAppTab(websiteUrl)
            }
        }, 3000)
    }

    private fun openWebsiteInNewAppTab(url: String) {
        val uri = Uri.parse(url)
        val customTabsIntent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()

        try {
            customTabsIntent.launchUrl(this, uri)
        } catch (e: Exception) {
            webView.loadUrl(url)
        }
    }

    private fun openWhatsAppLink() {
        val uri = Uri.parse(whatsappUrl)
        val whatsappIntent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.whatsapp")
        }

        try {
            startActivity(whatsappIntent)
        } catch (e: ActivityNotFoundException) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (ex: Exception) {
                Toast.makeText(this, "WhatsApp یا براؤزر نہیں کھل سکا", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
