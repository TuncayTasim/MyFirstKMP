package com.example.myfirstkmp.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import com.example.myfirstkmp.views.constants.AppDimensions
import com.example.myfirstkmp.views.constants.AppOpacity
import com.example.myfirstkmp.R
import com.example.myfirstkmp.viewModels.AuthAction
import com.example.myfirstkmp.viewModels.AuthEffect
import com.example.myfirstkmp.viewModels.AuthViewModel
import com.example.myfirstkmp.views.constants.NavigationRoutes

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    navController: NavController
) {
    val state by authViewModel.state.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            navController.navigate(NavigationRoutes.HOME) {
                popUpTo(NavigationRoutes.LOGIN) { inclusive = true }
            }
        }
    }

    LaunchedEffect(Unit) {
        authViewModel.effect.collect { effect ->
            when (effect) {
                AuthEffect.NavigateToHome -> {
                    navController.navigate(NavigationRoutes.HOME) {
                        popUpTo(NavigationRoutes.LOGIN) { inclusive = true }
                    }
                }
            }
        }
    }

    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = AppDimensions.dp8, end = AppDimensions.dp8)
                .size(AppDimensions.dp176)
                .alpha(AppOpacity.alpha7Percent)
                .background(colors.secondary, CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = AppDimensions.dp8, bottom = AppDimensions.dp6)
                .size(AppDimensions.dp196)
                .alpha(AppOpacity.alpha5_5Percent)
                .background(colors.primary, CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppDimensions.dp24, vertical = AppDimensions.dp28),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppDimensions.dp18)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppDimensions.dp6)
            ) {
                Box(
                    modifier = Modifier
                        .size(AppDimensions.dp72)
                        .background(colors.secondary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.app_name),
                        tint = colors.onSecondary,
                        modifier = Modifier.size(AppDimensions.dp42)
                    )
                }
                Text(
                    text = stringResource(R.string.app_name).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = MaterialTheme.typography.labelLarge.letterSpacing,
                    color = colors.onBackground
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = AppDimensions.dp430)
                    .border(
                        width = AppDimensions.dp1,
                        color = colors.outlineVariant.copy(alpha = AppOpacity.alpha42Percent),
                        shape = RoundedCornerShape(AppDimensions.dp28)
                    ),
                shape = RoundedCornerShape(AppDimensions.dp28),
                colors = CardDefaults.cardColors(containerColor = colors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = AppDimensions.dp2)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppDimensions.dp24, vertical = AppDimensions.dp26),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(if (state.isSignUp) R.string.create_account else R.string.welcome_back),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = colors.onSurface
                    )
                    Spacer(Modifier.height(AppDimensions.dp6))
                    Text(
                        text = stringResource(if (state.isSignUp) R.string.sign_up_subtitle else R.string.sign_in_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(AppDimensions.dp28))
                    AuthFieldLabel(stringResource(R.string.email_label))
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = { authViewModel.onAction(AuthAction.UpdateEmail(it)) },
                        placeholder = { Text(stringResource(R.string.email_label)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = stringResource(R.string.email_icon_cd)
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isLoading,
                        singleLine = true,
                        shape = RoundedCornerShape(AppDimensions.dp15),
                        colors = authFieldColors(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                    )

                    Spacer(Modifier.height(AppDimensions.dp18))
                    AuthFieldLabel(stringResource(R.string.password_label))
                    OutlinedTextField(
                        value = state.password,
                        onValueChange = { authViewModel.onAction(AuthAction.UpdatePassword(it)) },
                        placeholder = { Text(stringResource(R.string.password_label)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = stringResource(R.string.lock_icon_cd)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = stringResource(if (passwordVisible) R.string.hide_password else R.string.show_password)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isLoading,
                        singleLine = true,
                        shape = RoundedCornerShape(AppDimensions.dp15),
                        colors = authFieldColors(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (state.isSignUp) ImeAction.Next else ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (!state.isSignUp) authViewModel.onAction(AuthAction.Submit)
                            }
                        )
                    )

                    if (state.isSignUp) {
                        Spacer(Modifier.height(AppDimensions.dp18))
                        AuthFieldLabel(stringResource(R.string.confirm_password_label))
                        OutlinedTextField(
                            value = state.confirmPassword,
                            onValueChange = { authViewModel.onAction(AuthAction.UpdateConfirmPassword(it)) },
                            placeholder = { Text(stringResource(R.string.confirm_password_label)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = stringResource(R.string.lock_icon_cd)
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = stringResource(if (confirmPasswordVisible) R.string.hide_password else R.string.show_password)
                                    )
                                }
                            },
                            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isLoading,
                            singleLine = true,
                            shape = RoundedCornerShape(AppDimensions.dp15),
                            colors = authFieldColors(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { authViewModel.onAction(AuthAction.Submit) }
                            )
                        )
                    }

                    state.errorMessage?.let { message ->
                        Spacer(Modifier.height(AppDimensions.dp14))
                        Text(
                            text = message,
                            color = colors.error,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(AppDimensions.dp24))
                    Button(
                        onClick = { authViewModel.onAction(AuthAction.Submit) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(AppDimensions.dp56),
                        enabled = !state.isLoading,
                        shape = RoundedCornerShape(AppDimensions.dp16),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        )
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(AppDimensions.dp22),
                                color = colors.onPrimary,
                                strokeWidth = AppDimensions.dp2
                            )
                        } else {
                            Text(
                                text = stringResource(if (state.isSignUp) R.string.sign_up else R.string.sign_in),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(Modifier.height(AppDimensions.dp24))
                    AuthModeDivider()
                    Spacer(Modifier.height(AppDimensions.dp12))
                    Text(
                        text = stringResource(if (state.isSignUp) R.string.already_have_account_prompt else R.string.dont_have_account_prompt),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    TextButton(
                        onClick = { authViewModel.onAction(AuthAction.ToggleAuthMode) },
                        enabled = !state.isLoading
                    ) {
                        Text(
                            text = stringResource(if (state.isSignUp) R.string.sign_in else R.string.sign_up),
                            color = colors.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = stringResource(if (state.isSignUp) R.string.signup_footer else R.string.signin_footer),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AppDimensions.dp2)
            )
        }
    }
}

@Composable
private fun AuthFieldLabel(label: String) {
    Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        letterSpacing = MaterialTheme.typography.labelSmall.letterSpacing,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = AppDimensions.dp8, bottom = AppDimensions.dp6)
    )
}

@Composable
private fun AuthModeDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppDimensions.dp18)
    ) {
        androidx.compose.material3.HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = AppOpacity.alpha70Percent)
        )
        Box(
            modifier = Modifier
                .size(AppDimensions.dp6)
                .background(MaterialTheme.colorScheme.secondary, CircleShape)
        )
        androidx.compose.material3.HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = AppOpacity.alpha70Percent)
        )
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = AppOpacity.alpha85Percent),
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    cursorColor = MaterialTheme.colorScheme.primary,
    focusedLeadingIconColor = MaterialTheme.colorScheme.secondary,
    unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = AppOpacity.alpha70Percent),
    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = AppOpacity.alpha70Percent)
)
