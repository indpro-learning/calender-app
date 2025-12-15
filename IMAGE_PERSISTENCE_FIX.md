# Image Background Persistence Fix

## Problem Statement
After selecting an image background and restarting the app, the fallback theme was always used instead of the saved image background. This was because content URIs (from the image picker) are temporary and lose permissions when the app restarts.

## Root Cause
- **Content URIs expire**: When you pick an image via `ActivityResultContracts.GetContent()`, the system grants temporary read access via `content://` URIs
- **Permission loss on restart**: The app restart invalidates the permission context, making the stored URI unusable
- **Theme cascade fallback**: Since the image URI couldn't be loaded, the app correctly fell back to the solid theme (as intended by the cascade)

## Solution Implemented

### 1. **Copy Images to Persistent Storage**
Updated `SettingsViewModel.updateImageUri()` to:
- Copy the picked image from its source (content URI) to the app's internal files directory (`/data/data/com.indpro.calendarapp/files/backgrounds/`)
- Store the **local file path** instead of the temporary content URI
- This path persists across app restarts and doesn't require permissions

```kotlin
fun updateImageUri(uri: String) {
    viewModelScope.launch {
        try {
            withContext(Dispatchers.IO) {
                val sourceUri = Uri.parse(uri)
                val inputStream = appContext.contentResolver.openInputStream(sourceUri)
                
                if (inputStream != null) {
                    // Save to app's files directory with a fixed name
                    val bgDir = File(appContext.filesDir, "backgrounds")
                    bgDir.mkdirs()
                    val destFile = File(bgDir, "background_image.jpg")
                    
                    // Copy file contents
                    destFile.outputStream().use { output ->
                        inputStream.copyTo(output)
                    }
                    inputStream.close()
                    
                    // Store the local file URI (will persist across restarts)
                    backgroundPreferences.updateImageUri(destFile.absolutePath)
                }
            }
        } catch (e: Exception) {
            // If copy fails, fall back to solid color
            updateBackgroundType(BackgroundType.SOLID)
        }
    }
}
```

### 2. **Enhanced Image Loading Logic**
Updated `DynamicTheme.rememberDynamicThemeFromImage()` to handle both:
- **File paths** (`/path/to/file`): Loaded directly via `BitmapFactory.decodeFile()`
- **Content URIs** (`content://`): Loaded via ContentResolver (for backward compatibility)

```kotlin
val bitmap = when {
    // File URI (persistent local file stored in app directory)
    imageUri.startsWith("/") || imageUri.startsWith("file://") -> {
        val filePath = if (imageUri.startsWith("file://")) {
            imageUri.removePrefix("file://")
        } else {
            imageUri
        }
        val file = File(filePath)
        if (file.exists()) {
            BitmapFactory.decodeFile(filePath)
        } else {
            null
        }
    }
    // Content URI (temporary access, may fail on app restart)
    else -> {
        try {
            val uri = Uri.parse(imageUri)
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            bitmap
        } catch (e: Exception) {
            null
        }
    }
}
```

### 3. **Updated Image Rendering**
Updated `AppBackground.kt` to convert file paths to URIs when needed:

```kotlin
val imageSource = if (backgroundSettings.imageUri.startsWith("/")) {
    Uri.fromFile(File(backgroundSettings.imageUri))
} else {
    backgroundSettings.imageUri
}

Image(
    painter = rememberAsyncImagePainter(imageSource),
    ...
)
```

## Theme Cascade Priority (Unchanged)
The app still maintains proper cascade priority:
1. **IMAGE** - If type is IMAGE and imageUri exists and can be loaded
2. **SOLID** - Falls back to the selected solid color background
3. **FALLBACK** - If no background settings or solid color fails

## Benefits
✅ Image backgrounds now persist across app restarts  
✅ No permission issues with stored images  
✅ Backward compatible (still handles content URIs if needed)  
✅ Proper error handling (cascades to solid/fallback if image fails)  
✅ Images stored securely in app's private directory  

## Testing Steps
1. Launch the app
2. Go to Settings
3. Select an image from gallery
4. Confirm the image background displays with correct theme colors
5. Close and reopen the app
6. Verify the image background and theme colors are still present

## Files Modified
- `SettingsViewModel.kt` - Copy image to persistent storage
- `DynamicTheme.kt` - Handle both file paths and content URIs
- `AppBackground.kt` - Convert file paths to URIs for rendering
