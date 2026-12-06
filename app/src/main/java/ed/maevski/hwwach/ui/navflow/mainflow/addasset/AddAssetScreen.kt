package ed.maevski.hwwach.ui.navflow.mainflow.addasset

import androidx.compose.ui.res.stringResource
import ed.maevski.hwwach.R
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ed.maevski.hwwach.ui.components.ImageGallery

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAssetScreen(
    modifier: Modifier = Modifier,
    state: AddAssetScreenState,
    onAction: (AddAssetScreenAction) -> Unit,
    onNavigateToCamera: () -> Unit = {}
) {
    var showSourceSheet by rememberSaveable { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        uris.forEach { uri -> onAction(AddAssetScreenAction.AddImage(uri.toString())) }
    }

    val sheetState = rememberModalBottomSheetState()

    val localOnAction = remember(onAction, onNavigateToCamera) {
        { action: AddAssetScreenAction ->
            when (action) {
                AddAssetScreenAction.ShowSourceSelector -> showSourceSheet = true
                AddAssetScreenAction.OpenGallery -> {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                AddAssetScreenAction.OpenCamera -> {
                    onAction(action)
                    onNavigateToCamera()
                }
                else -> onAction(action)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().imePadding(),
        topBar = {
            TopAppBar(
                title = { Text(text = if (state.isEdit) stringResource(R.string.ui_edit_asset) else stringResource(R.string.ui_add_asset)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(AddAssetScreenAction.NavigateBack) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.ui_back))
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.Top
            ) {
                if (!state.isEdit) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        UploadQueueCard(state = state, onAction = onAction)
                    }
                }

                item {
                    ImageGallery(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .heightIn(min = 120.dp, max = 320.dp),
                        photos = state.photos,
                        onImageClick = { clientId -> localOnAction(AddAssetScreenAction.OpenFullImage(clientId)) },
                        onDeleteClick = { photo -> localOnAction(AddAssetScreenAction.RemovePhoto(photo)) },
                        showSourceSelector = { localOnAction(AddAssetScreenAction.ShowSourceSelector) },
                        enabled = !state.isLoading,
                        lockSent = false,
                    )
                }

                item {
                    Column {
                        AddFormTextField(
                            value = state.name,
                            onValueChange = { onAction(AddAssetScreenAction.InputName(it)) },
                            label = stringResource(R.string.ui_name)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        CategoryAutocompleteField(state = state, onAction = onAction)
                        Spacer(modifier = Modifier.height(12.dp))
                        state.groupName?.let { g ->
                            Text(
                                text = "Из группы «$g»: место и МОЛ взяты из группы",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }
                        LocationRow(state = state, onAction = onAction)
                        if (state.canPickMol && !state.isEdit) {
                            Spacer(modifier = Modifier.height(12.dp))
                            MolRow(state = state, onAction = onAction)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        AddFormTextField(
                            value = state.inventoryNumber,
                            onValueChange = { onAction(AddAssetScreenAction.InputInventoryNumber(it)) },
                            label = stringResource(R.string.ui_inventory_number_optional)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        AddFormTextField(
                            value = state.comment,
                            onValueChange = { onAction(AddAssetScreenAction.InputComment(it)) },
                            label = stringResource(R.string.ui_comment)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                if (state.errorMessage.isNotEmpty()) {
                    item {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }

                item {
                    if (state.isEdit) {
                        PrimaryButton(text = stringResource(R.string.ui_save), enabled = state.editLoaded && !state.isLoading) {
                            onAction(AddAssetScreenAction.Submit(next = false))
                        }
                    } else {
                        // на инвентаризации основной сценарий — серия: сохранить и сразу следующий
                        PrimaryButton(text = stringResource(R.string.ui_save_and_next), enabled = !state.isLoading) {
                            onAction(AddAssetScreenAction.Submit(next = true))
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            enabled = !state.isLoading,
                            shape = RoundedCornerShape(16.dp),
                            onClick = { onAction(AddAssetScreenAction.Submit(next = false)) },
                        ) { Text(stringResource(R.string.ui_save_and_exit)) }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                        .clickable(enabled = false) { },
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    LocationSheet(state = state, onAction = onAction)
    MolSheet(state = state, onAction = onAction)
    AppPhotosSheet(state = state, onAction = onAction)

    if (showSourceSheet) {
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { showSourceSheet = false },
            sheetState = sheetState,
            dragHandle = { BottomSheetDefaults.DragHandle() },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = stringResource(R.string.ui_add_photo),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.ui_take_photo)) },
                    leadingContent = { Icon(Icons.Default.PhotoCamera, contentDescription = null) },
                    modifier = Modifier
                        .clickable {
                            showSourceSheet = false
                            localOnAction(AddAssetScreenAction.OpenCamera)
                        }
                        .padding(horizontal = 12.dp)
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.ui_app_gallery)) },
                    supportingContent = { Text(stringResource(R.string.ui_gallery_photos_hint)) },
                    leadingContent = { Icon(Icons.Default.Collections, contentDescription = null) },
                    modifier = Modifier
                        .clickable {
                            showSourceSheet = false
                            localOnAction(AddAssetScreenAction.OpenAppPhotos)
                        }
                        .padding(horizontal = 12.dp)
                )
                ListItem(
                    headlineContent = { Text(stringResource(R.string.ui_phone_gallery)) },
                    leadingContent = { Icon(Icons.Default.Image, contentDescription = null) },
                    modifier = Modifier
                        .clickable {
                            showSourceSheet = false
                            localOnAction(AddAssetScreenAction.OpenGallery)
                        }
                        .padding(horizontal = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun PrimaryButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        enabled = enabled,
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f),
        )
    ) {
        Text(text = text, fontSize = 16.sp, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun AddFormTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val unfocusedBorderColor = if (value.isNotEmpty()) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }

    OutlinedTextField(
        modifier = modifier.fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        interactionSource = interactionSource,
        label = {
            Text(text = label)
        },
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = unfocusedBorderColor,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.outline,
            focusedTextColor = MaterialTheme.colorScheme.primary,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedContainerColor = MaterialTheme.colorScheme.background,
            unfocusedContainerColor = MaterialTheme.colorScheme.background
        )
    )
}

// @Composable
// private fun ImageCard(
//     modifier: Modifier = Modifier,
//     photo: Photo,
// ) {
//     PriorityAsyncImage(
//         photo = photo,
//         contentDescription = "Image",
//         modifier = modifier
//             .clip(RoundedCornerShape(16.dp)),
//         contentScale = ContentScale.Crop
//     )
// }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryAutocompleteField(
    modifier: Modifier = Modifier,
    state: AddAssetScreenState,
    onAction: (AddAssetScreenAction) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val unfocusedBorderColor = if (state.categoryText.isNotEmpty() || state.selectedCategory != null) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline
    }

    val trimmedText = state.categoryText.trim()
    val isDropdownExpanded = state.isCategoryDropdownVisible &&
            (state.categorySuggestions.isNotEmpty() || state.canAddCustomCategory)

    Column(modifier = modifier.fillMaxWidth()) {
        ExposedDropdownMenuBox(
            modifier = Modifier.fillMaxWidth(),
            expanded = isDropdownExpanded,
            onExpandedChange = { onAction(AddAssetScreenAction.SetCategoryDropdownVisible(it)) }
        ) {
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryEditable),
                value = state.categoryText,
                onValueChange = {
                    onAction(AddAssetScreenAction.InputCategoryText(it))
                },
                label = {
                    Text(text = stringResource(R.string.ui_category))
                },
                shape = RoundedCornerShape(16.dp),
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.isSearchingCategories) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        if (state.categoryText.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    onAction(AddAssetScreenAction.InputCategoryText(""))
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = stringResource(R.string.ui_clear),
                                    tint = MaterialTheme.colorScheme.outline
                                )
                            }
                        } else {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = isDropdownExpanded)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = unfocusedBorderColor,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.outline,
                    focusedTextColor = MaterialTheme.colorScheme.primary,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background
                ),
                interactionSource = interactionSource
            )

            ExposedDropdownMenu(
                modifier = Modifier
                    .exposedDropdownSize(matchAnchorWidth = true)
                    .heightIn(max = 240.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(vertical = 4.dp),
                expanded = isDropdownExpanded,
                onDismissRequest = {
                    onAction(AddAssetScreenAction.SetCategoryDropdownVisible(false))
                }
            ) {
                state.categorySuggestions.forEach { category ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                CategoryLevelBadge(level = category.level)
                            }
                        },
                        onClick = {
                            onAction(AddAssetScreenAction.SelectCategory(category))
                        }
                    )
                }

                if (state.canAddCustomCategory) {
                    if (state.categorySuggestions.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    }
                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Добавить категорию: \"$trimmedText\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        onClick = {
                            onAction(AddAssetScreenAction.CreateCustomCategory)
                        }
                    )
                }
            }
        }

        // Подсказка, если введено 1 или 2 символа
        if (trimmedText.length in 1..2) {
            Text(
                text = stringResource(R.string.ui_search_minimum),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
}

@Composable
fun CategoryLevelBadge(level: Int) {
    val (label, bg, fg) = when (level) {
        1 -> Triple("L1", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        2 -> Triple("L2", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
        else -> Triple("L3", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = label,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AddFormPreview() {
    AddAssetScreen(
        state = AddAssetScreenState(),
        onAction = { /* Do nothing */ }
    )
}
