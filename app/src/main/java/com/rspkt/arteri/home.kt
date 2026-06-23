package com.rspkt.arteri

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.unit.dp
import com.rspkt.arteri.data.DatabaseHelper
import com.rspkt.arteri.data.model.Barang
import com.rspkt.arteri.ui.theme.ArteriTheme
import com.rspkt.arteri.ui.login.LoginActivity

class home : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArteriTheme {
                ArteriApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@PreviewScreenSizes
@Composable
fun ArteriApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }
    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }
    var barangList by remember { mutableStateOf(listOf<Barang>()) }

    fun refreshData() {
        barangList = dbHelper.getAllBarang()
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            refreshData()
        }
    }

    // Initial fetch
    LaunchedEffect(Unit) {
        refreshData()
    }

    // Refresh when HOME is clicked in navigation
    LaunchedEffect(currentDestination) {
        if (currentDestination == AppDestinations.HOME) {
            refreshData()
        }
    }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            painterResource(it.icon),
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = {
                        if (it == AppDestinations.PROFILE) {
                            context.startActivity(Intent(context, LoginActivity::class.java))
                        } else if (it == AppDestinations.ABOUT) {
                            context.startActivity(Intent(context, AboutActivity::class.java))
                        } else if (it == AppDestinations.ENTRY) {
                            val intent = Intent(context, EntryDataActivity::class.java)
                            launcher.launch(intent)
                        } else {
                            currentDestination = it
                            if (it == AppDestinations.HOME) refreshData()
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("arteri", fontWeight = FontWeight.Bold); Text("0.1", fontWeight = FontWeight.Thin) },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentDestination) {
                    AppDestinations.HOME -> BarangList(barangList) { id ->
                        val intent = Intent(context, EntryDataActivity::class.java)
                        intent.putExtra("EDIT_ID", id)
                        launcher.launch(intent)
                    }
                    AppDestinations.ENTRY -> Text("Opening Entry Form...", modifier = Modifier.padding(16.dp))
                    AppDestinations.PROFILE -> Text("Opening Login...", modifier = Modifier.padding(16.dp))
                    AppDestinations.ABOUT -> Text("Opening About...", modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Composable
fun BarangList(barangList: List<Barang>, onEditClick: (Int) -> Unit) {
    if (barangList.isEmpty()) {
        Text(
            "Belum ada data barang.",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyLarge
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(8.dp)
        ) {
            items(barangList) { barang ->
                BarangItem(barang, onEditClick)
            }
        }
    }
}

@Composable
fun BarangItem(barang: Barang, onEditClick: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = barang.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row {
                    Text(text = "Qty: ${barang.quantity}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "Nilai: ${barang.nilai}", style = MaterialTheme.typography.bodyMedium)
                }
                Text(text = "Kondisi: ${barang.kondisi} | Lokasi: ${barang.lokasi}", style = MaterialTheme.typography.bodySmall)
                if (barang.merek.isNotEmpty()) {
                    Text(text = "Merek: ${barang.merek}", style = MaterialTheme.typography.bodySmall)
                }
            }
            IconButton(onClick = { onEditClick(barang.id) }) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Barang")
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    HOME("Home", R.drawable.ic_home),
    ENTRY("Entry", R.drawable.ic_favorite),
    PROFILE("Profile", R.drawable.ic_account_box),
    ABOUT("About", R.drawable.ic_about),
}

@Preview(showBackground = true)
@Composable
fun BarangItemPreview() {
    ArteriTheme {
        BarangItem(Barang(1, "Meja", 2, 50000.0, "Baik", "Ikea", "Ruang Tamu")) {}
    }
}
