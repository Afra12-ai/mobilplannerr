package com.example.mobileplaner.database

import android.content.Context
import android.content.SharedPreferences

class ProfilePrefs(context: Context) {
    private val prefs : SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun saveProfile (kullaniciadi: String){
        prefs.edit()
            .putString(KEY_KULLANICI_ADI,kullaniciadi)
            .apply ()
    }
    fun saveProfilePhoto(path: String){
        prefs.edit().putString(KEY_PHOTO_PATH,path).apply()
    }
    fun getKullaniciAdi(): String= prefs.getString(KEY_KULLANICI_ADI,"kullanıcı adı") ?:"kullanıccı adı"
    fun getProfilePhoto() : String = prefs.getString(KEY_PHOTO_PATH,"")?:""
    fun clearProfile() {
        prefs.edit()
            .remove(KEY_KULLANICI_ADI)
            .remove(KEY_PHOTO_PATH)
            .apply()
    }
    fun getThemeMode(): Int = prefs.getInt(KEY_THEME_MODE, -1)
    fun saveThemeMode(mode: Int) {
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply()
    }

    companion object{
        private const val PREFS_NAME="Profile_prefs"
        private const val KEY_KULLANICI_ADI="Key_kullanici_adi"
        private const val KEY_PHOTO_PATH="key_photo_path"
        private const val KEY_THEME_MODE="key_theme_mode"
    }
}