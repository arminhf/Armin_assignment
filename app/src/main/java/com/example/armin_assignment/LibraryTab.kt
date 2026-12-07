package com.example.armin_assignment

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryTab(viewModel: LibraryViewModel) {
    val books by viewModel.books.collectAsState()
    var selectedTab by remember { mutableStateOf("ALL") }
    var searchQuery by remember { mutableStateOf("") }
    var editingBook by remember { mutableStateOf<Book?>(null) }

    val filteredBooks = books.filter { book ->
        val matchesTab = when (selectedTab) {
            "WANT" -> book.shelf == "WANT_TO_READ"
            "READING" -> book.shelf == "READING"
            "FINISHED" -> book.shelf == "FINISHED"
            else -> true
        }
        val matchesQuery = book.title.contains(searchQuery, ignoreCase = true) ||
                book.author.contains(searchQuery, ignoreCase = true)
        matchesTab && matchesQuery
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Armin's Library",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search your library...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.medium
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedTab == "ALL",
                onClick = { selectedTab = "ALL" },
                label = { Text("All (${books.size})") }
            )
            FilterChip(
                selected = selectedTab == "READING",
                onClick = { selectedTab = "READING" },
                label = { Text("Reading") }
            )
            FilterChip(
                selected = selectedTab == "WANT",
                onClick = { selectedTab = "WANT" },
                label = { Text("Want") }
            )
            FilterChip(
                selected = selectedTab == "FINISHED",
                onClick = { selectedTab = "FINISHED" },
                label = { Text("Finished") }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (filteredBooks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No books found in this shelf.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredBooks, key = { it.id }) { book ->
                    BookCard(
                        book = book,
                        onShelfChange = { newShelf -> viewModel.updateShelf(book, newShelf) },
                        onProgressChange = { prog -> viewModel.updateProgress(book, prog) },
                        onEdit = { editingBook = book },
                        onDelete = { viewModel.deleteBook(book.id) }
                    )
                }
            }
        }
    }

    editingBook?.let { book ->
        EditBookDialog(
            book = book,
            onDismiss = { editingBook = null },
            onSave = { totalPages, rating, notes ->
                viewModel.updateBookDetails(book, totalPages, rating, notes)
                editingBook = null
            }
        )
    }
}

@Composable
fun BookCard(
    book: Book,
    onShelfChange: (String) -> Unit,
    onProgressChange: (Int) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = book.coverUrl ?: "https://covers.openlibrary.org/b/id/8231856-M.jpg",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(70.dp)
                    .height(100.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    if (book.rating > 0f) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "★ ${book.rating.toInt()} / 5",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFC107),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (book.shelf == "READING") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Progress", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "${book.progressPages} / ${book.totalPages} p.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Slider(
                            value = book.progressPages.toFloat(),
                            onValueChange = { onProgressChange(it.toInt()) },
                            valueRange = 0f..(book.totalPages.coerceAtLeast(1)).toFloat()
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { expanded = true }) {
                            Text(
                                text = when (book.shelf) {
                                    "WANT_TO_READ" -> "Want to Read"
                                    "READING" -> "Reading"
                                    else -> "Finished"
                                },
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Want to Read") },
                                onClick = { onShelfChange("WANT_TO_READ"); expanded = false })
                            DropdownMenuItem(
                                text = { Text("Reading") },
                                onClick = { onShelfChange("READING"); expanded = false })
                            DropdownMenuItem(
                                text = { Text("Finished") },
                                onClick = { onShelfChange("FINISHED"); expanded = false })
                        }
                    }

                    Row {
                        IconButton(onClick = onEdit) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = onDelete) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditBookDialog(
    book: Book,
    onDismiss: () -> Unit,
    onSave: (Int, Float, String) -> Unit
) {
    var totalPagesStr by remember { mutableStateOf(book.totalPages.toString()) }
    var rating by remember { mutableStateOf(book.rating) }
    var notes by remember { mutableStateOf(book.notes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Book Details") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = totalPagesStr,
                    onValueChange = { totalPagesStr = it },
                    label = { Text("Total Pages") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text(
                    text = "Rating: ${rating.toInt()} / 5 Stars",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..5) {
                        val isSelected = i <= rating
                        IconButton(
                            onClick = { rating = i.toFloat() },
                            modifier = Modifier
                                .weight(1f)
                                .size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "$i stars",
                                tint = if (isSelected) Color(0xFFFFC107) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Personal Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val newTotal = totalPagesStr.toIntOrNull() ?: book.totalPages
                onSave(newTotal, rating, notes)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
