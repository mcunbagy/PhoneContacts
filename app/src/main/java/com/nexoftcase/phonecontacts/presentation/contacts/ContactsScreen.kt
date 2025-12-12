package com.nexoftcase.phonecontacts.presentation.contacts

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.nexoftcase.phonecontacts.domain.model.Contact
import com.nexoftcase.phonecontacts.navigation.Screen
import com.nexoftcase.phonecontacts.presentation.add.AddContactSheet
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.nexoftcase.phonecontacts.R
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Phone
import android.Manifest
import android.content.Context
import android.provider.ContactsContract
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign

/**
 * Contacts List Screen
 * Main screen displaying all contacts grouped alphabetically
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    navController: NavController,
    viewModel: ContactsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val searchHistoryList by viewModel.searchHistory.collectAsState()

    var showAddContactSheet by remember { mutableStateOf(false) }
    var showSuccessScreen by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var contactToDelete by remember { mutableStateOf<Contact?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Focus state for search bar
    var isSearchFocused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    // Show history when focused AND empty query AND has items
    val showSearchHistory = isSearchFocused && searchQuery.isEmpty() && searchHistoryList.isNotEmpty()

    // Check if contact was updated or deleted
    LaunchedEffect(Unit) {
        val wasUpdated = navController.currentBackStackEntry
            ?.savedStateHandle
            ?.get<Boolean>("contact_updated") ?: false

        val wasDeleted = navController.currentBackStackEntry
            ?.savedStateHandle
            ?.get<Boolean>("contact_deleted") ?: false

        if (wasUpdated) {
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.remove<Boolean>("contact_updated")

            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "User is updated!",
                    duration = SnackbarDuration.Short
                )
            }
        }

        if (wasDeleted) {
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.remove<Boolean>("contact_deleted")

            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "User is deleted!",
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                // Header with Title and Add Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Contacts",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black
                    )

                    IconButton(
                        onClick = { showAddContactSheet = true },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.add_contact),
                            contentDescription = "Add Contact",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Search Bar
                val focusRequester = remember { FocusRequester() }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchContacts(it) },
                    placeholder = {
                        Text(
                            text = "Search by name",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Gray,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.LightGray
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 16.dp)
                        .height(48.dp)
                        .focusRequester(focusRequester)
                        .onFocusChanged { focusState ->
                            isSearchFocused = focusState.isFocused
                        },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.LightGray
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 14.sp,
                        baselineShift = BaselineShift(0.1f)
                    )
                )

                // Search History Dropdown
                if (showSearchHistory) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    ) {
                        // Header - Outside white card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SEARCH HISTORY",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.Gray
                            )
                            TextButton(
                                onClick = {
                                    viewModel.clearSearchHistory()
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "Clear All",
                                    fontSize = 12.sp,
                                    color = Color(0xFF4169E1),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // White Card with History Items
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                searchHistoryList.forEachIndexed { index, term ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                viewModel.searchContacts(term)
                                                focusManager.clearFocus()
                                            }
                                            .padding(vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = {
                                                viewModel.removeSearchHistoryItem(term)
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "Remove",
                                                tint = Color.Gray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = term,
                                            fontSize = 14.sp,
                                            color = Color.Black
                                        )
                                    }

                                    if (index != searchHistoryList.lastIndex) {
                                        HorizontalDivider(
                                            thickness = 0.5.dp,
                                            color = Color(0xFFE0E0E0)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        },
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
        containerColor = Color(0xFFF6F6F6)
    ) { paddingValues ->
        //History açıkken contact listesini gösterme
        if (!showSearchHistory) {
            when (uiState) {
                is ContactsUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF4169E1))
                    }
                }

                is ContactsUiState.Empty -> {
                    EmptyStateView(
                        onCreateContact = { showAddContactSheet = true },
                        modifier = Modifier.padding(paddingValues),
                        isSearchResult = searchQuery.isNotEmpty()
                    )
                }

                is ContactsUiState.Success -> {
                    val groupedContacts = (uiState as ContactsUiState.Success).groupedContacts
                    ContactsList(
                        groupedContacts = groupedContacts,
                        onContactClick = { contact ->
                            focusManager.clearFocus() // Clear focus before navigate
                            navController.navigate(Screen.Profile.createRoute(contact.id))
                        },
                        onEditContact = { contact ->
                            focusManager.clearFocus()
                            navController.navigate(Screen.Profile.createRoute(contact.id))
                            navController.currentBackStackEntry
                                ?.savedStateHandle
                                ?.set("open_edit_mode", true)
                        },
                        onDeleteContact = { contact ->
                            contactToDelete = contact
                            showDeleteDialog = true
                        },
                        modifier = Modifier.padding(paddingValues)
                    )
                }

                is ContactsUiState.SearchResults -> {
                    val searchContacts = (uiState as ContactsUiState.SearchResults).contacts
                    SearchResultsList(
                        contacts = searchContacts,
                        onContactClick = { contact ->
                            focusManager.clearFocus()
                            navController.navigate(Screen.Profile.createRoute(contact.id))
                        },
                        onEditContact = { contact ->
                            focusManager.clearFocus()
                            navController.navigate(Screen.Profile.createRoute(contact.id))
                            navController.currentBackStackEntry
                                ?.savedStateHandle
                                ?.set("open_edit_mode", true)
                        },
                        onDeleteContact = { contact ->
                            contactToDelete = contact
                            showDeleteDialog = true
                        },
                        modifier = Modifier.padding(paddingValues)
                    )
                }
            }
        } else {
            // History açıkken boş alan (ya da loading göster)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        focusManager.clearFocus() // Boş alana tıklayınca focus kaldır
                    }
            )
        }
    }

    // Add Contact Sheet
    if (showAddContactSheet) {
        AddContactSheet(
            onDismiss = { showAddContactSheet = false },
            onContactCreated = {
                showAddContactSheet = false
                showSuccessScreen = true  // Show success screen after closing sheet
                viewModel.loadContacts()
            }
        )
    }

    // Success Screen (Full Screen)
    if (showSuccessScreen) {
        SuccessScreen(
            onDismiss = {
                showSuccessScreen = false
            }
        )
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog && contactToDelete != null) {
        DeleteContactDialog(
            contactName = contactToDelete!!.fullName,
            onDismiss = {
                showDeleteDialog = false
                contactToDelete = null
            },
            onConfirm = {
                scope.launch {
                    viewModel.deleteContact(contactToDelete!!.id)
                    showDeleteDialog = false
                    contactToDelete = null

                    // Show success snackbar
                    snackbarHostState.showSnackbar(
                        message = "User is deleted!",
                        duration = SnackbarDuration.Short
                    )
                }
            }
        )
    }
}

/**
 * Delete Confirmation Dialog - Bottom Sheet Style
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteContactDialog(
    contactName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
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
            Text(
                text = "Delete Contact",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Are you sure you want to delete this contact?",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
                ) {
                    Text("No", fontSize = 16.sp, color = Color.Black)
                }

                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black
                    )
                ) {
                    Text("Yes", fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Empty State View
 */
