package com.example.tugas1_mokom

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class NotepadActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NotepadScreen(
                onBackToHome = {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                },
                context = this
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotepadScreen(onBackToHome: () -> Unit, context: Context) {
    val sharedPref = remember { context.getSharedPreferences("NotepadPrefs", Context.MODE_PRIVATE) }
    var noteText by remember {
        mutableStateOf(TextFieldValue(sharedPref.getString("saved_note", "") ?: ""))
    }
    val clipboardManager = LocalClipboardManager.current

    // State untuk style teks
    var isBold by remember { mutableStateOf(false) }
    var isItalic by remember { mutableStateOf(false) }
    var textSize by remember { mutableStateOf(16.sp) } // Ukuran teks awal

    fun applyNormalStyle() {
        isBold = false
        isItalic = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catatan") },
                navigationIcon = {
                    IconButton(onClick = onBackToHome) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        clipboardManager.setText(AnnotatedString(noteText.text))
                        Toast.makeText(context, "Teks disalin!", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(imageVector = Icons.Filled.ContentCopy, contentDescription = "Salin")
                    }
                    IconButton(onClick = { applyNormalStyle() }) {
                        Icon(imageVector = Icons.Filled.TextFormat, contentDescription = "Normal")
                    }
                    IconButton(onClick = { isItalic = !isItalic }) {
                        Icon(
                            imageVector = Icons.Filled.FormatItalic,
                            contentDescription = "Miring",
                            tint = if (isItalic) MaterialTheme.colorScheme.primary else LocalContentColor.current
                        )
                    }
                    IconButton(onClick = { isBold = !isBold }) {
                        Icon(
                            imageVector = Icons.Filled.FormatBold,
                            contentDescription = "Tebal",
                            tint = if (isBold) MaterialTheme.colorScheme.primary else LocalContentColor.current
                        )
                    }
                }
            )
        },
        content = { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {

                // Pengaturan ukuran teks
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text("Ukuran Teks:")
                    IconButton(onClick = {
                        if (textSize.value > 10) textSize = (textSize.value - 2).sp
                    }) {
                        Icon(imageVector = Icons.Filled.Remove, contentDescription = "Kecilkan teks")
                    }
                    Text(text = "${textSize.value.toInt()}", fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        if (textSize.value < 40) textSize = (textSize.value + 2).sp
                    }) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Perbesar teks")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Area teks catatan
                SelectionContainer {
                    BasicTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        textStyle = TextStyle(
                            fontSize = textSize,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                            fontStyle = if (isItalic) FontStyle.Italic else FontStyle.Normal
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                shape = MaterialTheme.shapes.medium
                            )
                            .padding(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Tombol Simpan
                Button(
                    onClick = {
                        sharedPref.edit().putString("saved_note", noteText.text).apply()
                        Toast.makeText(context, "Catatan disimpan!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(bottom = 16.dp)
                ) {
                    Text("Simpan")
                }
            }
        }
    )
}
