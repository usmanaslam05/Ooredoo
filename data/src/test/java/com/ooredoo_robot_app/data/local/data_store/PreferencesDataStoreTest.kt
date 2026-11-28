package com.ooredoo_robot_app.data.local.data_store

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PreferencesDataStoreTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun setGetRemoveAndClearPreferences() = runBlocking {
        val dataStore = PreferencesDataStore(
            PreferenceDataStoreFactory.create(
                produceFile = { File(temporaryFolder.root, "test.preferences_pb") },
            ),
        )
        val key = stringPreferencesKey("test_key")

        assertEquals(null, dataStore.get(key).first())

        dataStore.set(key, "value")
        assertEquals("value", dataStore.get(key).first())

        dataStore.remove(key)
        assertEquals(null, dataStore.get(key).first())

        dataStore.set(key, "another value")
        dataStore.clear()
        assertEquals(null, dataStore.get(key).first())
    }
}
