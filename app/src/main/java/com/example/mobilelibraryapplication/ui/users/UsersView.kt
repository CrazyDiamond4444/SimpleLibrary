package com.example.mobilelibraryapplication.ui.users

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mobilelibraryapplication.data.book.BookViewModel
import com.example.mobilelibraryapplication.data.user.User
import com.example.mobilelibraryapplication.data.user.UserViewModel
import com.example.mobilelibraryapplication.ui.book.UserCard
import com.example.mobilelibraryapplication.ui.home.UserCreationDialog
import com.example.mobilelibraryapplication.ui.home.UserDialog

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersView(
    userViewModel: UserViewModel,
    users: List<User>,
    bookViewModel: BookViewModel,
    navController: NavController
) {

    var showUserDialog by remember { mutableStateOf(false) }

    var showUserModalBottomSheet by remember { mutableStateOf(false) }

    var showUserEditDialog by remember { mutableStateOf(false) }

    var selectedUser by remember { mutableStateOf<User>(User("", 0, "", listOf())) }

    if(showUserDialog){
        UserCreationDialog(onDismiss = { showUserDialog = false }, viewModel = userViewModel)
    }

    if(showUserEditDialog) {
        UserCreationDialog(
            onDismiss = { showUserEditDialog = false },
            viewModel = userViewModel,
            name = selectedUser.name.toString(),
            user = selectedUser
        )
    }


    if (showUserModalBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showUserModalBottomSheet = false },
        ) {
            Row (modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                OutlinedButton(onClick = { showUserEditDialog = true }) {
                    Text("Edit")
                }
                OutlinedButton(onClick = {
                    userViewModel.deleteUser(selectedUser)
                    showUserModalBottomSheet = false
                }) {
                    Text("Delete")
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Users") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Return")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showUserDialog = true }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add User")
            }
        }
    ) { contentPadding ->
        LazyColumn(Modifier.padding(contentPadding)) {
            items(users.size) {
                users[it].name?.let { userName ->
                    UserCard(
                        userName = userName,
                        recentlyIssuedBooks = users[it].issuedBooks ?: emptyList(),
                        onUserClick = {

                            println(users[it].id)
                            selectedUser = users[it]
                            showUserModalBottomSheet = true
                        }
                    )
                }
            }
        }
    }
}