package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AiStudioSpec
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepBlueGlow
import com.example.ui.theme.DeepSlateSurface
import com.example.ui.theme.ElectricAzure
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonOutline
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureBlack

enum class MainTab(val label: String) {
    HOME("Home"),
    CREATE("Create"),
    GALLERY("Gallery"),
    PROFILE("Profile")
}

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    cornerRadius: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = if (highlighted) {
        Brush.linearGradient(listOf(NeonBlue, ElectricAzure))
    } else {
        Brush.linearGradient(listOf(NeonOutline, NeonOutline.copy(alpha = 0.45f)))
    }
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .clip(shape)
            .border(width = if (highlighted) 1.25.dp else 1.dp, brush = borderBrush, shape = shape)
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = if (highlighted) CarbonCard else DeepSlateSurface,
        tonalElevation = 0.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailingActionText: String? = null,
    onTrailingClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = CoolSlate
                )
            }
        }
        if (trailingActionText != null && onTrailingClick != null) {
            Text(
                text = trailingActionText,
                style = MaterialTheme.typography.labelLarge,
                color = NeonBlue,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onTrailingClick)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun NeonPillBadge(
    text: String,
    accentColor: Color = NeonBlue,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(accentColor.copy(alpha = 0.14f))
            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun StudioGridCard(
    studio: AiStudioSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    NeonCard(
        modifier = modifier.testTag("studio_card_${studio.id}"),
        highlighted = studio.isFeatured,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(DeepBlueGlow, ElectricAzure.copy(alpha = 0.25f))
                            )
                        )
                        .border(1.dp, NeonBlue.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = studio.icon,
                        contentDescription = studio.title,
                        tint = CyberCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = String.format("%02d", studio.number),
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonBlue.copy(alpha = 0.75f)
                )
            }
            Text(
                text = studio.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = studio.description,
                style = MaterialTheme.typography.bodySmall,
                color = CoolSlate,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeonPillBadge(
                    text = if (studio.supportsImageGeneration) "AI Visual" else "AI Studio",
                    accentColor = if (studio.supportsImageGeneration) NeonBlue else CyberCyan
                )
            }
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    NeonCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(DeepBlueGlow)
                    .border(1.dp, NeonBlue.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = NeonBlue,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = CoolSlate
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp),
                    color = NeonBlue,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = PureBlack,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RsBottomNavigationBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onCentralCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(NeonOutline.copy(alpha = 0.4f), NeonBlue.copy(alpha = 0.5f), NeonOutline.copy(alpha = 0.4f))
                ),
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
            ),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = ObsidianVoid.copy(alpha = 0.98f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RsNavItem(
                label = MainTab.HOME.label,
                selected = selectedTab == MainTab.HOME,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "nav_home",
                onClick = { onSelectTab(MainTab.HOME) }
            )
            RsNavItem(
                label = MainTab.CREATE.label,
                selected = selectedTab == MainTab.CREATE,
                selectedIcon = Icons.Filled.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome,
                testTag = "nav_create",
                onClick = { onSelectTab(MainTab.CREATE) }
            )
            // Central CREATE glowing neon button from Section 5
            Box(
                modifier = Modifier
                    .offset(y = (-4).dp)
                    .size(54.dp)
                    .shadow(14.dp, CircleShape, spotColor = NeonBlue, ambientColor = ElectricAzure)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(NeonBlue, ElectricAzure))
                    )
                    .border(1.5.dp, CyberCyan, CircleShape)
                    .clickable(onClick = onCentralCreateClick)
                    .testTag("central_create_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Create New AI Project",
                    tint = PureBlack,
                    modifier = Modifier.size(28.dp)
                )
            }
            RsNavItem(
                label = MainTab.GALLERY.label,
                selected = selectedTab == MainTab.GALLERY,
                selectedIcon = Icons.Filled.Collections,
                unselectedIcon = Icons.Outlined.Collections,
                testTag = "nav_gallery",
                onClick = { onSelectTab(MainTab.GALLERY) }
            )
            RsNavItem(
                label = MainTab.PROFILE.label,
                selected = selectedTab == MainTab.PROFILE,
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_profile",
                onClick = { onSelectTab(MainTab.PROFILE) }
            )
        }
    }
}

@Composable
private fun RsNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val tint by animateColorAsState(
        targetValue = if (selected) NeonBlue else CoolSlate,
        label = "navTint"
    )
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
