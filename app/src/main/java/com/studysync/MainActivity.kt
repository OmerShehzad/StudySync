package com.studysync

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
import androidx.room.Room
import com.studysync.data.*
import com.studysync.ui.*
import com.studysync.ui.screens.*
import com.studysync.ui.theme.StudySyncTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val accounts = LocalAccounts(applicationContext)
        val registry = getSharedPreferences("account_registry", 0)
        registry.edit().remove("active").apply()
        setContent {
            var account by remember { mutableStateOf<String?>(null) }
            var splash by remember { mutableStateOf(true) }
            val id = account
            if (id == null) {
                StudySyncTheme(false) {
                    if (splash) {
                        SplashScreen()
                        LaunchedEffect(Unit) { delay(1800); splash = false }
                    } else AccountScreen(accounts) { selected, email ->
                        val scoped = AccountContext(this@MainActivity, selected)
                        scoped.getSharedPreferences("profile", 0).edit().putString("email", email).apply()
                        registry.edit().putString("active", selected).apply()
                        account = selected
                    }
                }
            } else key(id) {
                val scoped = remember { AccountContext(this@MainActivity, id) }
                val database = remember { Room.databaseBuilder(applicationContext, AcademicDatabase::class.java, scoped.databaseName("academic.db")).build() }
                val owner = remember { ViewModelStore() }
                val vm = remember {
                    ViewModelProvider(owner, object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T = AcademicViewModel(AcademicRepository(database.dao())) as T
                    })[AcademicViewModel::class.java]
                }
                DisposableEffect(Unit) { onDispose { owner.clear(); database.close() } }
                CompositionLocalProvider(LocalContext provides scoped) {
                    StudySyncApp(vm) { registry.edit().remove("active").apply(); account = null; splash = true }
                }
            }
        }
    }
}
