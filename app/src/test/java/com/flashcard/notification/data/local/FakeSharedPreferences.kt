package com.flashcard.notification.data.local

import android.content.SharedPreferences

class FakeSharedPreferences : SharedPreferences {
    private val map = mutableMapOf<String, Any?>()

    override fun getAll(): Map<String, *> = map.toMap()

    override fun getString(key: String, defValue: String?): String? {
        return map[key] as? String ?: defValue
    }

    override fun getStringSet(key: String, defValue: MutableSet<String>?): MutableSet<String>? {
        @Suppress("UNCHECKED_CAST")
        return (map[key] as? MutableSet<String>) ?: defValue
    }

    override fun getInt(key: String, defValue: Int): Int {
        return map[key] as? Int ?: defValue
    }

    override fun getLong(key: String, defValue: Long): Long {
        return map[key] as? Long ?: defValue
    }

    override fun getFloat(key: String, defValue: Float): Float {
        return map[key] as? Float ?: defValue
    }

    override fun getBoolean(key: String, defValue: Boolean): Boolean {
        return map[key] as? Boolean ?: defValue
    }

    override fun contains(key: String): Boolean {
        return map.containsKey(key)
    }

    override fun edit(): SharedPreferences.Editor {
        return FakeSharedPreferencesEditor(map)
    }

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
}

class FakeSharedPreferencesEditor(private val map: MutableMap<String, Any?>) : SharedPreferences.Editor {
    private val pendingWrites = mutableMapOf<String, Any?>()
    private var pendingClear = false

    override fun putString(key: String, value: String?): SharedPreferences.Editor {
        pendingWrites[key] = value
        return this
    }

    override fun putStringSet(key: String, value: MutableSet<String>?): SharedPreferences.Editor {
        pendingWrites[key] = value
        return this
    }

    override fun putInt(key: String, value: Int): SharedPreferences.Editor {
        pendingWrites[key] = value
        return this
    }

    override fun putLong(key: String, value: Long): SharedPreferences.Editor {
        pendingWrites[key] = value
        return this
    }

    override fun putFloat(key: String, value: Float): SharedPreferences.Editor {
        pendingWrites[key] = value
        return this
    }

    override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor {
        pendingWrites[key] = value
        return this
    }

    override fun remove(key: String): SharedPreferences.Editor {
        pendingWrites[key] = null
        return this
    }

    override fun clear(): SharedPreferences.Editor {
        pendingClear = true
        return this
    }

    override fun commit(): Boolean {
        if (pendingClear) {
            map.clear()
        }
        map.putAll(pendingWrites.filterValues { it != null })
        pendingWrites.clear()
        pendingClear = false
        return true
    }

    override fun apply() {
        commit()
    }
}