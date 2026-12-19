package nl.dutchprocrastinator.bibliotheekmb

import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import nl.dutchprocrastinator.bibliotheekmb.ui.AppTheme
import nl.dutchprocrastinator.bibliotheekmb.ui.HoldsScreen
import nl.dutchprocrastinator.bibliotheekmb.ui.LoginScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
                    App(viewModel(), Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
fun App(vm: AppViewModel, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        // The login WebView must be attached to a window to run reliably, but the user never sees it.
        AndroidView(
            factory = { vm.login.webView.also { (it.parent as? ViewGroup)?.removeView(it) } },
            modifier = Modifier.size(1.dp).alpha(0f),
        )
        when (val s = vm.state) {
            is UiState.LoggedOut -> LoginScreen(s.error, vm::submitLogin)
            UiState.Working -> Column(
                Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CircularProgressIndicator()
                Text("Inloggen bij de bibliotheek…", Modifier.padding(top = 16.dp))
            }
            is UiState.Holds -> HoldsScreen(s.items, s.updated, s.error, vm.refreshing, vm::refresh, vm::logout)
        }
    }
}
