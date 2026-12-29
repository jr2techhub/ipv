package com.ipv.pos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ipv.pos.R

/**
 * Login (Sprint 0): lista de usuarios activos + teclado PIN numérico.
 * Onboarding primer arranque: si no hay usuarios → alta del ADMIN inicial.
 */
@Composable
fun LoginScreen(
    vm: AuthViewModel = viewModel(factory = IpvVmFactory.factory),
) {
    LaunchedEffect(Unit) { vm.refreshUsers() }

    when {
        vm.needsBootstrap -> BootstrapAdminForm(vm)
        else -> LoginForm(vm)
    }
}

@Composable
private fun BootstrapAdminForm(vm: AuthViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.welcome_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.bootstrap_subtitle), style = MaterialTheme.typography.bodyMedium)
        var name by remember { mutableStateOf("") }
        var pin by remember { mutableStateOf("") }
        OutlinedTextField(value = name, onValueChange = { name = it },
            label = { Text(stringResource(R.string.admin_name_label)) },
            modifier = Modifier.padding(top = 16.dp).fillMaxWidth())
        OutlinedTextField(value = pin, onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
            label = { Text(stringResource(R.string.pin_4_6_label)) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.padding(top = 8.dp).fillMaxWidth())
        vm.bootstrapError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(onClick = { vm.bootstrap(name, pin) }, modifier = Modifier.padding(top = 16.dp)) {
            Text(stringResource(R.string.begin))
        }
    }
}

@Composable
private fun LoginForm(vm: AuthViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.ipv_pos_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.select_user), style = MaterialTheme.typography.bodyMedium)
        vm.users.forEach { u ->
            Button(onClick = { vm.selectUser(u.id, u.name) }, modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()) {
                Text(u.name)
            }
        }
        if (vm.selectedUserId != null) {
            var pin by remember { mutableStateOf("") }
            OutlinedTextField(value = pin, onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                label = { Text(stringResource(R.string.pin_label)) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                modifier = Modifier.padding(top = 12.dp).fillMaxWidth())
            vm.loginMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = { vm.login(pin); pin = "" }, modifier = Modifier.padding(top = 12.dp)) {
                Text(stringResource(R.string.enter))
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.under_construction), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
