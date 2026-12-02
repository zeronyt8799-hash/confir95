package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.signOut
import com.example.data.AppLanguage
import com.example.data.StudentProfile
import com.example.ui.UiState
import com.example.ui.components.LanguagePillSelector
import com.example.ui.components.MonochromeCard
import com.example.ui.components.MonochromeTopBar

@Composable
fun ProfileScreen(
    language: AppLanguage,
    profileState: UiState<StudentProfile?>,
    onSaveProfile: (
        displayName: String,
        mobileNumber: String,
        schoolName: String,
        preferredLanguage: AppLanguage,
        targetPercentage: Int,
        boardMedium: String,
        onComplete: (Boolean) -> Unit
    ) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profile = (profileState as? UiState.Success)?.data
    var displayName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var schoolName by remember { mutableStateOf("") }
    var boardMedium by remember { mutableStateOf("English") }
    var targetPct by remember { mutableFloatStateOf(95f) }
    var selectedLang by remember { mutableStateOf(language) }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(profile) {
        if (profile != null) {
            displayName = profile.displayName
            mobileNumber = profile.mobileNumber
            schoolName = profile.schoolName
            boardMedium = profile.boardMedium.ifBlank { "English" }
            targetPct = profile.targetPercentage.toFloat().coerceIn(50f, 100f)
            selectedLang = AppLanguage.fromRaw(profile.preferredLanguage)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        MonochromeTopBar(
            title = "Student Profile",
            subtitle = profile?.email.orEmpty().ifBlank { "Maharashtra SSC Class 10" },
            onBack = onBack
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    MonochromeCard {
                        Text("Academic Details", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Student Full Name") },
                            modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { mobileNumber = it },
                            label = { Text("Mobile Number (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = schoolName,
                            onValueChange = { schoolName = it },
                            label = { Text("School Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = boardMedium,
                            onValueChange = { boardMedium = it },
                            label = { Text("Board Medium (English / Semi-English / Marathi / Hindi)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }

                item {
                    MonochromeCard {
                        Text("Target SSC Percentage: ${targetPct.toInt()}%", style = MaterialTheme.typography.titleMedium)
                        Slider(
                            value = targetPct,
                            onValueChange = { targetPct = it },
                            valueRange = 50f..100f
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("App & AI Language", style = MaterialTheme.typography.titleSmall)
                            LanguagePillSelector(selected = selectedLang, onSelect = { selectedLang = it })
                        }
                    }
                }

                item {
                    Button(
                        onClick = {
                            isSaving = true
                            onSaveProfile(
                                displayName,
                                mobileNumber,
                                schoolName,
                                selectedLang,
                                targetPct.toInt(),
                                boardMedium
                            ) { ok ->
                                isSaving = false
                                Toast.makeText(
                                    context,
                                    if (ok) "Profile saved to cloud" else "Could not save profile",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_profile_button")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isSaving) "Saving..." else "Save Profile")
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            signOut(credentialManager, scope)
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                }
            }
        }
    }
}
