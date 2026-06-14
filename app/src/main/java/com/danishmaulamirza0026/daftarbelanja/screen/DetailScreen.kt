package com.danishmaulamirza0026.daftarbelanja.screen

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.danishmaulamirza0026.daftarbelanja.R
import com.danishmaulamirza0026.daftarbelanja.model.User
import com.danishmaulamirza0026.daftarbelanja.network.UserDataStore
import com.danishmaulamirza0026.daftarbelanja.util.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(navController: NavController, id: String? = null) {
    val context = LocalContext.current
    val factory = ViewModelFactory(context)
    val viewModel: DetailViewModel = viewModel(factory = factory)

    val userDataStore = UserDataStore(context)
    val user by userDataStore.userFlow.collectAsState(User())

    var userId by remember { mutableStateOf("") }
    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var sudahDibeli by remember { mutableStateOf(false) }
    var gambarUrl by remember { mutableStateOf<String?>(null) }
    var createdAt by remember { mutableStateOf<String?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    var bitmap: Bitmap? by remember { mutableStateOf(null) }
    val launcher = rememberLauncherForActivityResult(CropImageContract()) { result ->
        if (result.isSuccessful) {
            val uri = result.uriContent
            if (uri != null) {
                bitmap = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                } else {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source)
                }
            }
        }
    }

    val errorMessage by viewModel.errorMessage.collectAsState()
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            viewModel.clearMessage()
        }
    }

    val isSuccess by viewModel.isSuccess.collectAsState()
    LaunchedEffect(isSuccess) {
        if (isSuccess) {
            navController.popBackStack()
        }
    }

    LaunchedEffect(user) {
        if (id == null && user.email.isNotEmpty()) {
            userId = user.email
        }
    }

    LaunchedEffect(id) {
        if (id != null) {
            val idInt = id.toIntOrNull()
            if (idInt != null) {
                val data = viewModel.getItem(idInt) ?: return@LaunchedEffect
                userId = data.userId
                nama = data.nama
                deskripsi = data.deskripsi
                harga = data.harga.toString()
                sudahDibeli = data.sudahDibeli
                gambarUrl = data.gambarUrl
                createdAt = data.createdAt
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = if (id == null) stringResource(id = R.string.tambah_item) else stringResource(id = R.string.edit_item))
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.kembali),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(onClick = {
                        if (nama.isBlank() || deskripsi.isBlank() || harga.isBlank() || harga.toIntOrNull() == null) {
                            Toast.makeText(context, R.string.invalid, Toast.LENGTH_LONG).show()
                            return@IconButton
                        }

                        val hargaInt = harga.toIntOrNull() ?: 0
                        val finalUserId = if (userId.isEmpty()) user.email else userId

                        if (finalUserId.isEmpty()) {
                            Toast.makeText(context, "Silakan login terlebih dahulu!", Toast.LENGTH_LONG).show()
                            return@IconButton
                        }

                        if (id == null) {
                            viewModel.insert(finalUserId, nama, deskripsi, hargaInt, bitmap)
                        } else {
                            val idInt = id.toIntOrNull()
                            if (idInt != null) {
                                viewModel.update(idInt, finalUserId, nama, deskripsi, hargaInt, sudahDibeli, gambarUrl, createdAt, bitmap)
                            }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Outlined.Check,
                            contentDescription = stringResource(R.string.simpan),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (id != null) {
                        DeleteAction(delete = { showDialog = true })
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val options = CropImageContractOptions(
                    null, CropImageOptions(
                        imageSourceIncludeGallery = true,
                        imageSourceIncludeCamera = true,
                        fixAspectRatio = true
                    )
                )
                launcher.launch(options)
            }) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = stringResource(R.string.tambah_gambar)
                )
            }
        }
    ) { padding ->
        FormItem(
            nama = nama, onNamaChange = { nama = it },
            deskripsi = deskripsi, onDeskripsiChange = { deskripsi = it },
            harga = harga, onHargaChange = { harga = it },
            bitmap = bitmap, gambarUrl = gambarUrl,
            modifier = Modifier.padding(padding)
        )
        if (id != null && showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(stringResource(R.string.hapus)) },
                text = { Text(stringResource(R.string.pesan_hapus)) },
                confirmButton = {
                    TextButton(onClick = {
                        showDialog = false
                        id.toIntOrNull()?.let { viewModel.delete(it) }
                    }) {
                        Text(stringResource(R.string.tombol_hapus))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text(stringResource(R.string.tombol_batal))
                    }
                }
            )
        }
    }
}

@Composable
fun DeleteAction(delete: () -> Unit) {
    IconButton(onClick = delete) {
        Icon(
            imageVector = Icons.Outlined.Delete,
            contentDescription = stringResource(R.string.hapus),
            tint = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun FormItem(
    nama: String, onNamaChange: (String) -> Unit,
    deskripsi: String, onDeskripsiChange: (String) -> Unit,
    harga: String, onHargaChange: (String) -> Unit,
    bitmap: Bitmap?, gambarUrl: String?,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (bitmap != null) {
            AsyncImage(
                model = bitmap,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        } else if (gambarUrl != null) {
            AsyncImage(
                model = gambarUrl,
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
        }
        OutlinedTextField(
            value = nama, onValueChange = onNamaChange,
            label = { Text(stringResource(R.string.nama_barang)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = deskripsi, onValueChange = onDeskripsiChange,
            label = { Text(stringResource(R.string.berat_barang)) },
            placeholder = { Text("misal: 1 kg") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = harga, onValueChange = onHargaChange,
            label = { Text(stringResource(R.string.jumlah_barang)) },
            placeholder = { Text("0") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
