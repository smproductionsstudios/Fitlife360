package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.FitLifeRepository
import com.example.data.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.OnboardingScreen
import com.example.ui.components.BrandWordmark
import com.example.ui.navigation.FitLifeAppShell
import com.example.ui.theme.ElectricGreen
import com.example.ui.theme.FitLifeTheme
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.viewmodel.FitLifeViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FitLifeTheme {
                FitLifeRootApp()
            }
        }
    }
}

@Composable
private fun FitLifeRootApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            val viewModel: FitLifeViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        FitLifeViewModel(
                            repository = FitLifeRepository(db),
                            currentUserId = user.uid
                        )
                    }
                }
            )
            AuthenticatedFitLifeContent(
                viewModel = viewModel,
                defaultName = user.displayName.orEmpty(),
                email = user.email.orEmpty()
            )
        }
    }
}

@Composable
private fun AuthenticatedFitLifeContent(
    viewModel: FitLifeViewModel,
    defaultName: String,
    email: String
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    when (val state = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BrandWordmark()
                    Spacer(Modifier.height(20.dp))
                    CircularProgressIndicator(color = ElectricGreen)
                    Spacer(Modifier.height(10.dp))
                    Text("Loading your fitness profile...", style = MaterialTheme.typography.bodySmall, color = MistSecondary)
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BrandWordmark()
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite
                    )
                    Button(
                        onClick = { Firebase.auth.signOut() },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricGreen, contentColor = Color.Black)
                    ) {
                        Text("Return to Sign In")
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = state.data
            if (profile == null || !profile.onboardingComplete) {
                OnboardingScreen(
                    defaultName = defaultName,
                    email = email,
                    isBusy = isBusy,
                    errorBanner = statusBanner,
                    onComplete = { newProfile -> viewModel.completeOnboarding(newProfile) }
                )
            } else {
                FitLifeAppShell(profile = profile, viewModel = viewModel)
            }
        }
    }
}
