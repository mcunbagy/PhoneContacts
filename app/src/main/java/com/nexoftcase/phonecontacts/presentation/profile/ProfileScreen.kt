package com.nexoftcase.phonecontacts.presentation.profile

import android.Manifest
import android.content.ContentProviderOperation
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.palette.graphics.Palette
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.core.content.FileProvider
import com.nexoftcase.phonecontacts.presentation.add.PhotoSelectionSheet
import java.io.File

/**
 * Profile Screen - iOS Style Modal with Drag-to-Dismiss and Save to Device
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    contactId: String,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showMenu by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(false) }
    var showDeleteSheet by remember { mutableStateOf(false) }
    var isSavedToDevice by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    var showPhotoSheet by remember { mutableStateOf(false) }

    // Edit state
    var editFirstName by remember { mutableStateOf("") }
    var editLastName by remember { mutableStateOf("") }
    var editPhoneNumber by remember { mutableStateOf("") }
    var editPhotoUrl by remember { mutableStateOf<String?>(null) }

    // Dominant color for shadow
    var dominantColor by remember { mutableStateOf(Color(0xFFE0E0E0)) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Permission launcher for READ/WRITE_CONTACTS
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val readGranted = permissions[Manifest.permission.READ_CONTACTS] == true
        val writeGranted = permissions[Manifest.permission.WRITE_CONTACTS] == true

        // After permissions granted, check if contact exists
        if (readGranted && uiState is ProfileUiState.Success) {
            val contact = (uiState as ProfileUiState.Success).contact
            isSavedToDevice = isContactInDevice(context, contact.phoneNumber)
        }

        if (writeGranted) {
            // Permission granted, save contact
            if (uiState is ProfileUiState.Success) {
                val contact = (uiState as ProfileUiState.Success).contact
                val success = saveContactToDevice(
                    context = context,
                    firstName = contact.firstName,
                    lastName = contact.lastName,
                    phoneNumber = contact.phoneNumber,
                    photoUrl = contact.photoUrl
                )
                if (success) {
                    isSavedToDevice = true
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = "User is added to your phone!",
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
        } else {
            // Permission denied
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Permission required to save contacts",
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    // Check if contact already exists in device when screen loads
    LaunchedEffect(contactId) {
        if (uiState is ProfileUiState.Success) {
            val contact = (uiState as ProfileUiState.Success).contact
            android.util.Log.d("ProfileScreen", "Checking if contact exists: ${contact.phoneNumber}")

            val hasReadPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED
            android.util.Log.d("ProfileScreen", "READ_CONTACTS permission: $hasReadPermission")

            if (hasReadPermission) {
                val exists = isContactInDevice(context, contact.phoneNumber)
                android.util.Log.d("ProfileScreen", "Contact exists in device: $exists")
                isSavedToDevice = exists
            } else {
                // Request READ_CONTACTS permission
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.READ_CONTACTS,
                        Manifest.permission.WRITE_CONTACTS
                    )
                )
            }
        }
    }

    // Check if should open in edit mode (from swipe edit button)
    LaunchedEffect(Unit) {
        val shouldEdit = navController.currentBackStackEntry
            ?.savedStateHandle
            ?.get<Boolean>("open_edit_mode") ?: false

        if (shouldEdit) {
            isEditMode = true
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.remove<Boolean>("open_edit_mode")
        }
    }

    // Image picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            editPhotoUrl = it.toString()
            scope.launch {
                dominantColor = extractDominantColor(context, it.toString())
            }
        }
    }

    // Kamera için URI
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    // Kamera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoUri != null) {
            editPhotoUrl = photoUri.toString()
            scope.launch {
                dominantColor = extractDominantColor(context, photoUri.toString())
            }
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

    // Drag to dismiss state
    var offsetY by remember { mutableFloatStateOf(0f) }
    var isDismissing by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val dismissThreshold = with(density) { 200.dp.toPx() }
    val velocityThreshold = 800f

    val draggableState = rememberDraggableState { delta ->
        if (!isDismissing) {
            val newOffset = offsetY + delta
            offsetY = newOffset.coerceAtLeast(0f)
        }
    }

    fun handleDragEnd(velocity: Float) {
        if (isDismissing) return

        scope.launch {
            val shouldDismiss = velocity > velocityThreshold || offsetY > dismissThreshold

            if (shouldDismiss) {
                isDismissing = true
                animate(
                    initialValue = offsetY,
                    targetValue = with(density) { 1000.dp.toPx() },
                    animationSpec = SpringSpec(stiffness = 300f)
                ) { value, _ -> offsetY = value }
                navController.navigateUp()
            } else {
                animate(
                    initialValue = offsetY,
                    targetValue = 0f,
                    animationSpec = SpringSpec(dampingRatio = 0.8f, stiffness = 300f)
                ) { value, _ -> offsetY = value }
            }
        }
    }

    Dialog(
        onDismissRequest = {
            if (!isDismissing) {
                isDismissing = true
                navController.navigateUp()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Card(
                        modifier = Modifier.padding(16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Green checkmark icon
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4CAF50)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = data.visuals.message,
                                color = Color(0xFF4CAF50),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(paddingValues)
                    .offset { IntOffset(0, offsetY.roundToInt()) }
                    .draggable(
                        state = draggableState,
                        orientation = Orientation.Vertical,
                        onDragStopped = { velocity -> handleDragEnd(velocity) }
                    ),
                color = Color.White,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                when (uiState) {
                    is ProfileUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF4169E1))
                        }
                    }

                    is ProfileUiState.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text((uiState as ProfileUiState.Error).message, color = Color.Red)
                                Spacer(Modifier.height(16.dp))
                                Button(onClick = { navController.navigateUp() }) { Text("Go Back") }
                            }
                        }
                    }

                    is ProfileUiState.Success -> {
                        val contact = (uiState as ProfileUiState.Success).contact

                        LaunchedEffect(contact) {
                            editFirstName = contact.firstName
                            editLastName = contact.lastName
                            editPhoneNumber = contact.phoneNumber
                            editPhotoUrl = contact.photoUrl

                            contact.photoUrl?.let { url ->
                                dominantColor = extractDominantColor(context, url)
                            }
                        }

                        Column(Modifier.fillMaxSize()) {
                            // Drag handle
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(40.dp)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(0xFFD1D1D6))
                                )
                            }

                            // Top Bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                if (isEditMode) {
                                    TextButton(
                                        onClick = {
                                            isEditMode = false
                                            editFirstName = contact.firstName
                                            editLastName = contact.lastName
                                            editPhoneNumber = contact.phoneNumber
                                            editPhotoUrl = contact.photoUrl
                                        },
                                        modifier = Modifier.align(Alignment.CenterStart)
                                    ) {
                                        Text("Cancel", color = Color(0xFF4169E1), fontSize = 16.sp)
                                    }

                                    Text(
                                        text = "Edit Contact",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.Center)
                                    )

                                    TextButton(
                                        onClick = {
                                            viewModel.updateContact(
                                                context = context,  // ADD THIS LINE
                                                firstName = editFirstName,
                                                lastName = editLastName,
                                                phoneNumber = editPhoneNumber,
                                                photo = editPhotoUrl,
                                                onSuccess = {
                                                    navController.previousBackStackEntry
                                                        ?.savedStateHandle
                                                        ?.set("contact_updated", true)
                                                    navController.navigateUp()
                                                }
                                            )
                                        },
                                        modifier = Modifier.align(Alignment.CenterEnd)
                                    ) {
                                        Text("Done", color = Color(0xFF4169E1), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                } else {
                                    Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                                        IconButton(onClick = { showMenu = true }) {
                                            Icon(Icons.Default.MoreVert, "Menu")
                                        }
                                        DropdownMenu(
                                            expanded = showMenu,
                                            onDismissRequest = { showMenu = false },
                                            modifier = Modifier
                                                .width(140.dp)
                                                .background(Color.White),
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            // Edit option
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        "Edit",
                                                        fontSize = 16.sp,
                                                        color = Color.Black
                                                    )
                                                },
                                                onClick = {
                                                    showMenu = false
                                                    isEditMode = true
                                                },
                                                trailingIcon = {
                                                    androidx.compose.foundation.Image(
                                                        painter = androidx.compose.ui.res.painterResource(id = com.nexoftcase.phonecontacts.R.drawable.edit),
                                                        contentDescription = "Edit",
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                },
                                                modifier = Modifier.height(40.dp)
                                            )

                                            androidx.compose.material3.HorizontalDivider(
                                                color = Color(0xFFD1D1D6),
                                                thickness = 1.dp
                                            )

                                            // Delete option
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        "Delete",
                                                        fontSize = 16.sp,
                                                        color = Color(0xFFDC3545)
                                                    )
                                                },
                                                onClick = {
                                                    showMenu = false
                                                    showDeleteSheet = true
                                                },
                                                trailingIcon = {
                                                    androidx.compose.foundation.Image(
                                                        painter = androidx.compose.ui.res.painterResource(id = com.nexoftcase.phonecontacts.R.drawable.delete),
                                                        contentDescription = "Delete",
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                },
                                                modifier = Modifier.height(40.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Content
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Spacer(modifier = Modifier.height(24.dp))

                                // Profile Photo
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(120.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(180.dp)
                                            .graphicsLayer {
                                                scaleX = 2.0f
                                                scaleY = 2.0f
                                                alpha = 0.3f
                                            }
                                            .blur(120.dp)
                                            .background(dominantColor.copy(alpha = 0.25f), CircleShape)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(120.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE0E0E0))
                                            .clickable(enabled = isEditMode) {
                                                showPhotoSheet = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (editPhotoUrl != null) {
                                            AsyncImage(
                                                model = editPhotoUrl,
                                                contentDescription = "Profile Photo",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = "No Photo",
                                                modifier = Modifier.size(70.dp),
                                                tint = Color.White
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                TextButton(onClick = {
                                    isEditMode = true  // Enter edit mode first
                                    showPhotoSheet = true
                                }) {
                                    Text("Change Photo", color = Color(0xFF4169E1), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(16.dp))

                                // Fields
                                if (isEditMode) {
                                    OutlinedTextField(
                                        value = editFirstName,
                                        onValueChange = { editFirstName = it },
                                        modifier = Modifier
                                            .fillMaxWidth(),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedBorderColor = Color.Black,
                                            unfocusedBorderColor = Color(0xFFE0E0E0)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = editLastName,
                                        onValueChange = { editLastName = it },
                                        modifier = Modifier
                                            .fillMaxWidth(),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedBorderColor = Color.Black,
                                            unfocusedBorderColor = Color(0xFFE0E0E0)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    OutlinedTextField(
                                        value = editPhoneNumber,
                                        onValueChange = { editPhoneNumber = it },
                                        modifier = Modifier
                                            .fillMaxWidth(),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color.White,
                                            unfocusedContainerColor = Color.White,
                                            focusedBorderColor = Color.Black,
                                            unfocusedBorderColor = Color(0xFFE0E0E0)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                } else {
                                    ViewModeField(editFirstName)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    ViewModeField(editLastName)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    ViewModeField(editPhoneNumber)
                                }

                                Spacer(modifier = Modifier.height(40.dp))

                                // Save to Phone Button
                                if (!isEditMode) {
                                    OutlinedButton(
                                        onClick = {
                                            if (ContextCompat.checkSelfPermission(
                                                    context, Manifest.permission.WRITE_CONTACTS
                                                ) == PackageManager.PERMISSION_GRANTED
                                            ) {
                                                val success = saveContactToDevice(
                                                    context, contact.firstName, contact.lastName,
                                                    contact.phoneNumber, contact.photoUrl
                                                )
                                                if (success) {
                                                    isSavedToDevice = true
                                                    scope.launch {
                                                        snackbarHostState.showSnackbar(
                                                            "User is added to your phone!",
                                                            duration = SnackbarDuration.Short
                                                        )
                                                    }
                                                } else {
                                                    // Check if it already exists
                                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                                                        isSavedToDevice = isContactInDevice(context, contact.phoneNumber)
                                                    }
                                                }
                                            } else {
                                                permissionLauncher.launch(
                                                    arrayOf(
                                                        Manifest.permission.READ_CONTACTS,
                                                        Manifest.permission.WRITE_CONTACTS
                                                    )
                                                )
                                            }
                                        },
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(56.dp),
                                        shape = RoundedCornerShape(28.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White),
                                        enabled = !isSavedToDevice
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.BookmarkBorder,
                                            contentDescription = "Save",
                                            modifier = Modifier.size(20.dp),
                                            tint = if (isSavedToDevice) Color.Gray else Color.Black
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isSavedToDevice) "Save to My Phone Contact" else "Save to My Phone Contact",
                                            fontSize = 16.sp,
                                            color = if (isSavedToDevice) Color.Gray else Color.Black
                                        )
                                    }

                                    if (isSavedToDevice) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = Color.Gray
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "This contact is already saved your phone.",
                                                fontSize = 12.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteSheet) {
        DeleteConfirmationSheet(
            onDismiss = { showDeleteSheet = false },
            onConfirm = {
                viewModel.deleteContact(
                    onSuccess = {
                        showDeleteSheet = false
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("contact_deleted", true)
                        navController.navigateUp()
                    }
                )
            }
        )
    }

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

}

private fun isContactInDevice(context: Context, phoneNumber: String): Boolean {
    return try {
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)

        val cursor = context.contentResolver.query(uri, projection, null, null, null)

        cursor?.use {
            val cleanTargetNumber = phoneNumber.replace(Regex("[\\s()-]"), "")
            android.util.Log.d("ProfileScreen", "Looking for: $cleanTargetNumber")

            while (it.moveToNext()) {
                val number = it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                val cleanNumber = number.replace(Regex("[\\s()-]"), "")

                android.util.Log.d("ProfileScreen", "Checking against: $cleanNumber")

                // Skip empty numbers and require minimum length match
                if (cleanNumber.isNotEmpty() && cleanTargetNumber.isNotEmpty() && cleanNumber.length >= 4 && cleanTargetNumber.length >= 4) {
                    if (cleanNumber == cleanTargetNumber) {
                        android.util.Log.d("ProfileScreen", "EXACT MATCH FOUND!")
                        return true
                    }
                }
            }
        }
        android.util.Log.d("ProfileScreen", "No match found")
        false
    } catch (e: Exception) {
        android.util.Log.e("ProfileScreen", "Error checking contact", e)
        e.printStackTrace()
        false
    }
}

private fun saveContactToDevice(
    context: Context,
    firstName: String,
    lastName: String,
    phoneNumber: String,
    photoUrl: String?
): Boolean {
    return try {
        val operations = ArrayList<ContentProviderOperation>()

        operations.add(
            ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                .build()
        )

        val displayName = "$firstName $lastName".trim()
        operations.add(
            ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME, firstName)
                .withValue(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME, lastName)
                .withValue(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, displayName)
                .build()
        )

        operations.add(
            ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, 0)
                .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phoneNumber)
                .withValue(ContactsContract.CommonDataKinds.Phone.TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
                .build()
        )

        context.contentResolver.applyBatch(ContactsContract.AUTHORITY, operations)
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

@Composable
private fun ViewModeField(text: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(text, fontSize = 16.sp, color = Color.Black)
        }
    }
}

private suspend fun extractDominantColor(context: Context, imageUrl: String): Color {
    return try {
        val loader = context.imageLoader
        val request = ImageRequest.Builder(context).data(imageUrl).allowHardware(false).build()
        val result = (loader.execute(request) as? SuccessResult)?.drawable
        val bitmap = (result as? BitmapDrawable)?.bitmap

        bitmap?.let {
            val palette = Palette.from(it).generate()
            val dominantSwatch = palette.dominantSwatch ?: palette.vibrantSwatch ?: palette.mutedSwatch
            dominantSwatch?.let { swatch -> Color(swatch.rgb) } ?: Color(0xFFE0E0E0)
        } ?: Color(0xFFE0E0E0)
    } catch (e: Exception) {
        Color(0xFFE0E0E0)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteConfirmationSheet(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Delete Contact", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Are you sure you want to delete this contact?", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("No", fontSize = 16.sp, color = Color.Black)
                }
                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                ) {
                    Text("Yes", fontSize = 16.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}