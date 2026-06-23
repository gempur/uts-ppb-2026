package com.rspkt.arteri

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rspkt.arteri.data.DatabaseHelper
import com.rspkt.arteri.ui.theme.ArteriTheme

class EntryDataActivity : ComponentActivity() {
    private lateinit var dbHelper: DatabaseHelper

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dbHelper = DatabaseHelper(this)
        
        val editId = intent.getIntExtra("EDIT_ID", -1)
        
        enableEdgeToEdge()
        setContent {
            ArteriTheme {
                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text(if (editId != -1) "Edit Barang" else "Form Entry Barang") }
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    EntryBarangForm(Modifier.padding(innerPadding), dbHelper, editId)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryBarangForm(modifier: Modifier = Modifier, dbHelper: DatabaseHelper? = null, editId: Int = -1) {
    var namaBarang by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var nilai by remember { mutableStateOf("") }
    var merek by remember { mutableStateOf("") }

    val kondisiOptions = listOf("Baik", "Rusak", "Gak Tau")
    var expandedKondisi by remember { mutableStateOf(false) }
    var selectedKondisi by remember { mutableStateOf(kondisiOptions[0]) }

    val lokasiOptions = listOf("Teras", "Ruang Tamu", "Dapur", "Kamar mandi", "Kamar Tidur")
    var expandedLokasi by remember { mutableStateOf(false) }
    var selectedLokasi by remember { mutableStateOf(lokasiOptions[0]) }

    val context = LocalContext.current

    // Load data if editing
    LaunchedEffect(editId) {
        if (editId != -1 && dbHelper != null) {
            val barang = dbHelper.getBarangById(editId)
            barang?.let {
                namaBarang = it.nama
                quantity = it.quantity.toString()
                nilai = it.nilai.toString()
                merek = it.merek
                selectedKondisi = it.kondisi
                selectedLokasi = it.lokasi
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = namaBarang,
            onValueChange = { if (it.length <= 255) namaBarang = it },
            label = { Text("Nama Barang") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = quantity,
            onValueChange = { if (it.isEmpty() || it.toIntOrNull() != null) quantity = it },
            label = { Text("Quantity") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        OutlinedTextField(
            value = nilai,
            onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) nilai = it },
            label = { Text("Nilai") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true
        )

        // Dropdown Kondisi
        ExposedDropdownMenuBox(
            expanded = expandedKondisi,
            onExpandedChange = { expandedKondisi = !expandedKondisi },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedKondisi,
                onValueChange = {},
                readOnly = true,
                label = { Text("Kondisi") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedKondisi) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandedKondisi,
                onDismissRequest = { expandedKondisi = false }
            ) {
                kondisiOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selectedKondisi = option
                            expandedKondisi = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = merek,
            onValueChange = { if (it.length <= 255) merek = it },
            label = { Text("Merek") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Dropdown Lokasi
        ExposedDropdownMenuBox(
            expanded = expandedLokasi,
            onExpandedChange = { expandedLokasi = !expandedLokasi },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedLokasi,
                onValueChange = {},
                readOnly = true,
                label = { Text("Lokasi") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLokasi) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expandedLokasi,
                onDismissRequest = { expandedLokasi = false }
            ) {
                lokasiOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selectedLokasi = option
                            expandedLokasi = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    if (namaBarang.isNotEmpty() && quantity.isNotEmpty() && nilai.isNotEmpty()) {
                        val qty = quantity.toIntOrNull() ?: 0
                        val valNilai = nilai.toDoubleOrNull() ?: 0.0
                        
                        val result = if (editId == -1) {
                            dbHelper?.insertBarang(namaBarang, qty, valNilai, selectedKondisi, merek, selectedLokasi)
                        } else {
                            dbHelper?.updateBarang(editId, namaBarang, qty, valNilai, selectedKondisi, merek, selectedLokasi)?.toLong()
                        }
                        
                        if (result != null && result != -1L) {
                            val msg = if (editId == -1) "Data $namaBarang Tersimpan!" else "Data $namaBarang Diupdate!"
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            
                            // Return to Home and Refresh
                            if (context is Activity) {
                                context.setResult(Activity.RESULT_OK)
                                context.finish()
                            }
                        } else {
                            Toast.makeText(context, "Gagal memproses data!", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Mohon lengkapi data!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (editId == -1) "Submit" else "Update")
            }

            OutlinedButton(
                onClick = {
                    if (editId == -1) {
                        namaBarang = ""
                        quantity = ""
                        nilai = ""
                        merek = ""
                        selectedKondisi = kondisiOptions[0]
                        selectedLokasi = lokasiOptions[0]
                    } else {
                        // If editing, "Clear" could mean cancel or reset to original
                        if (context is Activity) context.finish()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (editId == -1) "Clear" else "Cancel")
            }
        }
    }
}
