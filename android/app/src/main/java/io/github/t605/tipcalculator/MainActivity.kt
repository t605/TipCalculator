package io.github.t605.tipcalculator

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: TipViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TipViewModel(HttpFetcher, preferencesStore(applicationContext), ::today) as T
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Light status-bar icons: the app is always dark.
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            TipTheme { TipScreen(viewModel, BuildConfig.VERSION_NAME, onShare = ::share) }
        }
    }

    private fun share() {
        val text = viewModel.shareText() ?: return viewModel.flashNote("Fix the highlighted field first")
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_SUBJECT, "Tip calculator")
            .putExtra(Intent.EXTRA_TEXT, text)
        try {
            startActivity(Intent.createChooser(send, "Tip calculator"))
        } catch (_: ActivityNotFoundException) {
            viewModel.flashNote("Could not share")
        }
    }
}

private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

private fun preferencesStore(context: Context) = object : RatesStore {
    private val preferences = context.getSharedPreferences("tip-calculator", Context.MODE_PRIVATE)
    override fun read(): String? = preferences.getString("rates", null)
    override fun write(text: String) {
        preferences.edit().putString("rates", text).apply()
    }
}
