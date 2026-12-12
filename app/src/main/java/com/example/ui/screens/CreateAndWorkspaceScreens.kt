package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.TipsAndUpdates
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiStudioSpec
import com.example.data.SavedCharacter
import com.example.data.StudioCatalog
import com.example.data.StudioCategory
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioGridCard
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepBlueGlow
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonOutline
import com.example.ui.theme.PureBlack
import com.example.ui.theme.SuccessMint
import com.example.ui.viewmodel.PromptAssistState
import com.example.ui.viewmodel.StudioGenerationState

@Composable
fun CreateStudioScreen(
    characters: List<SavedCharacter>,
    onSelectStudio: (AiStudioSpec, String?) -> Unit,
    onOpenCharacters: () -> Unit,
    contentPadding: PaddingValues
) {
    var selectedCategory by remember { mutableStateOf(StudioCategory.ALL) }
    var quickIdea by remember { mutableStateOf("") }

    val studios = remember(selectedCategory) {
        if (selectedCategory == StudioCategory.ALL) {
            StudioCatalog.allStudios
        } else {
            StudioCatalog.allStudios.filter { it.category == selectedCategory }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                NeonPillBadge(text = "CREATE STUDIO • 23 ENGINES")
                Text(
                    text = "Launch an AI Studio",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Start with an idea, pick a studio, or attach a reusable character.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate
                )
            }
        }

        // AI Prompt Assistant quick box
        item {
            NeonCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = NeonBlue)
                        Text(
                            text = "Quick Idea Launcher",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    OutlinedTextField(
                        value = quickIdea,
                        onValueChange = { quickIdea = it },
                        placeholder = {
                            Text(
                                "Describe anything to create, edit, animate or code...",
                                color = CoolSlate.copy(alpha = 0.7f)
                            )
                        },
                        minLines = 2,
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = NeonOutline,
                            cursorColor = NeonBlue,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_quick_idea_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onSelectStudio(
                                    StudioCatalog.findById("image_generator"),
                                    quickIdea.trim().ifBlank { null }
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = PureBlack)
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Visual Art")
                        }
                        OutlinedButton(
                            onClick = {
                                onSelectStudio(
                                    StudioCatalog.findById("code_studio"),
                                    quickIdea.trim().ifBlank { null }
                                )
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, NeonBlue)
                        ) {
                            Text("Code / Blueprint", color = CyberCyan)
                        }
                    }
                }
            }
        }

        // Character Library quick bar
        item {
            NeonCard(onClick = onOpenCharacters, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = CyberCyan)
                        Column {
                            Text("Character Library (${characters.size})", style = MaterialTheme.typography.titleSmall)
                            Text("Maintain consistent heroes across studios", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                        }
                    }
                    Text("Manage", style = MaterialTheme.typography.labelLarge, color = NeonBlue)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Studio Directory", subtitle = "Choose any specialized AI workspace")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudioCategory.entries.forEach { category ->
                        val selected = selectedCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonBlue,
                                selectedLabelColor = PureBlack,
                                containerColor = DeepSlateSurface,
                                labelColor = CoolSlate
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = NeonOutline,
                                selectedBorderColor = CyberCyan
                            )
                        )
                    }
                }
            }
        }

        val rows = studios.chunked(2)
        items(rows, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StudioGridCard(
                    studio = pair[0],
                    onClick = { onSelectStudio(pair[0], quickIdea.trim().ifBlank { null }) },
                    modifier = Modifier.weight(1f)
                )
                if (pair.size > 1) {
                    StudioGridCard(
                        studio = pair[1],
                        onClick = { onSelectStudio(pair[1], quickIdea.trim().ifBlank { null }) },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun StudioWorkspaceScreen(
    studio: AiStudioSpec,
    initialPrompt: String?,
    characters: List<SavedCharacter>,
    genState: StudioGenerationState,
    promptAssistState: PromptAssistState,
    onBack: () -> Unit,
    onEnhancePrompt: (rawIdea: String, style: String, character: SavedCharacter?, onDone: (String, String) -> Unit) -> Unit,
    onGenerateBlueprint: (prompt: String, style: String, character: SavedCharacter?, refBitmap: Bitmap?) -> Unit,
    onGenerateArtwork: (prompt: String, style: String, aspect: String, character: SavedCharacter?, refBitmap: Bitmap?) -> Unit,
    onSaveToGallery: (title: String, prompt: String, enhancedPrompt: String?, style: String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var projectTitle by remember(studio.id) { mutableStateOf("${studio.shortTitle} Concept") }
    var promptText by remember(studio.id, initialPrompt) {
        mutableStateOf(initialPrompt.orEmpty())
    }
    var enhancedPromptText by remember(studio.id) { mutableStateOf<String?>(null) }
    var selectedStyle by remember(studio.id) {
        mutableStateOf(studio.stylePresets.firstOrNull() ?: "Futuristic")
    }
    var selectedAspect by remember { mutableStateOf("1:1 Square") }
    var selectedCharacter by remember { mutableStateOf<SavedCharacter?>(null) }
    var referenceBitmap by remember(studio.id) { mutableStateOf<Bitmap?>(null) }
    var copiedNotice by remember { mutableStateOf(false) }

    val aspectOptions = listOf("1:1 Square", "16:9 Wide", "9:16 Portrait", "4:3 Standard")

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val decoded = BitmapFactory.decodeStream(stream)
                    if (decoded != null) {
                        // Scale down safely under 1280px max edge for fast Gemini payload (<20MB)
                        val maxSide = 1024
                        val scale = minOf(maxSide.toFloat() / decoded.width, maxSide.toFloat() / decoded.height, 1f)
                        referenceBitmap = if (scale < 1f) {
                            Bitmap.createScaledBitmap(
                                decoded,
                                (decoded.width * scale).toInt().coerceAtLeast(1),
                                (decoded.height * scale).toInt().coerceAtLeast(1),
                                true
                            )
                        } else {
                            decoded
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("studio_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = studio.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${studio.category.label} • Studio #${studio.number}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
            }
            NeonPillBadge(text = if (studio.supportsImageGeneration) "Visual + Text" else "Gemini AI")
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Capabilities summary
            NeonCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(studio.description, style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        studio.capabilities.forEach { cap ->
                            NeonPillBadge(text = cap, accentColor = ElectricAzure)
                        }
                    }
                }
            }

            // Project Title
            OutlinedTextField(
                value = projectTitle,
                onValueChange = { projectTitle = it.take(140) },
                label = { Text("Project Title") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonBlue,
                    unfocusedBorderColor = NeonOutline,
                    focusedLabelColor = NeonBlue,
                    unfocusedLabelColor = CoolSlate,
                    focusedTextColor = MaterialTheme.colorScheme.onBackground,
                    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_title_input")
            )

            // Prompt input + AI Prompt Assistant button
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Creative Prompt", style = MaterialTheme.typography.titleSmall)
                    OutlinedButton(
                        onClick = {
                            onEnhancePrompt(promptText, selectedStyle, selectedCharacter) { enhanced, title ->
                                enhancedPromptText = enhanced
                                promptText = enhanced
                                if (title.isNotBlank()) projectTitle = title
                            }
                        },
                        enabled = promptAssistState !is PromptAssistState.Loading,
                        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("ai_enhance_prompt_button")
                    ) {
                        if (promptAssistState is PromptAssistState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = NeonBlue, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Enhancing...", style = MaterialTheme.typography.labelMedium, color = NeonBlue)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Prompt Assistant", style = MaterialTheme.typography.labelMedium, color = NeonBlue)
                        }
                    }
                }

                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it.take(4000) },
                    placeholder = {
                        Text(
                            text = "Try: ${studio.promptHint}",
                            color = CoolSlate.copy(alpha = 0.65f)
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonBlue,
                        unfocusedBorderColor = NeonOutline,
                        cursorColor = NeonBlue,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_prompt_input")
                )

                if (promptAssistState is PromptAssistState.Error) {
                    Text(
                        text = promptAssistState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorCrimson
                    )
                }
            }

            // Style Presets
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Style & Output Preset", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    studio.stylePresets.forEach { preset ->
                        val active = selectedStyle == preset
                        FilterChip(
                            selected = active,
                            onClick = { selectedStyle = preset },
                            label = { Text(preset) },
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
            }

            // Optional Aspect Ratio (for visual studios)
            if (studio.supportsImageGeneration) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Framing Ratio", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        aspectOptions.forEach { ratio ->
                            val active = selectedAspect == ratio
                            FilterChip(
                                selected = active,
                                onClick = { selectedAspect = ratio },
                                label = { Text(ratio) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricAzure,
                                    selectedLabelColor = PureBlack,
                                    containerColor = DeepSlateSurface,
                                    labelColor = CoolSlate
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = active,
                                    borderColor = NeonOutline,
                                    selectedBorderColor = NeonBlue
                                )
                            )
                        }
                    }
                }
            }

            // Optional Reference Character from Character Library
            if (characters.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Character Library Anchor (Optional)", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedCharacter == null,
                            onClick = { selectedCharacter = null },
                            label = { Text("None") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonOutline,
                                selectedLabelColor = MaterialTheme.colorScheme.onBackground,
                                containerColor = DeepSlateSurface,
                                labelColor = CoolSlate
                            )
                        )
                        characters.forEach { charItem ->
                            val active = selectedCharacter?.id == charItem.id
                            FilterChip(
                                selected = active,
                                onClick = { selectedCharacter = charItem },
                                label = { Text(charItem.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonBlue,
                                    selectedLabelColor = PureBlack,
                                    containerColor = DeepSlateSurface,
                                    labelColor = CoolSlate
                                )
                            )
                        }
                    }
                }
            }

            // Optional Reference Photo via Zero-Permission Photo Picker
            if (studio.supportsReferencePhoto) {
                NeonCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (referenceBitmap != null) {
                                Image(
                                    bitmap = referenceBitmap!!.asImageBitmap(),
                                    contentDescription = "Selected Reference Photo",
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoLibrary,
                                    contentDescription = "Reference Photo",
                                    tint = CyberCyan,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (referenceBitmap != null) "Reference Image Attached" else "Reference Image (Optional)",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (referenceBitmap != null) "Used for AI editing or multimodal analysis" else "Pick a photo from your device",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoolSlate
                                )
                            }
                        }
                        if (referenceBitmap != null) {
                            IconButton(onClick = { referenceBitmap = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove reference photo", tint = CoolSlate)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                border = BorderStroke(1.dp, NeonOutline),
                                modifier = Modifier.testTag("pick_reference_photo_button")
                            ) {
                                Text("Pick Photo", color = NeonBlue)
                            }
                        }
                    }
                }
            }

            // Generation Action Buttons
            val isGenerating = genState is StudioGenerationState.Loading || genState is StudioGenerationState.Streaming
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (studio.supportsImageGeneration) {
                    Button(
                        onClick = {
                            val effectivePrompt = promptText.trim().ifBlank { studio.promptHint }
                            if (promptText.isBlank()) promptText = effectivePrompt
                            onGenerateArtwork(effectivePrompt, selectedStyle, selectedAspect, selectedCharacter, referenceBitmap)
                        },
                        enabled = !isGenerating,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("generate_artwork_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonBlue,
                            contentColor = PureBlack
                        )
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Generate Art", fontWeight = FontWeight.Bold)
                    }
                }

                Button(
                    onClick = {
                        val effectivePrompt = promptText.trim().ifBlank { studio.promptHint }
                        if (promptText.isBlank()) promptText = effectivePrompt
                        onGenerateBlueprint(effectivePrompt, selectedStyle, selectedCharacter, referenceBitmap)
                    },
                    enabled = !isGenerating,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("generate_blueprint_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (studio.supportsImageGeneration) DeepBlueGlow else NeonBlue,
                        contentColor = if (studio.supportsImageGeneration) CyberCyan else PureBlack
                    ),
                    border = if (studio.supportsImageGeneration) BorderStroke(1.dp, NeonBlue) else null
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (studio.id == "code_studio") "Generate Code" else "Generate Plan",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Output Area
            when (genState) {
                is StudioGenerationState.Idle -> {
                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Ready to create in ${studio.shortTitle}. Enter a prompt or tap Generate to invoke Gemini AI.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolSlate,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is StudioGenerationState.Loading -> {
                    NeonCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = NeonBlue)
                            Text(
                                text = genState.statusMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CyberCyan
                            )
                        }
                    }
                }
                is StudioGenerationState.Streaming -> {
                    NeonCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = NeonBlue, strokeWidth = 2.dp)
                                Text("Streaming AI Output...", style = MaterialTheme.typography.labelLarge, color = NeonBlue)
                            }
                            if (genState.bitmap != null) {
                                Image(
                                    bitmap = genState.bitmap.asImageBitmap(),
                                    contentDescription = "Generated Visual",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.FillWidth
                                )
                            }
                            Text(
                                text = genState.text,
                                style = if (studio.id == "code_studio") {
                                    MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                } else {
                                    MaterialTheme.typography.bodyMedium
                                },
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                is StudioGenerationState.Success -> {
                    NeonCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NeonPillBadge(
                                    text = if (genState.savedProjectId != null) "SAVED TO GALLERY" else "AI OUTPUT READY",
                                    accentColor = if (genState.savedProjectId != null) SuccessMint else NeonBlue
                                )
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(genState.text))
                                        copiedNotice = true
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (copiedNotice) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy Output",
                                        tint = if (copiedNotice) SuccessMint else CyberCyan
                                    )
                                }
                            }

                            if (genState.bitmap != null) {
                                Image(
                                    bitmap = genState.bitmap.asImageBitmap(),
                                    contentDescription = "Generated Studio Artwork",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, NeonBlue.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                                    contentScale = ContentScale.FillWidth
                                )
                            }

                            if (genState.text.isNotBlank()) {
                                Text(
                                    text = genState.text,
                                    style = if (studio.id == "code_studio") {
                                        MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily)
                                    } else {
                                        MaterialTheme.typography.bodyMedium
                                    },
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Button(
                                onClick = {
                                    onSaveToGallery(
                                        projectTitle.ifBlank { studio.shortTitle },
                                        promptText,
                                        enhancedPromptText,
                                        selectedStyle
                                    )
                                },
                                enabled = genState.savedProjectId == null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("save_to_gallery_button"),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (genState.savedProjectId != null) SuccessMint else NeonBlue,
                                    contentColor = PureBlack
                                )
                            ) {
                                Icon(
                                    imageVector = if (genState.savedProjectId != null) Icons.Rounded.CheckCircle else Icons.Rounded.BookmarkAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (genState.savedProjectId != null) "Saved in Cloud Gallery" else "Save Project to Cloud Gallery",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
                is StudioGenerationState.Error -> {
                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("AI Generation Error", style = MaterialTheme.typography.titleSmall, color = ErrorCrimson)
                            Text(genState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
