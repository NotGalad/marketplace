# Cursed Fate Marketplace

A Minecraft Forge 1.20.1 mod that provides a marketplace UI for browsing, downloading, and updating Cursed Fate (JJK mod) addons.

## Features

- **In-Game Marketplace UI**: Opens automatically when Minecraft launches, showing all available Cursed Fate addons
- **Easy Addon Management**: Install or update addons with a single click
- **CurseForge Integration**: Automatically fetches addon information including thumbnails, descriptions, download counts, and more from CurseForge API
- **GitHub Registry**: Addons are registered via a simple JSON file hosted on GitHub
- **Smart Install/Update Detection**: Shows "Install" button for new addons and "Update" button for installed ones that have newer versions

## Project Structure

```
cursedfate-marketplace/
├── build.gradle                 # Gradle build configuration
├── settings.gradle              # Gradle settings
├── addons.json                  # Example addon registry (for reference)
└── src/main/
    ├── java/com/cursedfate/marketplace/
    │   ├── CursedFateMarketplace.java    # Main mod class
    │   ├── api/
    │   │   └── CurseForgeAPI.java        # CurseForge API integration
    │   ├── data/
    │   │   ├── AddonEntry.java           # Addon data model
    │   │   └── AddonRegistry.java        # Registry data model
    │   └── gui/
    │       └── MarketplaceScreen.java    # Main marketplace UI
    └── resources/
        ├── META-INF/
        │   └── mods.toml                 # Mod metadata
        ├── assets/cursedfate_marketplace/lang/
        │   └── en_us.json                # Language file
        └── addons.json                   # Embedded addon registry
```

## How to Register an Addon

To add your addon to the marketplace:

1. **Create/Fork the Registry Repository**: Host your `addons.json` on GitHub
2. **Add Your Addon Entry**: Add a new entry to the JSON file with your CurseForge project ID

Example addon entry:
```json
{
  "id": "my-addon",
  "name": "My JJK Addon",
  "author": "YourName",
  "description": "A short description shown in the marketplace.",
  "curseforgeProjectId": 1498135,
  "curseforgeSlug": "my-jjk-addon",
  "thumbnailUrl": "https://media.forgecdn.net/avatars/thumbnails/...",
  "latestVersion": "1.5.5",
  "updatedDate": "2024-06-15",
  "downloadCount": 1234,
  "downloadUrl": "https://direct-download-url.com/file.jar",
  "fileName": "my-addon-1.5.5.jar",
  "fileSize": "1.2 MB"
}
```

### Required Fields

- `id`: Unique identifier for your addon
- `name`: Display name
- `author`: Author/creator name
- `description`: Short description
- `curseforgeProjectId`: Your CurseForge project ID (for auto-fetching data)
- `downloadUrl`: Direct download link to the .jar file
- `fileName`: The filename that will be saved to the mods directory

### Optional Fields

- `curseforgeSlug`: CurseForge project slug
- `thumbnailUrl`: Thumbnail image URL
- `latestVersion`: Version string
- `updatedDate`: Last update date (YYYY-MM-DD)
- `downloadCount`: Number of downloads
- `fileSize`: File size string (e.g., "1.2 MB")

## CurseForge API Integration

The mod can automatically fetch addon information from the CurseForge API using the `curseforgeProjectId`. This includes:

- Thumbnail images
- Full description
- Download count
- Latest version info
- File details

**Note**: To use the full CurseForge API, you need to obtain an API key from [CurseForge Console](https://console.curseforge.com/). You can configure this in the `CurseForgeAPI.java` file.

## Building the Mod

1. Ensure you have Java 17 installed
2. Run `gradlew build` in the project directory
3. Find the compiled mod JAR in `build/libs/`

## Installation

1. Install Minecraft Forge 1.20.1
2. Place the mod JAR in your `.minecraft/mods` folder
3. Launch Minecraft - the marketplace will open automatically

## Configuration

Edit `MarketplaceScreen.java` to change the registry URL:
```java
private static final String REGISTRY_URL = "https://raw.githubusercontent.com/yourusername/cursed-fate-addons/main/addons.json";
```

## Dependencies

- Minecraft Forge 1.20.1
- Gson (included with Minecraft)

## License

MIT License

## Credits

- Built for the Cursed Fate (JJK) mod community
- Uses CurseForge API for addon metadata
