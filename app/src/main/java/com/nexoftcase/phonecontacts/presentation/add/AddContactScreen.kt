package com.nexoftcase.phonecontacts.presentation.add

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.nexoftcase.phonecontacts.R
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.text.TextStyle
import androidx.core.content.FileProvider
import com.airbnb.lottie.compose.*
import java.io.File
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.Manifest

/**
 * Add Contact Screen - Modal Style
 * Displays as a modal sheet with rounded corners
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddContactSheet(
    onDismiss: () -> Unit,
    onContactCreated: () -> Unit,
    viewModel: AddContactViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showPhotoSheet by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    val dismissSheet: () -> Unit = {
        viewModel.resetState()
        onDismiss()
    }

    val focusManager = LocalFocusManager.current

    val context = LocalContext.current

    // FocusRequesters for keyboard navigation
    val lastNameFocusRequester = remember { FocusRequester() }
    val phoneFocusRequester = remember { FocusRequester() }

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.updatePhoto(it.toString())
        }
    }

    // Kamera için URI
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    // Kamera launcher
        val cameraLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicture()
        ) { success ->
            if (success && photoUri != null) {
                viewModel.updatePhoto(photoUri.toString())
            }
        }

    // Kamera permission launcher
        val cameraPermissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                val file = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
                photoUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                cameraLauncher.launch(photoUri)
            }
        }

    // Show success dialog when contact is created
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            showSuccessDialog = true
        }
    }

    Dialog(
        onDismissRequest = dismissSheet,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            color = Color.White,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top Bar
                TopAppBar(
                    title = {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "New Contact",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 20.sp,
                                color = Color.Black
                            )
                        }
                    },
                    navigationIcon = {
                        TextButton(onClick = dismissSheet) {
                            Text(
                                text = "Cancel",
                                color = Color(0xFF4169E1),
                                fontSize = 16.sp
                            )
                        }
                    },
                    actions = {
                        TextButton(
                            onClick = {
                                if (!uiState.isLoading) {
                                    viewModel.createContact(
                                        context = context,
                                        onSuccess = {
                                            showSuccessDialog = true
                                        },
                                        onError = { error ->
                                            // TODO: Show error toast
                                        }
                                    )
                                }
                            },
                            enabled = !uiState.isLoading &&
                                    (uiState.firstName.isNotBlank() ||
                                            uiState.lastName.isNotBlank() ||
                                            uiState.phoneNumber.isNotBlank())
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color(0xFF4169E1),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "Done",
                                    color = if (uiState.firstName.isNotBlank() ||
                                        uiState.lastName.isNotBlank() ||
                                        uiState.phoneNumber.isNotBlank())
                                        Color(0xFF4169E1) else Color.Gray,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.White
                    )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(24.dp))

                    // Profile Photo
                    if (uiState.photoUrl != null) {
                        val photoUrl = uiState.photoUrl!!  // Assert non-null since we checked above
                        AsyncImage(
                            model = if (photoUrl.startsWith("content://")) {
                                Uri.parse(photoUrl)
                            } else {
                                photoUrl
                            },
                            contentDescription = "Profile Photo",
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0E0E0)),
                            contentScale = ContentScale.Crop,
                            placeholder = painterResource(id = R.drawable.person),
                            error = painterResource(id = R.drawable.person)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.person), // Your custom image
                            contentDescription = "Add Photo",
                            modifier = Modifier
                                .size(120.dp) // Adjust size as needed
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    TextButton(onClick = { showPhotoSheet = true }) {
                        Text(
                            text = if (uiState.photoUrl == null) "Add Photo" else "Change Photo",
                            color = Color(0xFF4169E1),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // First Name
                    OutlinedTextField(
                        value = uiState.firstName,
                        onValueChange = { viewModel.updateFirstName(it) },
                        placeholder = { Text("First Name", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { lastNameFocusRequester.requestFocus() }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(fontSize = 14.sp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Last Name
                    OutlinedTextField(
                        value = uiState.lastName,
                        onValueChange = { viewModel.updateLastName(it) },
                        placeholder = { Text("Last Name", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(lastNameFocusRequester),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { phoneFocusRequester.requestFocus() }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(fontSize = 14.sp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Phone Number
                    OutlinedTextField(
                        value = uiState.phoneNumber,
                        onValueChange = { viewModel.updatePhoneNumber(it) },
                        placeholder = { Text("Phone Number", color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(phoneFocusRequester),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                if (!uiState.isLoading &&
                                    (uiState.firstName.isNotBlank() ||
                                            uiState.lastName.isNotBlank() ||
                                            uiState.phoneNumber.isNotBlank())) {
                                    viewModel.createContact(
                                        context = context,
                                        onSuccess = { showSuccessDialog = true },
                                        onError = { }
                                    )
                                }
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color(0xFFE0E0E0)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        textStyle = TextStyle(fontSize = 14.sp)
                    )
                }
            }
        }
    }

    // Photo Selection Bottom Sheet
    if (showPhotoSheet) {
        PhotoSelectionSheet(
            onDismiss = { showPhotoSheet = false },
            onCameraClick = {
                showPhotoSheet = false
                when (PackageManager.PERMISSION_GRANTED) {
                    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) -> {
                        val file = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
                        photoUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        cameraLauncher.launch(photoUri)
                    }
                    else -> {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            },
            onGalleryClick = {
                imagePickerLauncher.launch("image/*")
                showPhotoSheet = false
            }
        )
    }

    // Success Dialog
    if (showSuccessDialog) {
        SuccessDialog(
            onDismiss = {
                showSuccessDialog = false
                viewModel.resetState()
                onContactCreated()
            }
        )
    }
}

/**
 * Photo Selection Bottom Sheet
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoSelectionSheet(
    onDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = {
            onDismiss()
        },
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Camera Button
            OutlinedButton(
                onClick = onCameraClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                ),
                border = BorderStroke(1.dp, Color.Black)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.camera), // Kendi icon'unuz
                    contentDescription = "Camera",
                    modifier = Modifier.size(24.dp),
                    colorFilter = null // Eğer icon siyah değilse ColorFilter ekleyebilirsiniz
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Camera", fontSize = 16.sp, color = Color.Black, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gallery Button
            OutlinedButton(
                onClick = onGalleryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                ),
                border = BorderStroke(1.dp, Color.Black)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.gallery), // Kendi icon'unuz
                    contentDescription = "Camera",
                    modifier = Modifier.size(24.dp),
                    colorFilter = null // Eğer icon siyah değilse ColorFilter ekleyebilirsiniz
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gallery", fontSize = 16.sp, color = Color.Black, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cancel Button
            TextButton(onClick = {
                onDismiss()
            }) {
                Text(
                    text = "Cancel",
                    color = Color(0xFF4169E1),
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Success Dialog
 */
@Composable
fun SuccessDialog(onDismiss: () -> Unit) {
    // Full screen surface (not a dialog)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()  // Handle status bar
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Lottie Animation
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.done))
            val progress by animateLottieCompositionAsState(
                composition = composition,
                iterations = 1
            )

            LottieAnimation(
                composition = composition,
                progress = { progress },
                modifier = Modifier.size(200.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "All Done!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "New contact saved 🎉",
                fontSize = 16.sp,
                color = Color.Gray
            )

            // Auto dismiss after animation completes (2.5 seconds)
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(2500)
                onDismiss()
            }
        }
    }
}