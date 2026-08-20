package com.ivinnovations.bmitrack

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.ivinnovations.bmitrack.navigation.BmiNavGraph
import com.ivinnovations.bmitrack.presentation.theme.BMITrackTheme

/**
 * Single-activity host for the whole Compose app. Owns the Google Sign-In
 * client because it requires an Activity context / ActivityResult launcher —
 * the resulting ID token is handed off to LoginScreen via [googleIdTokenState].
 */
class MainActivity : ComponentActivity() {

    private lateinit var googleSignInClient: GoogleSignInClient

    /** Observed by LoginScreen; set whenever a Google sign-in result comes back. */
    val googleIdTokenState = mutableStateOf<String?>(null)
    val googleSignInErrorState = mutableStateOf<String?>(null)

    private val googleSignInLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            googleIdTokenState.value = account.idToken
        } catch (e: ApiException) {
            googleSignInErrorState.value = "Google sign-in was cancelled or failed. Please try again."
        }
    }

    fun launchGoogleSignIn() {
        googleSignInErrorState.value = null
        googleSignInLauncher.launch(googleSignInClient.signInIntent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        setContent {
            BMITrackTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BmiNavGraph()
                }
            }
        }
    }
}
