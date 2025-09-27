package com.example.mobilelibraryapplication.ui.nav

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mobilelibraryapplication.data.book.BookRepository
import com.example.mobilelibraryapplication.data.book.BookViewModel
import com.example.mobilelibraryapplication.data.book.BookViewModelFactory
import com.example.mobilelibraryapplication.data.database.AppDatabase
import com.example.mobilelibraryapplication.data.user.UserRepository
import com.example.mobilelibraryapplication.data.user.UserViewModel
import com.example.mobilelibraryapplication.data.user.UserViewModelFactory
import com.example.mobilelibraryapplication.ui.book.AddBookView
import com.example.mobilelibraryapplication.ui.home.HomeView2
import com.example.mobilelibraryapplication.ui.login.LoginView
import com.example.mobilelibraryapplication.ui.users.UsersView
import com.example.mobilelibraryapplication.viewModel.AuthViewModel

@SuppressLint("ViewModelConstructorInComposable")
@Composable
fun Application() {


    val authViewModel = AuthViewModel()

    val currentUser by authViewModel.currentUser.collectAsState()

    val isLoggedIn = currentUser != null

    val navController: NavHostController = rememberNavController()

    val context = LocalContext.current

    val database = AppDatabase.getDatabase(context)
    val bookRepository = BookRepository(database.BookDao())


    val bookViewModel: BookViewModel = viewModel(
        factory = BookViewModelFactory(bookRepository)
    )

    val books by bookViewModel.books.collectAsState(initial = emptyList())

    val userRepository = UserRepository(database.UserDao())

    val userViewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(userRepository)
    )

    val users by userViewModel.users.collectAsState(initial = emptyList())


    Box(modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
    ) {
        NavHost(
            navController = navController,
            startDestination = "home",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                ) + fadeIn(animationSpec = tween(300))
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(300))
            },
            popEnterTransition = {
                fadeIn()
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(300),
                ) + fadeOut(animationSpec = tween(300))
            }
        ) {
            composable(route = "home") {
                HomeView2(
                    navController = navController,
                    isSignedIn = isLoggedIn,
                    books = books,
                    bookViewModel = bookViewModel,
                    userViewModel = userViewModel,
                    users = users
                )
            }
            composable(route = "addBook") {
                AddBookView(navController, bookViewModel, userViewModel, users)
            }
            composable(route = "login") {
                LoginView(navController, authViewModel)
            }
            composable(route = "users") {
                UsersView(userViewModel, users, bookViewModel, navController)
            }
        }
    }
}