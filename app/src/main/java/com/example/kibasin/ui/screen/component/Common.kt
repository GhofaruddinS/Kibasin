@file:OptIn(ExperimentalLayoutApi::class)

package com.example.kibasin.ui.screen.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kibasin.domain.SemesterLogic
import com.example.kibasin.ui.theme.kibas

/** Tombol pil dengan gradien kuning-lime seperti di referensi. */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val k = MaterialTheme.kibas
    Box(
        modifier = modifier
            .height(52.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(k.buttonStart, k.buttonEnd)))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (icon != null) Icon(icon, contentDescription = null, tint = k.onButton, modifier = Modifier.size(20.dp))
            Text(text, color = k.onButton, style = MaterialTheme.typography.labelLarge, fontSize = 15.sp)
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, aksi: (@Composable () -> Unit)? = null) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
        aksi?.invoke()
    }
}

/** Kotak statistik kecil: angka besar ungu + label (mirip "12 Chapters / 30 Tests" di referensi). */
@Composable
fun StatBox(
    nilai: String,
    label: String,
    modifier: Modifier = Modifier,
    warnaNilai: Color = MaterialTheme.colorScheme.secondary
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(
            Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(nilai, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = warnaNilai)
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EmptyState(
    judul: String,
    keterangan: String,
    modifier: Modifier = Modifier,
    aksi: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(judul, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            keterangan,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        aksi()
    }
}

@Composable
fun ConfirmDialog(
    judul: String,
    pesan: String,
    teksYa: String,
    onYa: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text(judul) },
        text = { Text(pesan) },
        confirmButton = {
            TextButton(onClick = onYa) { Text(teksYa, color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onBatal) { Text("Batal") } }
    )
}

/** Chip filter. [diHeader] = true untuk chip yang berada di atas latar kuning. */
@Composable
fun KibasChip(
    label: String,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    diHeader: Boolean = false
) {
    val k = MaterialTheme.kibas
    val cs = MaterialTheme.colorScheme
    FilterChip(
        selected = terpilih,
        onClick = onClick,
        modifier = modifier,
        label = { Text(label, fontWeight = FontWeight.SemiBold) },
        shape = RoundedCornerShape(50),
        colors = if (diHeader) FilterChipDefaults.filterChipColors(
            containerColor = Color.Transparent,
            labelColor = k.onHeader,
            selectedContainerColor = cs.surface,
            selectedLabelColor = cs.secondary
        ) else FilterChipDefaults.filterChipColors(
            containerColor = cs.surface,
            labelColor = cs.onSurface,
            selectedContainerColor = cs.primaryContainer,
            selectedLabelColor = cs.onPrimaryContainer
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = terpilih,
            borderColor = if (diHeader) k.onHeader.copy(alpha = 0.35f) else cs.outline,
            selectedBorderColor = if (diHeader) Color.Transparent else cs.primary
        )
    )
}

/** Baris chip semester. [semuaLabel] != null menambah chip "Semua" (nilai null). */
@Composable
fun SemesterChips(
    semester: List<Int>,
    terpilih: Int?,
    onPilih: (Int?) -> Unit,
    modifier: Modifier = Modifier,
    semuaLabel: String? = null,
    diHeader: Boolean = false,
    onTambah: (() -> Unit)? = null
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        if (semuaLabel != null) {
            item {
                KibasChip(semuaLabel, terpilih == null, { onPilih(null) }, diHeader = diHeader)
            }
        }
        items(semester) { s ->
            KibasChip("Smt $s", terpilih == s, { onPilih(s) }, diHeader = diHeader)
        }
        if (onTambah != null) {
            item { KibasChip("+ Semester", false, onTambah, diHeader = diHeader) }
        }
    }
}

/** Kolom pencarian berbentuk pil (seperti "Search..." di referensi). */
@Composable
fun SearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String = "Cari mata kuliah..."
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(hint) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                }
            }
        },
        shape = CircleShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}

/** Pengatur angka sederhana: [-] nilai [+]. */
@Composable
fun StepperField(
    label: String,
    nilai: Int,
    onChange: (Int) -> Unit,
    rentang: IntRange,
    modifier: Modifier = Modifier,
    satuan: String = ""
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { if (nilai > rentang.first) onChange(nilai - 1) },
                enabled = nilai > rentang.first
            ) { Icon(Icons.Default.Remove, contentDescription = "Kurangi") }
            Text(
                "$nilai$satuan",
                modifier = Modifier.width(56.dp),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
            IconButton(
                onClick = { if (nilai < rentang.last) onChange(nilai + 1) },
                enabled = nilai < rentang.last
            ) { Icon(Icons.Default.Add, contentDescription = "Tambah") }
        }
    }
}

/** Dialog memilih nomor semester untuk ditambahkan. Semester yang sudah ada diberi tahu, bukan ditolak diam-diam. */
@Composable
fun DialogTambahSemester(
    sudahAda: List<Int>,
    nomorAwal: Int,
    onSimpan: (Int) -> Unit,
    onBatal: () -> Unit
) {
    var nomor by remember {
        mutableIntStateOf(nomorAwal.coerceIn(1, SemesterLogic.MAKS))
    }
    AlertDialog(
        onDismissRequest = onBatal,
        title = { Text("Tambah semester") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Kamu sekarang semester berapa? Semester juga bisa ditambah untuk riwayat semester sebelumnya.",
                    style = MaterialTheme.typography.bodySmall
                )
                StepperField("Semester", nomor, { nomor = it }, 1..SemesterLogic.MAKS)
                if (nomor in sudahAda) {
                    Text(
                        "Semester $nomor sudah ada. Kamu akan langsung dibawa ke semester itu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSimpan(nomor) }) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onBatal) { Text("Batal") }
        }
    )
}
