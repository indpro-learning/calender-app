package com.indpro.calendarapp.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.indpro.calendarapp.domain.model.BackgroundSettings
import com.indpro.calendarapp.domain.model.BackgroundType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "background_settings")

@Singleton
class BackgroundPreferences @Inject constructor(
    private val context: Context
) {
    private val BACKGROUND_TYPE = stringPreferencesKey("background_type")
    private val SOLID_COLOR_INDEX = intPreferencesKey("solid_color_index")
    private val IMAGE_URI = stringPreferencesKey("image_uri")

    val backgroundSettings: Flow<BackgroundSettings> = context.dataStore.data.map { preferences ->
        BackgroundSettings(
            type = preferences[BACKGROUND_TYPE]?.let { BackgroundType.valueOf(it) } ?: BackgroundType.SOLID,
            solidColorIndex = preferences[SOLID_COLOR_INDEX] ?: 0,
            imageUri = preferences[IMAGE_URI]
        )
    }

    suspend fun updateBackgroundType(type: BackgroundType) {
        context.dataStore.edit { preferences ->
            preferences[BACKGROUND_TYPE] = type.name
        }
    }

    suspend fun updateSolidColorIndex(index: Int) {
        context.dataStore.edit { preferences ->
            preferences[SOLID_COLOR_INDEX] = index
        }
    }

    suspend fun updateImageUri(uri: String) {
        context.dataStore.edit { preferences ->
            preferences[IMAGE_URI] = uri
        }
    }
}
