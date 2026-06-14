package com.danishmaulamirza0026.daftarbelanja.screen

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.*
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.danishmaulamirza0026.daftarbelanja.R
import com.danishmaulamirza0026.daftarbelanja.model.ItemBelanja
import com.danishmaulamirza0026.daftarbelanja.model.User
import com.danishmaulamirza0026.daftarbelanja.network.ApiStatus
import com.danishmaulamirza0026.daftarbelanja.network.UserDataStore
import com.danishmaulamirza0026.daftarbelanja.navigation.Screen
import com.danishmaulamirza0026.daftarbelanja.util.SettingsDataStore
import com.danishmaulamirza0026.daftarbelanja.BuildConfig
import com.danishmaulamirza0026.daftarbelanja.util.ViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(navController: NavHostController) {
    val context = LocalContext.current
    val factory = ViewModelFactory(context)
    val viewModel: MainViewModel = viewModel(factory = factory)
    val data by viewModel.data.collectAsState()
    val dataStore = SettingsDataStore(context)
    val showList by dataStore.layoutFlow.collectAsState(true)

    val userDataStore = UserDataStore(context)
    val user by userDataStore.userFlow.collectAsState(User())
    var showProfilDialog by remember { mutableStateOf(false) }

    LaunchedEffect(user.email) {
        if (user.email.isNotEmpty()) {
            viewModel.retrieveData(user.email)
        } else {
            viewModel.hapusSemua()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(onClick = {
                        if (user.email.isEmpty()) {
                            CoroutineScope(Dispatchers.IO).launch { signIn(context, userDataStore) }
                        } else {
                            showProfilDialog = true
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = stringResource(R.string.profil),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = {
                        CoroutineScope(Dispatchers.IO).launch {
                            dataStore.saveLayout(!showList)
                        }
                    }) {
                        Icon(
                            imageVector = if (showList) Icons.Filled.GridView else Icons.Filled.ViewList,
                            contentDescription = stringResource(
                                if (showList) R.string.grid else R.string.list
                            ),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.navigate(Screen.FormBaru.route)
            }) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.tambah_item),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    ) { innerPadding ->
        val status by viewModel.status.collectAsState()
        val errorMessage by viewModel.errorMessage.collectAsState()

        if (errorMessage != null) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            viewModel.clearMessage()
        }

        if (status == ApiStatus.LOADING) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (status == ApiStatus.FAILED && data.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.gagal_memuat))
                Button(onClick = { viewModel.retrieveData(user.email) }, modifier = Modifier.padding(top = 16.dp)) {
                    Text(stringResource(R.string.try_again))
                }
            }
        } else {
            ScreenContent(showList, Modifier.padding(innerPadding), navController, viewModel, data)
        }

        if (showProfilDialog) {
            ProfilDialog(
                user = user,
                onDismissRequest = { showProfilDialog = false },
                onConfirmation = {
                    CoroutineScope(Dispatchers.IO).launch { signOut(context, userDataStore) }
                    showProfilDialog = false
                }
            )
        }
    }
}

private suspend fun signIn(context: android.content.Context, dataStore: UserDataStore) {
    val googleIdOption: GetGoogleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(BuildConfig.API_KEY)
        .build()

    val request: GetCredentialRequest = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    try {
        val credentialManager = CredentialManager.create(context)
        val result = credentialManager.getCredential(context, request)
        handleSignIn(result.credential, dataStore)
    } catch (e: GetCredentialException) {
        Log.e("SIGN-IN", "Error: ${e.errorMessage}")
    }
}

private suspend fun handleSignIn(credential: androidx.credentials.Credential, dataStore: UserDataStore) {
    if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        try {
            val googleId = GoogleIdTokenCredential.createFrom(credential.data)
            val nama = googleId.displayName ?: ""
            val email = googleId.id
            val photoUrl = googleId.profilePictureUri.toString()
            dataStore.saveData(User(nama, email, photoUrl))
        } catch (e: GoogleIdTokenParsingException) {
            Log.e("SIGN-IN", "Error: ${e.message}")
        }
    } else {
        Log.e("SIGN-IN", "Error: unrecognized custom credential type.")
    }
}

private suspend fun signOut(context: android.content.Context, dataStore: UserDataStore) {
    try {
        val credentialManager = CredentialManager.create(context)
        credentialManager.clearCredentialState(androidx.credentials.ClearCredentialStateRequest())
        dataStore.saveData(User())
    } catch (e: Exception) {
        Log.e("SIGN-IN", "Error: ${e.message}")
    }
}

@Composable
fun ScreenContent(
    showList: Boolean,
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: MainViewModel,
    data: List<ItemBelanja>
) {
    if (data.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = stringResource(R.string.list_kosong))
        }
    } else {
        if (showList) {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 84.dp)
            ) {
                items(data) { item ->
                    ListItem(
                        item = item,
                        onClick = { navController.navigate(Screen.FormUbah.withId(item.id)) },
                        onToggleBeli = { viewModel.toggleBeli(item) }
                    )
                    HorizontalDivider()
                }
            }
        } else {
            LazyVerticalStaggeredGrid(
                modifier = modifier.fillMaxSize(),
                columns = StaggeredGridCells.Fixed(2),
                verticalItemSpacing = 8.dp,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(8.dp, 8.dp, 8.dp, 84.dp)
            ) {
                items(data.size) { i ->
                    val item = data[i]
                    GridItem(
                        item = item,
                        onClick = { navController.navigate(Screen.FormUbah.withId(item.id)) },
                        onToggleBeli = { viewModel.toggleBeli(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun ListItem(item: ItemBelanja, onClick: () -> Unit, onToggleBeli: () -> Unit) {
    val textDecoration = if (item.sudahDibeli) TextDecoration.LineThrough else null
    val textColor = if (item.sudahDibeli) Color.Gray else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = item.sudahDibeli, onCheckedChange = { onToggleBeli() })
        Spacer(Modifier.width(8.dp))
        if (item.gambarUrl != null) {
            AsyncImage(
                model = item.gambarUrl,
                contentDescription = item.nama,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(64.dp).padding(end = 8.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.nama, fontWeight = FontWeight.Bold, maxLines = 1,
                overflow = TextOverflow.Ellipsis, textDecoration = textDecoration, color = textColor)
            Text("Jumlah: ${item.harga}", maxLines = 1,
                overflow = TextOverflow.Ellipsis, color = textColor, style = MaterialTheme.typography.bodySmall)
            Text("Berat: ${item.deskripsi}", maxLines = 1,
                overflow = TextOverflow.Ellipsis, color = textColor, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun GridItem(item: ItemBelanja, onClick: () -> Unit, onToggleBeli: () -> Unit) {
    val textDecoration = if (item.sudahDibeli) TextDecoration.LineThrough else null
    val textColor = if (item.sudahDibeli) Color.Gray else MaterialTheme.colorScheme.onSurface
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, DividerDefaults.color)
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (item.gambarUrl != null) {
                AsyncImage(
                    model = item.gambarUrl,
                    contentDescription = item.nama,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(120.dp).padding(bottom = 8.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = item.sudahDibeli, onCheckedChange = { onToggleBeli() })
                Text(item.nama, fontWeight = FontWeight.Bold, maxLines = 2,
                    overflow = TextOverflow.Ellipsis, textDecoration = textDecoration, color = textColor)
            }
            Text("Jumlah: ${item.harga}", color = textColor, style = MaterialTheme.typography.bodySmall)
            Text("Berat: ${item.deskripsi}", color = textColor, style = MaterialTheme.typography.bodySmall)
        }
    }
}