@Composable
fun EmptyStateView(
    onCreateContact: () -> Unit,
    modifier: Modifier = Modifier,
    isSearchResult: Boolean = false // YENİ PARAMETRE
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 70.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(
                id = if (isSearchResult) R.drawable.no_result else R.drawable.person
            ),
            contentDescription = if (isSearchResult) "No Results" else "No Contacts",
            modifier = Modifier.size(120.dp), // Büyük görsel için 120dp
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (isSearchResult) "No Results" else "No Contacts",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isSearchResult)
                "The user you are looking for could not be found."
            else
                "Contacts you've added will appear here.",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 40.dp)
        )

        if (!isSearchResult) {
            Spacer(modifier = Modifier.height(24.dp))
            TextButton(onClick = onCreateContact) {
                Text(
                    text = "Create New Contact",
                    color = Color(0xFF4169E1),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Contacts List with Alphabetical Grouping
 */
@Composable
fun ContactsList(
    groupedContacts: Map<Char, List<Contact>>,
    onContactClick: (Contact) -> Unit,
    onEditContact: (Contact) -> Unit,
    onDeleteContact: (Contact) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F6)),
        contentPadding = PaddingValues(vertical = 8.dp) // REMOVED horizontal padding
    ) {
        groupedContacts.forEach { (letter, contacts) ->
            // Header item
            item {
                Spacer(modifier = Modifier.height(8.dp)) // Space before each group
                Text(
                    text = letter.toString(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp) // Add horizontal padding here
                        .background(Color.White, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }

            // Contact items
            contacts.forEachIndexed { index, contact ->
                item {
                    SwipeableContactItem(
                        contact = contact,
                        onClick = { onContactClick(contact) },
                        onEdit = { onEditContact(contact) },
                        onDelete = { onDeleteContact(contact) },
                        isLast = index == contacts.size - 1
                    )
                }
            }

            // Bottom spacing after group
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/**
 * Swipeable Contact List Item with Custom Gesture
 */
@Composable
fun SwipeableContactItem(
    contact: Contact,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    isLast: Boolean = false
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val maxSwipe = -200f // Increased to hide profile picture and show both buttons fully
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
    ) {
        // Background buttons - ONLY VISIBLE when swiping
        if (offsetX < 0) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 0.dp)
                    .width(100.dp)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Edit Button - Blue
                Box(
                    modifier = Modifier
                        .width(50.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF1EA7FF))
                        .clickable {
                            scope.launch {
                                offsetX = 0f
                            }
                            onEdit()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.edit_white),
                        contentDescription = "Edit",
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Delete Button - Red
                Box(
                    modifier = Modifier
                        .width(50.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFFF3B30))
                        .clickable {
                            scope.launch {
                                offsetX = 0f
                            }
                            onDelete()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.delete_white),
                        contentDescription = "Delete",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Foreground content - WHITE CARD that slides over buttons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 24.dp) // Padding FIRST - creates margin
                .graphicsLayer {
                    translationX = offsetX
                }
                .background(
                    Color.White,
                    if (isLast) RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp) else RoundedCornerShape(0.dp)
                )
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            // Snap to position
                            offsetX = if (offsetX < maxSwipe / 2) {
                                maxSwipe
                            } else {
                                0f
                            }
                            android.util.Log.d("SwipeExact", "Final offsetX: $offsetX px")
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            val newOffset = offsetX + dragAmount
                            // Only allow left swipe
                            offsetX = newOffset.coerceIn(maxSwipe, 0f)
                        }
                    )
                }
        ) {
            Column {
                ContactListItemContent(
                    contact = contact,
                    onClick = {
                        if (offsetX == 0f) {
                            onClick()
                        } else {
                            offsetX = 0f
                        }
                    }
                )
                if (!isLast) {
                    Divider(
                        color = Color(0xFFF6F6F6),
                        thickness = 0.6.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Contact List Item Content
 */
@Composable
fun ContactListItemContent(
    contact: Contact,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp , vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile Photo with device indicator overlay
            val context = LocalContext.current
            val isInDevice = remember(contact.id) {
                mutableStateOf(checkIfContactInDevice(context, contact.phoneNumber))
            }

            Box {
                if (contact.photoUrl != null) {
                    AsyncImage(
                        model = contact.photoUrl,
                        contentDescription = "Profile Photo",
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEEF4FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = contact.fullName.firstOrNull()?.uppercase() ?: "?",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4169E1)
                        )
                    }
                }

                // Blue phone icon overlay if in device contacts
                if (isInDevice.value) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(Color(0xFF4169E1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = "In Device",
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Contact Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.fullName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = contact.formattedPhone,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Gray
                )
            }
        }

        Divider(color = Color(0xFFE0E0E0), thickness = 0.5.dp)
    }
}

/**
 * Full Screen Success Screen
 */
@Composable
fun SuccessScreen(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Green Check Circle
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4CAF50)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Success",
                    tint = Color.White,
                    modifier = Modifier.size(60.dp)
                )
            }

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

            // Auto dismiss after 2 seconds
            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(2000)
                onDismiss()
            }
        }
    }
}

