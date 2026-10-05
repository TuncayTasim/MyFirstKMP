package com.example.myfirstkmp.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.myfirstkmp.R
import com.example.myfirstkmp.viewModels.AuthAction
import com.example.myfirstkmp.viewModels.AuthViewModel
import com.example.myfirstkmp.viewModels.RemindersAction
import com.example.myfirstkmp.viewModels.RemindersViewModel
import com.example.myfirstkmp.views.theme.LocalAppDimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: RemindersViewModel,
    authViewModel: AuthViewModel? = null,
    navController: NavController,
) {
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val appDimensions = LocalAppDimensions.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.settings)) },
                navigationIcon = {
                    IconButton(onClick = navController::popBackStack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(horizontal = appDimensions.paddingMedium)
        ) {
            Spacer(modifier = Modifier.height(appDimensions.spacerHeight))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = appDimensions.paddingSmall),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(appDimensions.paddingSmall)
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                        contentDescription = stringResource(R.string.dark_mode_icon_cd),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.dark_mode),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { viewModel.onAction(RemindersAction.ToggleDarkMode) }
                )
            }

            HorizontalDivider(
                thickness = appDimensions.borderThin,
                modifier = Modifier.padding(vertical = appDimensions.paddingSmall)
            )

            Button(
                onClick = { authViewModel?.onAction(AuthAction.SignOut) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = appDimensions.paddingSmall),
                content = { Text(stringResource(R.string.sign_out)) }
            )
        }
    }
}
