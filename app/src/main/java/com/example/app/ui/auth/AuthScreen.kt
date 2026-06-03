package com.example.app.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.app.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    authViewModel: AuthViewModel,
    onBackClick: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val authState by authViewModel.authState.collectAsState()

    var isLogin by remember { mutableStateOf(true) }
    var authMethod by remember { mutableStateOf("email") } // "email" или "phone"
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    // Если авторизовался — уходим
    LaunchedEffect(authState.user) {
        if (authState.user != null) onAuthSuccess()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isLogin) "Вход" else "Регистрация") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = if (isLogin) "Добро пожаловать!" else "Создать аккаунт",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // Выбор метода
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = authMethod == "email",
                    onClick = { authMethod = "email" },
                    label = { Text("📧 Email") },
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        Icon(Icons.Filled.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                )
                FilterChip(
                    selected = authMethod == "phone",
                    onClick = { authMethod = "phone" },
                    label = { Text("📱 Телефон") },
                    modifier = Modifier.weight(1f),
                    leadingIcon = {
                        Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                )
            }

            HorizontalDivider()

            // Email форма
            AnimatedVisibility(visible = authMethod == "email") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                        },
                        label = { Text("Email") },
                        isError = emailError != null,
                        supportingText = { emailError?.let { Text(it) } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                        },
                        label = { Text("Пароль") },
                        isError = passwordError != null,
                        supportingText = { passwordError?.let { Text(it) } },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // Телефон форма
            AnimatedVisibility(visible = authMethod == "phone") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Номер телефона (+7...)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Text(
                        text = "⚠️ Для входа через телефон нужен платный план Firebase (Blaze). Рекомендуем использовать Email.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Ошибка от Firebase
            authState.error?.let {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = it,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Кнопка действия
            Button(
                onClick = {
                    if (authMethod == "email") {
                        var valid = true
                        if (email.isBlank() || !email.contains("@")) {
                            emailError = "Введите корректный email"
                            valid = false
                        }
                        if (password.length < 6) {
                            passwordError = "Пароль минимум 6 символов"
                            valid = false
                        }
                        if (valid) {
                            if (isLogin) authViewModel.loginWithEmail(email, password)
                            else authViewModel.registerWithEmail(email, password)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !authState.isLoading
            ) {
                if (authState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (isLogin) "Войти" else "Зарегистрироваться")
                }
            }

            // Переключение логин/регистрация
            TextButton(onClick = { isLogin = !isLogin }) {
                Text(
                    if (isLogin) "Нет аккаунта? Зарегистрироваться"
                    else "Уже есть аккаунт? Войти"
                )
            }
        }
    }
}