package com.example.samsunghealth20

import androidx.lifecycle.lifecycleScope
import com.example.samsunghealth20.data.database.AppDatabase
import com.example.samsunghealth20.data.entity.SessionEntity
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.samsung.android.sdk.health.data.HealthDataStore

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.samsung.android.sdk.health.data.HealthDataService


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import android.content.Intent
import com.example.samsunghealth20.data.entity.ReportEntity
import androidx.compose.runtime.LaunchedEffect
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.samsunghealth20.data.repository.HealthRepository
import java.util.*


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(this)

        Log.d("SamsungHealth", "MainActivity started")


        setContent {
            PatientSessionScreen(db)
        }
    }




}

@Composable
fun PatientInfoCard(
    patientId: String,
    onPatientChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Patient Information")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = patientId,
                onValueChange = onPatientChange,
                label = { Text("Patient ID") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SessionStatusCard(
    sessionActive: Boolean,
    startTime: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Current Session")

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (sessionActive) "Status: ACTIVE" else "Status: INACTIVE"
            )

            if (sessionActive) {
                Text("Start Time: $startTime")
            }
        }
    }
}

@Composable
fun ReportsCard(
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Medical Reports")
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}


@Composable
fun PatientSessionScreen(db: AppDatabase) {


    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var patientId by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("No active session") }
    var sessionActive by remember { mutableStateOf(false) }
    var startTime by remember { mutableStateOf("") }
    var currentSessionId by remember { mutableStateOf<Long?>(null) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(scrollState)
    ) {

        val context = LocalContext.current

        val pdfPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri != null) {
                if (currentSessionId == null) {
                    status = "No active session"
                    return@rememberLauncherForActivityResult
                }

                val pdfFile = copyPdfToCache(context, uri)

                val timestamp = getCurrentTime()

                scope.launch {
                    db.reportDao().insertReport(
                        ReportEntity(
                            patientId = patientId,
                            sessionId = currentSessionId!!,
                            sessionStartTime = startTime,
                            type = "ECG",
                            filePath = pdfFile.absolutePath,
                            timestamp = timestamp
                        )
                    )
                }

                status = "Report added to current session"
            }
        }

        PatientInfoCard(
            patientId = patientId,
            onPatientChange = { patientId = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        SessionStatusCard(
            sessionActive = sessionActive,
            startTime = startTime
        )

        Spacer(modifier = Modifier.height(12.dp))

        ReportsCard {
            SessionHistoryScreen(
                patientId = patientId,
                db = db,
                onOpenPdf = { openPdf(context, it) },
                sessionActive = sessionActive
            )
        }


        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (patientId.isNotEmpty() && !sessionActive) {
                    startTime = getCurrentTime()
                    sessionActive = true
                    status = """Session started for $patientId
Start: $startTime"""

                    scope.launch {
                        val id = db.sessionDao().insertSession(
                            SessionEntity(
                                patientId = patientId,
                                startTime = startTime,
                                endTime = null
                            )
                        )
                        currentSessionId = id
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start Session")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                if (sessionActive) {
                    val endTime = getCurrentTime()

                    scope.launch {
                        currentSessionId?.let { sessionId ->
                            db.sessionDao().updateSession(
                                SessionEntity(
                                    id = sessionId.toInt(),
                                    patientId = patientId,
                                    startTime = startTime,
                                    endTime = endTime
                                )
                            )

                            // Fetch and save wearable data
                            val repo = HealthRepository(context)
                            val wearableDataList = repo.getHealthData(patientId, sessionId.toInt())
                            wearableDataList.forEach { data ->
                                db.wearableDataDao().insert(data)
                            }
                        }
                    }

                    status =
                        """Session saved for $patientId
Start: $startTime
End: $endTime"""

                    sessionActive = false
                    currentSessionId = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("End Session")
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (!sessionActive) {
                    status = "Start a session before uploading report"
                } else {
                    pdfPickerLauncher.launch(arrayOf("application/pdf"))
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Upload ECG / BP PDF")
        }




        Spacer(modifier = Modifier.height(16.dp))

        Text(text = status)
    }
}

@Composable
fun SessionHistoryScreen(
    patientId: String,
    db: AppDatabase,
    onOpenPdf: (String) -> Unit,
    sessionActive: Boolean
) {
    var sessions by remember { mutableStateOf<List<SessionEntity>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(patientId, sessionActive) {
        if (patientId.isNotEmpty()) {
            scope.launch {
                sessions = db.sessionDao().getSessionsForPatient(patientId)
            }
        }
    }

    Column {
        Text("Session History")

        Spacer(modifier = Modifier.height(8.dp))

        if (sessions.isEmpty()) {
            Text("No sessions found")
        } else {
            sessions.forEach { session ->
                SessionCard(session, db, onOpenPdf)
            }
        }
    }
}

@Composable
fun SessionCard(
    session: SessionEntity,
    db: AppDatabase,
    onOpenPdf: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var reports by remember { mutableStateOf<List<ReportEntity>>(emptyList()) }
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Text("Session")
            Text("Start: ${session.startTime}")
            Text("End: ${session.endTime ?: ""}")

            Spacer(modifier = Modifier.height(8.dp))

            Button(onClick = {
                expanded = !expanded
                if (expanded) {
                    scope.launch {
                        reports = db.reportDao().getReportsForSession(session.id.toLong())
                    }
                }
            }) {
                Text(if (expanded) "Hide Reports" else "View Reports")
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                if (reports.isEmpty()) {
                    Text("No reports in this session")
                } else {
                    reports.forEach { report ->
                        Button(
                            onClick = { onOpenPdf(report.filePath) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        {
                            Text("${report.type} • ${report.timestamp}")
                        }
                    }
                }
            }
        }
    }
}

fun copyPdfToCache(context: android.content.Context, uri: Uri): File {
    val inputStream = context.contentResolver.openInputStream(uri)!!
    val pdfDir = File(context.cacheDir, "pdfs")
    if (!pdfDir.exists()) pdfDir.mkdirs()

    val pdfFile = File(pdfDir, "report_${System.currentTimeMillis()}.pdf")
    val outputStream = FileOutputStream(pdfFile)

    inputStream.copyTo(outputStream)

    inputStream.close()
    outputStream.close()

    return pdfFile
}

/**
 * ✅ THIS is where getCurrentTime() goes
 * OUTSIDE MainActivity
 * OUTSIDE @Composable functions
 */

fun openPdf(context: android.content.Context, filePath: String) {
    val file = File(filePath)

    val uri = androidx.core.content.FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        file
    )

    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/pdf")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(Intent.createChooser(intent, "Open PDF"))
}

fun getCurrentTime(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    return sdf.format(Date())
}
