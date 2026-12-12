package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AiStudioSpec
import com.example.data.StudioCatalog
import com.example.data.StudioCategory
import com.example.data.UserProfile
import com.example.ui.components.NeonCard
import com.example.ui.components.NeonPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudioGridCard
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepBlueGlow
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonOutline
import com.example.ui.theme.PureBlack

@Composable
fun HomeDashboardScreen(
    profile: UserProfile?,
    unreadNotificationCount: Int,
    projectCount: Int,
    onOpenStudio: (AiStudioSpec, String?) -> Unit,
    onOpenCreateTab: () -> Unit,
    onOpenCharacters: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSecurityCenter: () -> Unit,
    onOpenAcademy: () -> Unit,
    contentPadding: PaddingValues
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(StudioCategory.ALL) }

    val filteredStudios = remember(searchQuery, selectedCategory) {
        StudioCatalog.allStudios.filter { studio ->
            val matchesCategory = selectedCategory == StudioCategory.ALL || studio.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isBlank() ||
                studio.title.lowercase().contains(q) ||
                studio.description.lowercase().contains(q) ||
                studio.capabilities.any { it.lowercase().contains(q) }
            matchesCategory && matchesQuery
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
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header matching Section 5 Dashboard design
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_rs_launcher_icon),
                        contentDescription = "RS Editor Emblem",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.dp, NeonBlue.copy(alpha = 0.6f), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "RS EDITOR",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                            NeonPillBadge(text = profile?.tierEnum?.displayName ?: "Free")
                        }
                        Text(
                            text = if (profile != null && profile.displayName.isNotBlank()) {
                                "Welcome to your creative space, ${profile.displayName.substringBefore(" ")}"
                            } else {
                                "Welcome to your creative space"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CoolSlate
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onOpenSecurityCenter,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(DeepSlateSurface)
                            .border(1.dp, NeonOutline, CircleShape)
                            .testTag("home_security_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Security Center",
                            tint = CyberCyan
                        )
                    }
                    Box {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(DeepSlateSurface)
                                .border(1.dp, NeonOutline, CircleShape)
                                .testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = NeonBlue
                            )
                        }
                        if (unreadNotificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(NeonBlue)
                            )
                        }
                    }
                }
            }
        }

        // Search tools or describe your idea
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search tools or describe your idea...",
                            color = CoolSlate.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", tint = NeonBlue)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = CoolSlate)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonBlue,
                        unfocusedBorderColor = NeonOutline,
                        focusedContainerColor = DeepSlateSurface,
                        unfocusedContainerColor = DeepSlateSurface,
                        focusedTextColor = MaterialTheme.colorScheme.onBackground,
                        unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                        cursorColor = NeonBlue
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input")
                )

                if (searchQuery.trim().length >= 3) {
                    Surface(
                        onClick = {
                            onOpenStudio(StudioCatalog.findById("image_generator"), searchQuery.trim())
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = DeepBlueGlow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, NeonBlue.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .testTag("quick_launch_idea_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NeonBlue)
                                Text(
                                    text = "Create with idea: \"${searchQuery.trim()}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CyberCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Studio",
                                tint = NeonBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hero Studio Showcase Banner
        item {
            NeonCard(
                highlighted = true,
                onClick = onOpenCreateTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_studio_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_studio),
                        contentDescription = "RS Editor Creative Platform",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        PureBlack.copy(alpha = 0.92f),
                                        PureBlack.copy(alpha = 0.55f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        NeonPillBadge(text = "ALL-IN-ONE AI STUDIO")
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Imagine It. Create It.",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "23 AI Studios • $projectCount saved projects",
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan
                            )
                        }
                    }
                }
            }
        }

        // Featured AI Studios (Section 5: Image Generator, Video Studio, Photo Editor, Cartoon Maker, 3D Design, Code Studio)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Explore AI Studios",
                    subtitle = "Core flagship workflows",
                    trailingActionText = "All 23",
                    onTrailingClick = onOpenCreateTab
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(StudioCatalog.featuredStudios, key = { it.id }) { studio ->
                        NeonCard(
                            highlighted = true,
                            onClick = { onOpenStudio(studio, null) },
                            modifier = Modifier
                                .width(158.dp)
                                .testTag("featured_studio_${studio.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(DeepBlueGlow)
                                        .border(1.dp, NeonBlue.copy(alpha = 0.5f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = studio.icon,
                                        contentDescription = studio.shortTitle,
                                        tint = NeonBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = studio.shortTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = studio.capabilities.firstOrNull().orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoolSlate
                                )
                            }
                        }
                    }
                }
            }
        }

        // Platform Tools Row (Character Library + Learning Academy + Inspiration Showcase)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeonCard(
                    onClick = onOpenCharacters,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_characters_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Group, contentDescription = "Character Library", tint = CyberCyan)
                        Text("Character Library", style = MaterialTheme.typography.titleSmall)
                        Text("Reusable AI characters", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                    }
                }
                NeonCard(
                    onClick = onOpenAcademy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_academy_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.School, contentDescription = "Learning Academy", tint = NeonBlue)
                        Text("Learning Academy", style = MaterialTheme.typography.titleSmall)
                        Text("Guides & pro workflows", style = MaterialTheme.typography.bodySmall, color = CoolSlate)
                    }
                }
            }
        }

        // Visual Inspiration Feed Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Studio Inspiration",
                    subtitle = "Tap any showcase to remix in its studio"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InspirationShowcaseCard(
                        imageRes = R.drawable.img_showcase_cyber,
                        title = "3D Cyber Visor",
                        studioName = "3D Design",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onOpenStudio(
                                StudioCatalog.findById("3d_design"),
                                "Sleek matte black robotic visor with holographic cyan prism sculpture, octane 3D render"
                            )
                        }
                    )
                    InspirationShowcaseCard(
                        imageRes = R.drawable.img_showcase_arch,
                        title = "Neon Glass Villa",
                        studioName = "Architecture",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onOpenStudio(
                                StudioCatalog.findById("architecture_studio"),
                                "Modern glass pavilion at midnight with electric neon blue architectural edge lighting"
                            )
                        }
                    )
                }
            }
        }

        // Category Filter Chips + Complete 23 AI Studios Catalog
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "All 23 AI Studios",
                    subtitle = "${filteredStudios.size} studios ready"
                )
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

        val rows = filteredStudios.chunked(2)
        items(rows, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StudioGridCard(
                    studio = pair[0],
                    onClick = { onOpenStudio(pair[0], null) },
                    modifier = Modifier.weight(1f)
                )
                if (pair.size > 1) {
                    StudioGridCard(
                        studio = pair[1],
                        onClick = { onOpenStudio(pair[1], null) },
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
private fun InspirationShowcaseCard(
    imageRes: Int,
    title: String,
    studioName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NeonCard(
        modifier = modifier,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(124.dp)
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, PureBlack.copy(alpha = 0.88f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            ) {
                Text(studioName, style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
