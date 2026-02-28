package com.example.lab7

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab7.ui.theme.Lab7Theme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab7Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MyScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun MyScreen(modifier: Modifier) {
    val studentItemsList = remember { mutableStateListOf<Student>() }
    val contextForToast = LocalContext.current

    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var textFieldID by rememberSaveable { mutableStateOf("") }
    var textFieldName by rememberSaveable { mutableStateOf("") }
    var textFieldAge by rememberSaveable { mutableStateOf("") }

    var hobbyReading by rememberSaveable { mutableStateOf(false) }
    var hobbyPainting by rememberSaveable { mutableStateOf(false) }
    var hobbyCooking by rememberSaveable { mutableStateOf(false) }

    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var studentToDelete by rememberSaveable { mutableStateOf<Student?>(null) }

    Column(modifier = modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Student Lists:",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                textFieldID = ""
                textFieldName = ""
                textFieldAge = ""
                hobbyReading = false
                hobbyPainting = false
                hobbyCooking = false
                showAddDialog = true
            }) {
                Text(text = "Add Student")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(studentItemsList) { _, item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val hobbiesText = item.hobby?.joinToString(", ") ?: "-"
                        Text(
                            text = "ID: ${item.id}\nName: ${item.name}\nAge: ${item.age}\nHobby: $hobbiesText",
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            studentToDelete = item
                            showDeleteDialog = true
                        }) {
                            Text(text = "Delete", color = Color.Red)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(text = "Enter Student Information") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = textFieldID,
                        onValueChange = { textFieldID = it },
                        label = { Text(text = "ID") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = textFieldName,
                        onValueChange = { textFieldName = it },
                        label = { Text(text = "Name") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = textFieldAge,
                        onValueChange = { textFieldAge = it },
                        label = { Text(text = "Age") },
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Select your hobby")

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = hobbyReading,
                            onCheckedChange = { hobbyReading = it }
                        )
                        Text(text = "Reading")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = hobbyPainting,
                            onCheckedChange = { hobbyPainting = it }
                        )
                        Text(text = "Painting")
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = hobbyCooking,
                            onCheckedChange = { hobbyCooking = it }
                        )
                        Text(text = "Cooking")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val ageInt = textFieldAge.toIntOrNull()
                    if (textFieldID.isNotEmpty() && textFieldName.isNotEmpty() && ageInt != null) {
                        val hobbies = mutableListOf<String>()
                        if (hobbyReading) hobbies.add("Reading")
                        if (hobbyPainting) hobbies.add("Painting")
                        if (hobbyCooking) hobbies.add("Cooking")

                        studentItemsList.add(
                            Student(
                                id = textFieldID,
                                name = textFieldName,
                                age = ageInt,
                                hobby = if (hobbies.isEmpty()) null else hobbies
                            )
                        )
                        showAddDialog = false
                    } else {
                        Toast.makeText(
                            contextForToast,
                            "Please fill all fields",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }) {
                    Text(text = "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    if (showDeleteDialog && studentToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(text = "Warning") },
            text = { Text(text = "Are you sure you want to delete ${studentToDelete?.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    studentItemsList.remove(studentToDelete)
                    Toast.makeText(
                        contextForToast,
                        "${studentToDelete?.name} is deleted",
                        Toast.LENGTH_SHORT
                    ).show()
                    showDeleteDialog = false
                    studentToDelete = null
                }) {
                    Text(text = "Yes", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = "No")
                }
            }
        )
    }
}
