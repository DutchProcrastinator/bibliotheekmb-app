package nl.dutchprocrastinator.bibliotheekmb

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import nl.dutchprocrastinator.bibliotheekmb.api.ApiException
import nl.dutchprocrastinator.bibliotheekmb.api.Hold
import nl.dutchprocrastinator.bibliotheekmb.api.WiseApi
import nl.dutchprocrastinator.bibliotheekmb.auth.CredentialStore
import nl.dutchprocrastinator.bibliotheekmb.auth.Credentials
import nl.dutchprocrastinator.bibliotheekmb.auth.LoginResult
import nl.dutchprocrastinator.bibliotheekmb.auth.LoginWebView
import nl.dutchprocrastinator.bibliotheekmb.auth.WiseSession
import java.time.LocalTime

sealed interface UiState {
    data class LoggedOut(val error: String? = null) : UiState
    data object Working : UiState
    data class Holds(val items: List<Hold>, val updated: LocalTime, val error: String? = null) : UiState
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = CredentialStore(app)
    val login = LoginWebView(app)
    private var session: WiseSession? = null

    var state by mutableStateOf<UiState>(UiState.LoggedOut())
        private set
    var refreshing by mutableStateOf(false)
        private set

    init {
        if (store.load() != null) refresh()
    }

    fun submitLogin(username: String, password: String) {
        val creds = Credentials(username.trim(), password)
        viewModelScope.launch {
            state = UiState.Working
            when (val r = login.login(creds)) {
                is LoginResult.Success -> {
                    store.save(creds) // only keep credentials that actually work
                    session = r.session
                    loadHolds()
                }
                LoginResult.WrongPassword -> state = UiState.LoggedOut("Onjuiste gebruikersnaam of wachtwoord")
                is LoginResult.Failed -> state = UiState.LoggedOut(r.reason)
            }
        }
    }

    /** Re-login silently with stored credentials when the 5-minute token has expired. */
    fun refresh() {
        val creds = store.load() ?: run { state = UiState.LoggedOut(); return }
        viewModelScope.launch {
            refreshing = true
            if (state !is UiState.Holds) state = UiState.Working
            if (session?.isFresh != true) {
                when (val r = login.login(creds)) {
                    is LoginResult.Success -> session = r.session
                    LoginResult.WrongPassword -> {
                        store.clear()
                        state = UiState.LoggedOut("Wachtwoord klopt niet meer, log opnieuw in")
                        refreshing = false
                        return@launch
                    }
                    is LoginResult.Failed -> {
                        showError(r.reason)
                        refreshing = false
                        return@launch
                    }
                }
            }
            loadHolds()
            refreshing = false
        }
    }

    private suspend fun loadHolds() {
        val s = session ?: return
        try {
            state = UiState.Holds(WiseApi.holds(s), LocalTime.now())
        } catch (e: ApiException) {
            if (e.code == 401) session = null
            showError("Ophalen mislukt (HTTP ${e.code})")
        } catch (e: Exception) {
            showError("Geen verbinding met de bibliotheek")
        }
    }

    private fun showError(msg: String) {
        state = (state as? UiState.Holds)?.copy(error = msg) ?: UiState.LoggedOut(msg)
    }

    fun logout() {
        store.clear()
        session = null
        state = UiState.LoggedOut()
    }

    override fun onCleared() = login.destroy()
}