/**
 * Search Results List - No grouping, single white card
 */
@Composable
fun SearchResultsList(
    contacts: List<Contact>,
    onContactClick: (Contact) -> Unit,
    onEditContact: (Contact) -> Unit,
    onDeleteContact: (Contact) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F6))
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        // Header
        Text(
            text = "TOP NAME MATCHES",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // White container with all contacts
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column {
                contacts.forEachIndexed { index, contact ->
                    SwipeableContactItem(
                        contact = contact,
                        onClick = { onContactClick(contact) },
                        onEdit = { onEditContact(contact) },
                        onDelete = { onDeleteContact(contact) },
                        isLast = false
                    )

                    // Seperator (son item hariç)
                    if (index < contacts.size - 1) {
                        Divider(
                            color = Color(0xFFE0E0E0),
                            thickness = 0.5.dp,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun checkIfContactInDevice(context: Context, phoneNumber: String): Boolean {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
        return false
    }

    return try {
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)

        val cursor = context.contentResolver.query(uri, projection, null, null, null)

        cursor?.use {
            val cleanTargetNumber = phoneNumber.replace(Regex("""[\s()-]"""), "")

            while (it.moveToNext()) {
                val number = it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                val cleanNumber = number.replace(Regex("""[\s()-]"""), "")

                if (cleanNumber.isNotEmpty() && cleanTargetNumber.isNotEmpty() &&
                    cleanNumber.length >= 4 && cleanTargetNumber.length >= 4) {
                    if (cleanNumber == cleanTargetNumber) {
                        return true
                    }
                }
            }
        }
        false
    } catch (e: Exception) {
        false
    }
}