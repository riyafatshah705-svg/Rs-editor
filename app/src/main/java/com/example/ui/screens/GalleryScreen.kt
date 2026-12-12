package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiStudioSpec
import com.example.data.CreativeProject
import com.example.data.FirestoreRepository
import com.example.data.SavedCharacter
import com.example.data.StudioCatalog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonOutline
import com.example.ui.theme.PureBlack
import com.example.ui.viewmodel.ResourceState

@Composable
fun GalleryScreen(
    projectsState: ResourceState<List<CreativeProject>>,
    charactersState: ResourceState<List<SavedCharacter>>,
    initialTabIndex: Int = 0,
    onToggleFavorite: (CreativeProject) -> Unit,
    onDeleteProject: (CreativeProject) -> Unit,
    onRemixInStudio: (AiStudioSpec, String) -> Unit,
    onCreateCharacter: (name: String, archetype: String, appearance: String, personality: String, style: String, backstory: String?) -> Unit,
    onDeleteCharacter: (String) -> Unit,
    onOpenCreateTab: () -> Unit,
    contentPadding: PaddingValues
) {
    var selectedSubTab by remember(initialTabIndex) { mutableIntStateOf(initialTabIndex) }
    var filterMode by remember { mutableStateOf("All") }
    var selectedProject by remember { mutableStateOf<CreativeProject?>(null) }
    var showNewCharacterDialog by remember { mutableStateOf(false) }

    val filters = listOf("All", "Favorites", "Visual & Photo", "Video & Audio", "3D & Worlds", "Code & Apps")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding()
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    NeonPillBadge(text = "CLOUD GALLERY")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Creations & Characters",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                if (selectedSubTab == 1) {
                    Button(
                        onClick = { showNewCharacterDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = PureBlack),
                        modifier = Modifier.testTag("add_character_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Character", fontWeight = FontWeight.Bold)
                    }
                }
            }

            TabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = DeepSlateSurface,
                contentColor = NeonBlue,
                indicator = { tabPositions ->
                    if (selectedSubTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                            color = NeonBlue
                        )
                    }
                },
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = selectedSubTab == 0,
                    onClick = { selectedSubTab = 0 },
                    text = { Text("Saved Projects") }
                )
                Tab(
                    selected = selectedSubTab == 1,
                    onClick = { selectedSubTab = 1 },
                    text = { Text("Character Library") }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedSubTab == 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { label ->
                    val active = filterMode == label
                    FilterChip(
                        selected = active,
                        onClick = { filterMode = label },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonBlue,
                            selectedLabelColor = PureBlack,
                            containerColor = DeepSlateSurface,
                            labelColor = CoolSlate
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = active,
                            borderColor = NeonOutline,
                            selectedBorderColor = CyberCyan
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (projectsState) {
                is ResourceState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NeonBlue)
                    }
                }
                is ResourceState.Error -> {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyStatePanel(
                            icon = Icons.Rounded.Collections,
                            title = "Gallery Sync Error",
                            subtitle = projectsState.message
                        )
                    }
                }
                is ResourceState.Success -> {
                    val filtered = remember(projectsState.data, filterMode) {
                        projectsState.data.filter { item ->
                            when (filterMode) {
                                "All" -> true
                                "Favorites" -> item.favorite
                                else -> item.category == filterMode
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStatePanel(
                                icon = Icons.Rounded.AutoAwesome,
                                title = "No Saved Creations Yet",
                                subtitle = "Generate artwork, storyboards, or code in any of the 23 AI Studios and tap Save to Gallery.",
                                actionLabel = "Open Create Studio",
                                onAction = onOpenCreateTab
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { project ->
                                ProjectGalleryCard(
                                    project = project,
                                    onClick = { selectedProject = project },
                                    onToggleFavorite = { onToggleFavorite(project) }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            when (charactersState) {
                is ResourceState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = NeonBlue)
                    }
                }
                is ResourceState.Error -> {
                    Box(modifier = Modifier.padding(16.dp)) {
                        EmptyStatePanel(
                            icon = Icons.Rounded.Group,
                            title = "Character Library Error",
                            subtitle = charactersState.message
                        )
                    }
                }
                is ResourceState.Success -> {
                    val characters = charactersState.data
                    if (characters.isEmpty()) {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStatePanel(
                                icon = Icons.Rounded.Group,
                                title = "No Characters Saved",
                                subtitle = "Create reusable characters for consistent visuals and dialogue across Cartoon, Comic, Video, and 3D studios.",
                                actionLabel = "Create First Character",
                                onAction = { showNewCharacterDialog = true }
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(characters, key = { it.id }) { character ->
                                NeonCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(character.name, style = MaterialTheme.typography.titleMedium)
                                                Text("${character.archetype} • ${character.stylePreset}", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                                            }
                                            IconButton(onClick = { onDeleteCharacter(character.id) }) {
                                                Icon(Icons.Rounded.Delete, contentDescription = "Delete Character", tint = CoolSlate)
                                            }
                                        }
                                        Text(character.appearance, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                                        Text("Voice & Traits: ${character.personality}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedProject?.let { project ->
        ProjectDetailDialog(
            project = project,
            onDismiss = { selectedProject = null },
            onDelete = {
                onDeleteProject(project)
                selectedProject = null
            },
            onRemix = {
                val studio = StudioCatalog.findById(project.studioId)
                selectedProject = null
                onRemixInStudio(studio, project.prompt)
            }
        )
    }

    if (showNewCharacterDialog) {
        NewCharacterDialog(
            onDismiss = { showNewCharacterDialog = false },
            onSave = { name, archetype, appearance, personality, style, backstory ->
                onCreateCharacter(name, archetype, appearance, personality, style, backstory)
                showNewCharacterDialog = false
            }
        )
    }
}

@Composable
private fun ProjectGalleryCard(
    project: CreativeProject,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val decodedBitmap = remember(project.id, project.localImagePath, project.previewBase64) {
        FirestoreRepository.decodeProjectBitmap(project)
    }

    NeonCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gallery_project_${project.id}")
    ) {
        Column {
            if (decodedBitmap != null) {
                Image(
                    bitmap = decodedBitmap.asImageBitmap(),
                    contentDescription = project.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = project.studioName,
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberCyan
                        )
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (project.favorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite Project",
                            tint = if (project.favorite) NeonBlue else CoolSlate
                        )
                    }
                }
                Text(
                    text = project.outputText.ifBlank { project.prompt },
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ProjectDetailDialog(
    project: CreativeProject,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onRemix: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val bitmap = remember(project.id, project.localImagePath, project.previewBase64) {
        FirestoreRepository.decodeProjectBitmap(project)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        textContentColor = MaterialTheme.colorScheme.onSurface,
        title = {
            Column {
                Text(project.title, style = MaterialTheme.typography.titleLarge)
                Text(project.studioName, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = project.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.FillWidth
                    )
                }
                Text("Prompt", style = MaterialTheme.typography.labelMedium, color = NeonBlue)
                Text(project.prompt, style = MaterialTheme.typography.bodySmall, color = CoolSlate)

                if (project.outputText.isNotBlank()) {
                    Text("Output", style = MaterialTheme.typography.labelMedium, color = NeonBlue)
                    Text(project.outputText, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { clipboard.setText(AnnotatedString(project.outputText.ifBlank { project.prompt })) }) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = CyberCyan)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = ErrorCrimson)
                }
                Button(
                    onClick = onRemix,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = PureBlack)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Remix")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = CoolSlate)
            }
        }
    )
}

@Composable
private fun NewCharacterDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, archetype: String, appearance: String, personality: String, style: String, backstory: String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var archetype by remember { mutableStateOf("") }
    var appearance by remember { mutableStateOf("") }
    var personality by remember { mutableStateOf("") }
    var stylePreset by remember { mutableStateOf("3D") }
    var backstory by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonBlue,
        unfocusedBorderColor = NeonOutline,
        focusedTextColor = MaterialTheme.colorScheme.onBackground,
        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = { Text("New Character Profile", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80); errorText = null },
                    label = { Text("Character Name") },
                    singleLine = true,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = archetype,
                    onValueChange = { archetype = it.take(80); errorText = null },
                    label = { Text("Role / Archetype") },
                    placeholder = { Text("e.g. Cybernetic Explorer") },
                    singleLine = true,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = appearance,
                    onValueChange = { appearance = it.take(1500); errorText = null },
                    label = { Text("Visual Appearance") },
                    minLines = 2,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = personality,
                    onValueChange = { personality = it.take(800); errorText = null },
                    label = { Text("Personality & Voice") },
                    singleLine = true,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = stylePreset,
                    onValueChange = { stylePreset = it.take(60) },
                    label = { Text("Style Preset (3D, Anime, Cartoon)") },
                    singleLine = true,
                    colors = fieldColors
                )
                OutlinedTextField(
                    value = backstory,
                    onValueChange = { backstory = it.take(1500) },
                    label = { Text("Backstory (Optional)") },
                    minLines = 2,
                    colors = fieldColors
                )
                if (!errorText.isNullOrBlank()) {
                    Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = ErrorCrimson)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || archetype.isBlank() || appearance.isBlank() || personality.isBlank()) {
                        errorText = "Name, archetype, appearance, and personality are required."
                    } else {
                        onSave(name, archetype, appearance, personality, stylePreset.ifBlank { "3D" }, backstory.ifBlank { null })
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = PureBlack)
            ) {
                Text("Save Character", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CoolSlate)
            }
        }
    )
}
