package com.example.mobilelibraryapplication.ui.book

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import com.example.mobilelibraryapplication.data.book.Book
import com.example.mobilelibraryapplication.data.book.BookViewModel
import com.example.mobilelibraryapplication.data.scheduleNotification
import com.example.mobilelibraryapplication.data.user.User
import com.example.mobilelibraryapplication.data.user.UserViewModel
import com.example.mobilelibraryapplication.ui.home.DateSelector
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookView(
    navController: NavController,
    bookViewModel: BookViewModel,
    userViewModel: UserViewModel,
    users: List<User>
) {

    val db = Firebase.firestore

    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var searchActive by remember { mutableStateOf(false) }


    // Placeholder for search results - in a real app, this would come from a ViewModel/repository
    val filteredUsers = remember(searchQuery, users) {
        if (searchQuery.isBlank()) {
            users
        } else {
            users.filter { it.name?.contains(searchQuery, ignoreCase = true) == true }
        }
    }

    var rememberShowUserDialog by remember { mutableStateOf(false) }

    var rememberUser: User by remember { mutableStateOf(User("", 0, "", listOf())) }
    var rememberIsIssued: Boolean by remember { mutableStateOf(false) }



    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Book") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Return"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {

                    bookViewModel.insertBook(
                        Book(
                            title = title,
                            author = author,
                            available = rememberIsIssued.not(),
                            bookedUsers = if (rememberIsIssued) listOf(rememberUser) else listOf(),
                            bookedBy = rememberUser
                        ) /*TODO: Add Booked Users Functionality*/
                    )

                    userViewModel.updateIssuedBooks(
                        rememberUser.id,
                        rememberUser.issuedBooks?.plus(Pair(title, rememberIsIssued)) ?: listOf(Pair(title, rememberIsIssued))
                    )

                    navController.navigate("home")
                },
                shape = FloatingActionButtonDefaults.largeShape
            ) {
                Text("Save", color = MaterialTheme.colorScheme.onBackground)
            }
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") }
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = author,
                onValueChange = { author = it },
                label = { Text("Author") }
            )

            val onActiveChange by remember { mutableStateOf({ active: Boolean -> searchActive = active }) }
            val colors1 = SearchBarDefaults.colors()
            SearchBar(
                inputField = {
                    SearchBarDefaults.InputField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        onSearch = {
                            searchActive = false
                        },
                        expanded = searchActive,
                        onExpandedChange = { searchActive = it },
                        placeholder = { Text("Search users...") },
                        leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = "Search Icon")
                            },
                        trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear Search")
                                    }
                                }
                            },
                        colors = colors1.inputFieldColors,
                    )
                },
                expanded = searchActive,
                onExpandedChange = onActiveChange,
                modifier = Modifier.fillMaxWidth(),
                shape = SearchBarDefaults.inputFieldShape,
                colors = colors1,
                tonalElevation = SearchBarDefaults.TonalElevation,
                shadowElevation = SearchBarDefaults.ShadowElevation,
                windowInsets = SearchBarDefaults.windowInsets,
                content = {
                    if (filteredUsers.isNotEmpty()) {
                        LazyColumn(
                            modifier = Modifier.padding(
                                top = 8.dp,
                                bottom = 8.dp
                            ) // Padding for the LazyRow itself
                        ) {
                            items(filteredUsers) { user ->
                                UserCard(
                                    userName = user.name.toString(),
                                    recentlyIssuedBooks = user.issuedBooks ?: emptyList(),
                                    onUserClick = {
                                        rememberShowUserDialog = true
                                        rememberUser = user
                                        rememberIsIssued = true
                                    }
                                )
                            }
                        }
                    } else if (searchQuery.isNotEmpty()) {
                        Text(
                            text = "No users found matching \"${searchQuery}\". Please add new users first.",
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            )
        }
    }

    if (rememberShowUserDialog) {
        UserDialog2(rememberUser, onDismiss = { rememberShowUserDialog = false }, isIssued = { rememberIsIssued = it }, issuedUser = { rememberUser = it })
    }
}


@Composable
fun UserCard(userName: String, recentlyIssuedBooks: List<Pair<String, Boolean>>, onUserClick: () -> Unit) {


    println("${recentlyIssuedBooks}")
    Card(modifier = Modifier
        .fillMaxWidth()
        .wrapContentHeight()
        .padding(16.dp)
        .clickable {
            onUserClick()
        }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(userName)
            Spacer(modifier = Modifier.height(8.dp))
            if (recentlyIssuedBooks.isNotEmpty()) {
                Text("Recently issued books: ", style = MaterialTheme.typography.labelMedium)
                LazyRow {
                    items(recentlyIssuedBooks) { book ->
                        AssistChip(
                            label = { Text(book.first) },
                            onClick = {},
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                labelColor = MaterialTheme.colorScheme.tertiary
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }
            else {
                Text("No recently issued books.", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun UserDialog2(user: User, onDismiss: () -> Unit, isIssued: (Boolean) -> Unit, issuedUser: (User) -> Unit) {
    val context = LocalContext.current


    Dialog(
        onDismissRequest = { onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Issue this book to ${user.name}")

                Spacer(modifier = Modifier.height(32.dp))


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DateSelector(
                        selectedDateCallback = { it ->
                            scheduleNotification(context, it)
                        }
                    )

                    TextButton(
                        onClick = {
                            isIssued(true)
                            issuedUser(user)
                            onDismiss()
                        }
                    ) {
                        Text("Confirm")
                    }
                }
            }
        }
    }
}