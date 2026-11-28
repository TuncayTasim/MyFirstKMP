package com.example.myfirstkmp.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavController
import com.example.myfirstkmp.views.constants.AppDimensions
import com.example.myfirstkmp.views.constants.AppOpacity
import com.example.myfirstkmp.R
import com.example.myfirstkmp.viewModels.AuthAction
import com.example.myfirstkmp.viewModels.AuthViewModel
import com.example.myfirstkmp.viewModels.RemindersAction
import com.example.myfirstkmp.viewModels.RemindersViewModel

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: RemindersViewModel,
    authViewModel: AuthViewModel? = null,
    navController: NavController,
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = navController::popBackStack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { insets ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(insets)
                .padding(horizontal = AppDimensions.dp20, vertical = AppDimensions.dp18),
            verticalArrangement = Arrangement.spacedBy(AppDimensions.dp24)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.your_preferences),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AppDimensions.dp22),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = AppOpacity.alpha12Percent)
            ) {
                Column(modifier = Modifier.padding(horizontal = AppDimensions.dp20, vertical = AppDimensions.dp22)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(AppDimensions.dp40)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DarkMode,
                                contentDescription = stringResource(R.string.dark_mode_icon_cd),
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f).padding(start = AppDimensions.dp14)) {
                            Text(
                                text = stringResource(R.string.dark_mode),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.switch_darker_palette),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = AppDimensions.dp3)
                            )
                        }
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { viewModel.onAction(RemindersAction.ToggleDarkMode) }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.dp10)) {
                Text(
                    text = stringResource(R.string.account_section),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = { authViewModel?.onAction(AuthAction.SignOut) },
                    modifier = Modifier.fillMaxWidth().height(AppDimensions.dp76),
                    shape = RoundedCornerShape(AppDimensions.dp18),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onSurface,
                        contentColor = MaterialTheme.colorScheme.surface
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = AppDimensions.dp16)
                ) {
                    Box(
                        modifier = Modifier
                            .size(AppDimensions.dp36)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = AppOpacity.alpha12Percent)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    }
                    Column(modifier = Modifier.weight(1f).padding(start = AppDimensions.dp12), horizontalAlignment = Alignment.Start) {
                        Text(stringResource(R.string.sign_out), fontWeight = FontWeight.Bold)
                        Text(
                            text = stringResource(R.string.sign_out_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.surface.copy(alpha = AppOpacity.alpha72Percent),
                            modifier = Modifier.padding(top = AppDimensions.dp2)
                        )
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                }
            }
        }
    }
}
