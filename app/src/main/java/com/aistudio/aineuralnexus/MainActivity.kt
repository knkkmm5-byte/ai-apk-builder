package com.aistudio.aineuralnexus
import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
  private lateinit var webView: WebView
  private var filePathCallback: ValueCallback<Array<Uri>>? = null

  private val fileChooserLauncher = registerForActivityResult(
    ActivityResultContracts.StartActivityForResult()
  ) { result ->
    val results = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
    filePathCallback?.onReceiveValue(results)
    filePathCallback = null
  }

  @SuppressLint("SetJavaScriptEnabled")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    webView = WebView(this).apply {
      setLayerType(View.LAYER_TYPE_HARDWARE, null)
      settings.javaScriptEnabled = true
      settings.domStorageEnabled = true
      settings.allowFileAccess = true
      settings.allowContentAccess = true
      settings.mediaPlaybackRequiresUserGesture = false
      settings.useWideViewPort = true
      settings.loadWithOverviewMode = true
      webViewClient = WebViewClient()
      webChromeClient = object : WebChromeClient() {
        override fun onShowFileChooser(
          view: WebView?,
          callback: ValueCallback<Array<Uri>>?,
          params: FileChooserParams?
        ): Boolean {
          filePathCallback?.onReceiveValue(null)
          filePathCallback = callback
          return try {
            val intent = params?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
              addCategory(Intent.CATEGORY_OPENABLE)
              type = "*/*"
            }
            fileChooserLauncher.launch(intent)
            true
          } catch (e: Exception) {
            filePathCallback = null
            false
          }
        }
      }
    }
    setContentView(webView)
    webView.loadUrl("file:///android_asset/www/index.html")
    onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
      override fun handleOnBackPressed() {
        if (webView.canGoBack()) webView.goBack() else finish()
      }
    })
  }
}
