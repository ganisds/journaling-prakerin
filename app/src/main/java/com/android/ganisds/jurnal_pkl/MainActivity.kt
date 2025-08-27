package com.android.ganisds.jurnal_pkl

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.android.ganisds.jurnal_pkl.data.database.JurnalDatabase
import com.android.ganisds.jurnal_pkl.feature.journal.JournalScreen
import com.android.ganisds.jurnal_pkl.ui.theme.JurnalPKLTheme

class MainActivity : ComponentActivity() {
    private lateinit var database: JurnalDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        database = JurnalDatabase.getDatabase(this)

        enableEdgeToEdge()

        setContent {
            JurnalPKLTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    JurnalPKLApp(database = database)
                }
            }
        }
    }
}

@Composable
fun JurnalPKLApp(database: JurnalDatabase) {
    JournalScreen(database = database)
}