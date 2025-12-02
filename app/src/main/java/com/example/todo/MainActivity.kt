package com.example.todo

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.todo.ui.theme.TodoTheme
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

data class TodoItem(
    val id: String = "",
    val text: String = "",
    val done: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TodoTheme {
                TodoScreen()
            }
        }
    }
}

@Composable
fun TodoScreen() {
    val db = Firebase.firestore.collection("todo")

    val todoList = remember { mutableStateListOf<TodoItem>() }
    var textInput by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        db.orderBy("done").addSnapshotListener { snapshot, _ ->
            todoList.clear()
            if (snapshot != null) {
                for (document in snapshot) {
                    val item = TodoItem(
                        id = document.id,
                        text = document.getString("text") ?: "",
                        done = document.getBoolean("done") ?: false
                    )
                    todoList.add(item)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F4F8))
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = textInput,
                onValueChange = { textInput = it },
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text("Dodaj zadanie...", color = Color(0xFF90A4AE))
                },

                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = Color(0xFF37474F),
                    unfocusedTextColor = Color(0xFF37474F),
                    focusedIndicatorColor = Color(0xFF26A69A),
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color(0xFF26A69A)
                ),
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    if (textInput.isNotBlank()) {
                        val data = hashMapOf(
                            "text" to textInput,
                            "done" to false
                        )
                        db.add(data)
                        textInput = ""
                    }
                },

                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF26A69A),
                    contentColor = Color.White
                )
            ) {
                Text("Dodaj")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(todoList) { todo ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFFFFF)
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = todo.done,
                            onCheckedChange = { isChecked ->
                                db.document(todo.id).update("done", isChecked)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color(0xFF26A69A),
                                uncheckedColor = Color(0xFFCFD8DC),
                                checkmarkColor = Color.White
                            )
                        )

                        Text(
                            text = todo.text,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            textDecoration = if (todo.done) TextDecoration.LineThrough else null,
                            color = if (todo.done) Color(0xFFB0BEC5) else Color(0xFF37474F)
                        )

                        IconButton(onClick = {
                            db.document(todo.id).delete()
                        }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Usuń",
                                tint = Color(0xFFEF5350)
                            )
                        }
                    }
                }
            }
        }
    }
}