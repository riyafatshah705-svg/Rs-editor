package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.ui.graphics.vector.ImageVector

enum class StudioCategory(val label: String) {
    ALL("All Studios"),
    VISUAL("Visual & Photo"),
    VIDEO_AUDIO("Video & Audio"),
    BRAND_DESIGN("Brand & Design"),
    WORLDS_3D("3D & Worlds"),
    CODE_BUILD("Code & Apps")
}

data class AiStudioSpec(
    val number: Int,
    val id: String,
    val title: String,
    val shortTitle: String,
    val category: StudioCategory,
    val description: String,
    val capabilities: List<String>,
    val supportsImageGeneration: Boolean,
    val supportsReferencePhoto: Boolean,
    val isFeatured: Boolean = false,
    val promptHint: String,
    val stylePresets: List<String>,
    val icon: ImageVector
)

object StudioCatalog {
    val allStudios: List<AiStudioSpec> = listOf(
        AiStudioSpec(
            number = 1,
            id = "image_generator",
            title = "AI Image Generator",
            shortTitle = "Image Generator",
            category = StudioCategory.VISUAL,
            description = "Text-to-image, photo references, realistic art, anime, 3D, cartoon, fantasy & cinematic scenes.",
            capabilities = listOf("Text-to-Image", "Photo Reference", "Style Presets"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            isFeatured = true,
            promptHint = "A neon-lit cybernetic studio overlooking Tokyo at midnight, rain reflections, cinematic 8k",
            stylePresets = listOf("Cinematic", "Realistic", "Anime", "3D Render", "Fantasy", "Cartoon"),
            icon = Icons.Rounded.Image
        ),
        AiStudioSpec(
            number = 2,
            id = "photo_editor",
            title = "AI Photo Editor",
            shortTitle = "Photo Editor",
            category = StudioCategory.VISUAL,
            description = "Background removal, object cleanup, enhancement, lighting & color correction.",
            capabilities = listOf("Relight & Grade", "Object Removal", "Pro Retouch"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            isFeatured = true,
            promptHint = "Relight portrait with electric neon blue rim light and deepen obsidian shadows",
            stylePresets = listOf("Studio Glow", "Neon Rim", "Film Matte", "HDR Crisp", "Clean Cutout"),
            icon = Icons.Rounded.AutoFixHigh
        ),
        AiStudioSpec(
            number = 3,
            id = "cartoon_maker",
            title = "AI Cartoon Maker",
            shortTitle = "Cartoon Maker",
            category = StudioCategory.VISUAL,
            description = "Consistent characters, animated scenes, dialogue scripts, story generation & concepts.",
            capabilities = listOf("Character Art", "Dialogue Script", "Scene Plan"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            isFeatured = true,
            promptHint = "A curious young inventor with glowing blue goggles testing a hovering drone in a workshop",
            stylePresets = listOf("Pixar 3D", "2D Cel", "Saturday Cartoon", "Watercolor", "Chibi"),
            icon = Icons.Rounded.Brush
        ),
        AiStudioSpec(
            number = 4,
            id = "video_studio",
            title = "AI Video Studio",
            shortTitle = "Video Studio",
            category = StudioCategory.VIDEO_AUDIO,
            description = "Text-to-video storyboards, camera movements, transitions, pacing & voiceover scripts.",
            capabilities = listOf("Shot List", "Camera Moves", "Voiceover"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            isFeatured = true,
            promptHint = "30-second futuristic product launch trailer with fast orbital drone camera moves",
            stylePresets = listOf("Cinematic Trailer", "Reels/Shorts", "Sci-Fi Ad", "Documentary"),
            icon = Icons.Rounded.MovieCreation
        ),
        AiStudioSpec(
            number = 5,
            id = "voice_studio",
            title = "AI Voice Studio",
            shortTitle = "Voice Studio",
            category = StudioCategory.VIDEO_AUDIO,
            description = "Narration, character voices, dialogue direction, accents, emotions & multilingual scripts.",
            capabilities = listOf("Voice Direction", "Multilingual", "Emotion Cues"),
            supportsImageGeneration = false,
            supportsReferencePhoto = false,
            promptHint = "Dramatic sci-fi trailer narration introducing an AI creative universe in English and Spanish",
            stylePresets = listOf("Epic Narrator", "Warm Host", "Cyber AI", "Anime Hero", "Calm Guide"),
            icon = Icons.Rounded.GraphicEq
        ),
        AiStudioSpec(
            number = 6,
            id = "music_studio",
            title = "AI Music Studio",
            shortTitle = "Music Studio",
            category = StudioCategory.VIDEO_AUDIO,
            description = "Original background music blueprints, BPM, instrumentation, SFX cues & soundtrack structure.",
            capabilities = listOf("BPM & Key", "Synth Layers", "SFX Cues"),
            supportsImageGeneration = false,
            supportsReferencePhoto = false,
            promptHint = "Dark synthwave cyberpunk background track at 118 BPM with deep sub-bass and neon arpeggios",
            stylePresets = listOf("Synthwave", "Lo-Fi Chill", "Orchestral Epic", "Cyber Trap", "Ambient"),
            icon = Icons.Rounded.MusicNote
        ),
        AiStudioSpec(
            number = 7,
            id = "templates_library",
            title = "AI Templates Library",
            shortTitle = "Templates",
            category = StudioCategory.BRAND_DESIGN,
            description = "YouTube thumbnails, social posts, banners, posters & ready-to-customize layouts.",
            capabilities = listOf("Social Kits", "Posters", "Banners"),
            supportsImageGeneration = true,
            supportsReferencePhoto = false,
            promptHint = "Modern dark-tech announcement poster template for an AI design livestream",
            stylePresets = listOf("YouTube Banner", "Instagram Story", "Event Poster", "Launch Card"),
            icon = Icons.Rounded.DashboardCustomize
        ),
        AiStudioSpec(
            number = 8,
            id = "thumbnail_studio",
            title = "AI Thumbnail Studio",
            shortTitle = "Thumbnails",
            category = StudioCategory.BRAND_DESIGN,
            description = "High-CTR YouTube thumbnails, bold hooks, background art & lighting variations.",
            capabilities = listOf("CTR Hooks", "Background Art", "3 Variations"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            promptHint = "Eye-catching tech review thumbnail showing a glowing futuristic tablet on a dark desk",
            stylePresets = listOf("Creator Bold", "Tech Glow", "Mystery Dark", "Minimal Pro"),
            icon = Icons.Rounded.Layers
        ),
        AiStudioSpec(
            number = 9,
            id = "brand_logo_studio",
            title = "AI Brand & Logo Studio",
            shortTitle = "Brand & Logo",
            category = StudioCategory.BRAND_DESIGN,
            description = "Minimalist logos, business cards, color systems, typography & social brand kits.",
            capabilities = listOf("Logo Concept", "Brand Palette", "Typography"),
            supportsImageGeneration = true,
            supportsReferencePhoto = false,
            promptHint = "Sleek geometric monogram logo for a futuristic cloud robotics startup called NovaCore",
            stylePresets = listOf("Minimal Vector", "Neon Emblem", "Luxury Serif", "Tech Monogram"),
            icon = Icons.Rounded.AutoAwesome
        ),
        AiStudioSpec(
            number = 10,
            id = "avatar_studio",
            title = "AI Avatar Studio",
            shortTitle = "Avatar Studio",
            category = StudioCategory.VISUAL,
            description = "Professional creator portraits, cartoon avatars, anime personas & profile emblems.",
            capabilities = listOf("Pro Portrait", "Anime Persona", "3D Avatar"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            promptHint = "Futuristic creator avatar wearing a matte black jacket with subtle electric blue rim lighting",
            stylePresets = listOf("Studio Headshot", "Cyber Anime", "3D Stylized", "Vector Badge"),
            icon = Icons.Rounded.AccountCircle
        ),
        AiStudioSpec(
            number = 11,
            id = "background_studio",
            title = "AI Background Studio",
            shortTitle = "Backgrounds",
            category = StudioCategory.VISUAL,
            description = "Custom studio backdrops, scene replacement, depth lighting & clean subject isolation.",
            capabilities = listOf("Scene Swap", "Studio Backdrop", "Depth Blur"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            promptHint = "Replace background with a sleek obsidian photography cyclorama and soft cyan neon floor glow",
            stylePresets = listOf("Obsidian Studio", "Neon Alley", "Minimal Loft", "Abstract Glow"),
            icon = Icons.Rounded.Wallpaper
        ),
        AiStudioSpec(
            number = 12,
            id = "photo_restoration",
            title = "AI Photo Restoration Studio",
            shortTitle = "Restoration",
            category = StudioCategory.VISUAL,
            description = "Old-photo restoration, natural colorization, scratch cleanup & sharpness enhancement.",
            capabilities = listOf("Colorize", "De-noise", "Sharpen Detail"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            promptHint = "Restore faded vintage portrait, remove creases, sharpen facial detail and add natural balanced color",
            stylePresets = listOf("True Restore", "Natural Colorize", "Crisp Remaster", "Archival B&W"),
            icon = Icons.Rounded.FaceRetouchingNatural
        ),
        AiStudioSpec(
            number = 13,
            id = "product_photography",
            title = "AI Product Photography",
            shortTitle = "Product Photo",
            category = StudioCategory.BRAND_DESIGN,
            description = "Commercial product staging, studio shadows, reflective surfaces & ad visuals.",
            capabilities = listOf("Ad Staging", "Soft Shadows", "E-Commerce"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            promptHint = "Luxury wireless headphones floating above dark volcanic basalt stone with crisp neon blue reflections",
            stylePresets = listOf("Obsidian Luxury", "Minimal White", "Neon Tech", "Nature Organic"),
            icon = Icons.Rounded.PhotoCamera
        ),
        AiStudioSpec(
            number = 14,
            id = "fashion_studio",
            title = "AI Fashion Studio",
            shortTitle = "Fashion Studio",
            category = StudioCategory.BRAND_DESIGN,
            description = "Outfit visualization, fabric colorways, editorial moodboards & lookbook concepts.",
            capabilities = listOf("Lookbook", "Colorways", "Moodboard"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            promptHint = "Tailored techwear trench coat in matte charcoal with subtle reflective cobalt seams, editorial shot",
            stylePresets = listOf("Editorial Dark", "Streetwear", "Haute Couture", "Minimalist"),
            icon = Icons.Rounded.Checkroom
        ),
        AiStudioSpec(
            number = 15,
            id = "3d_design",
            title = "AI 3D Design Studio",
            shortTitle = "3D Design",
            category = StudioCategory.WORLDS_3D,
            description = "3D characters, objects, PBR materials, environment lighting & turntable concepts.",
            capabilities = listOf("3D Concept", "PBR Shaders", "Lighting Rig"),
            supportsImageGeneration = true,
            supportsReferencePhoto = false,
            isFeatured = true,
            promptHint = "Isometric futuristic glass drone dock with brushed titanium panels and glowing azure energy core",
            stylePresets = listOf("Octane 3D", "Clay Sculpt", "Isometric", "Hard Surface"),
            icon = Icons.Rounded.ViewInAr
        ),
        AiStudioSpec(
            number = 16,
            id = "gaming_design",
            title = "AI Gaming Design Studio",
            shortTitle = "Gaming Design",
            category = StudioCategory.WORLDS_3D,
            description = "Esports team logos, character skins, streaming overlays & tournament posters.",
            capabilities = listOf("Esports Logos", "Hero Skins", "Stream Overlay"),
            supportsImageGeneration = true,
            supportsReferencePhoto = false,
            promptHint = "Fierce cyber-wolf esports emblem in obsidian black and glowing electric neon blue",
            stylePresets = listOf("Esports Badge", "HUD Overlay", "Skin Concept", "Key Art"),
            icon = Icons.Rounded.SportsEsports
        ),
        AiStudioSpec(
            number = 17,
            id = "education_studio",
            title = "AI Education Studio",
            shortTitle = "Education",
            category = StudioCategory.BRAND_DESIGN,
            description = "Structured lesson slides, diagram plans, worksheets & visual infographic concepts.",
            capabilities = listOf("Slide Outline", "Infographic", "Worksheet"),
            supportsImageGeneration = true,
            supportsReferencePhoto = false,
            promptHint = "Clear visual infographic explaining how neural networks learn using dark-mode neon blue diagrams",
            stylePresets = listOf("Infographic", "Slide Deck", "Study Sheet", "Diagram"),
            icon = Icons.Rounded.School
        ),
        AiStudioSpec(
            number = 18,
            id = "real_estate_studio",
            title = "AI Real Estate Studio",
            shortTitle = "Real Estate",
            category = StudioCategory.WORLDS_3D,
            description = "Virtual room staging, interior makeovers, twilight exteriors & listing copy.",
            capabilities = listOf("Virtual Staging", "Makeover", "Listing Copy"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            promptHint = "Minimalist penthouse living room makeover with smoked oak, black marble, and recessed blue ambient light",
            stylePresets = listOf("Modern Luxury", "Scandinavian", "Twilight Exterior", "Loft Industrial"),
            icon = Icons.Rounded.HomeWork
        ),
        AiStudioSpec(
            number = 19,
            id = "architecture_studio",
            title = "AI Architecture Studio",
            shortTitle = "Architecture",
            category = StudioCategory.WORLDS_3D,
            description = "House concepts, 3D buildings, floor-plan zoning, landscaping & presentation briefs.",
            capabilities = listOf("3D Massing", "Floor Plan", "Landscape"),
            supportsImageGeneration = true,
            supportsReferencePhoto = true,
            promptHint = "Cantilevered glass and black steel cliffside residence overlooking calm ocean at dusk",
            stylePresets = listOf("Brutalist Glass", "Biophilic", "Concept Sketch", "Night Render"),
            icon = Icons.Rounded.Apartment
        ),
        AiStudioSpec(
            number = 20,
            id = "comic_manga",
            title = "AI Comic & Manga Studio",
            shortTitle = "Comic & Manga",
            category = StudioCategory.VISUAL,
            description = "Comic scripts, manga page breakdowns, speech bubbles & dynamic panel artwork.",
            capabilities = listOf("Panel Script", "Speech Bubbles", "Cover Art"),
            supportsImageGeneration = true,
            supportsReferencePhoto = false,
            promptHint = "4-panel sci-fi manga page where a hacker activates a neon holographic shield on a rainy rooftop",
            stylePresets = listOf("Cyber Manga", "Western Comic", "Noir Ink", "Webtoon"),
            icon = Icons.Rounded.AutoStories
        ),
        AiStudioSpec(
            number = 21,
            id = "game_creation",
            title = "AI Game Creation Studio",
            shortTitle = "Game Creation",
            category = StudioCategory.WORLDS_3D,
            description = "Game mechanics, level design docs, character/environment art & starter logic.",
            capabilities = listOf("GDD Blueprint", "World Art", "Loop Logic"),
            supportsImageGeneration = true,
            supportsReferencePhoto = false,
            promptHint = "2.5D neon metroidvania platformer prototype with gravity dash mechanics and cybernetic ruins",
            stylePresets = listOf("Cyber RPG", "Indie Pixel", "Sci-Fi Shooter", "Puzzle Platformer"),
            icon = Icons.Rounded.VideogameAsset
        ),
        AiStudioSpec(
            number = 22,
            id = "web_app_design",
            title = "AI Website & App Design",
            shortTitle = "Web & App UI",
            category = StudioCategory.CODE_BUILD,
            description = "Mobile screens, SaaS dashboards, design tokens, wireframes & UI mockups.",
            capabilities = listOf("UI Screen", "Design System", "User Flow"),
            supportsImageGeneration = true,
            supportsReferencePhoto = false,
            promptHint = "Sleek dark-mode analytics dashboard UI for an AI creative studio with neon blue telemetry charts",
            stylePresets = listOf("Mobile App", "SaaS Web", "Design System", "Landing Page"),
            icon = Icons.Rounded.Devices
        ),
        AiStudioSpec(
            number = 23,
            id = "code_studio",
            title = "AI Code Studio",
            shortTitle = "Code Studio",
            category = StudioCategory.CODE_BUILD,
            description = "Code generation, debugging, architecture explanations & production-ready snippets.",
            capabilities = listOf("Code Gen", "Debug & Fix", "Architecture"),
            supportsImageGeneration = false,
            supportsReferencePhoto = false,
            isFeatured = true,
            promptHint = "Write a clean Jetpack Compose animated neon glowing button component with accessibility support",
            stylePresets = listOf("Kotlin / Compose", "TypeScript / React", "Python / FastAPI", "Dart / Flutter"),
            icon = Icons.Rounded.Code
        )
    )

    val featuredStudios: List<AiStudioSpec> = allStudios.filter { it.isFeatured }

    fun findById(id: String): AiStudioSpec =
        allStudios.firstOrNull { it.id == id } ?: allStudios.first()
}
