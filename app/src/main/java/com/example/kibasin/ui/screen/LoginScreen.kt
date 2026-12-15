package com.example.kibasin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kibasin.KibasinApp
import com.example.kibasin.ui.screen.component.GradientButton
import com.example.kibasin.ui.screen.component.WaveHeader
import com.example.kibasin.ui.theme.kibas
import com.example.kibasin.viewmodel.AuthViewModel
import com.example.kibasin.viewmodel.VmFactory

@Composable
fun LoginScreen() {
    val app = LocalContext.current.applicationContext as KibasinApp
    val vm: AuthViewModel = viewModel(factory = VmFactory.of { AuthViewModel(app.authRepository) })
    val k = MaterialTheme.kibas
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        WaveHeader(bawah = 40.dp) {
            Text(
                if (vm.modeDaftar) "Buat akun" else "Halo lagi!",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = k.onHeader
            )
            Text(
                if (vm.modeDaftar) "Daftar dulu supaya datamu terhubung ke akunmu."
                else "Masuk untuk lanjut mengibas nilaimu.",
                style = MaterialTheme.typography.bodyMedium,
                color = k.onHeader
            )
        }

        Column(
            Modifier.padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (vm.modeDaftar) {
                OutlinedTextField(
                    value = vm.nama,
                    onValueChange = { vm.nama = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nama") },
                    singleLine = true,
                    isError = vm.namaGalat,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    supportingText = if (vm.namaGalat) ({ Text("Nama minimal 2 karakter") }) else null
                )
            }
            OutlinedTextField(
                value = vm.email,
                onValueChange = { vm.email = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
                singleLine = true,
                isError = vm.emailGalat,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                supportingText = if (vm.emailGalat) ({ Text("Format email belum benar") }) else null
            )
            OutlinedTextField(
                value = vm.sandi,
                onValueChange = { vm.sandi = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Kata sandi") },
                singleLine = true,
                isError = vm.sandiGalat,
                visualTransformation = if (vm.lihatSandi) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { vm.lihatSandi = !vm.lihatSandi }) {
                        Icon(
                            if (vm.lihatSandi) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (vm.lihatSandi) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                        )
                    }
                },
                supportingText = if (vm.sandiGalat) ({ Text("Kata sandi minimal 6 karakter") }) else null
            )

            vm.galat?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            vm.info?.let {
                Text(it, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(4.dp))
            GradientButton(
                text = if (vm.memuat) "Memproses..." else if (vm.modeDaftar) "DAFTAR" else "MASUK",
                onClick = vm::kirim,
                enabled = !vm.memuat,
                modifier = Modifier.fillMaxWidth()
            )
            if (vm.memuat) {
                CircularProgressIndicator(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 4.dp)
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(Modifier.weight(1f))
                Text("atau", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider(Modifier.weight(1f))
            }
            OutlinedButton(
                onClick = { vm.masukGoogle(context) },
                enabled = !vm.memuat,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("G", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.secondary)
                Text("   Lanjutkan dengan Google")
            }
            if (!vm.modeDaftar) {
                TextButton(onClick = vm::lupaSandi, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Lupa kata sandi?")
                }
            }
            TextButton(onClick = vm::gantiMode, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(if (vm.modeDaftar) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar")
            }
        }
    }
}
