package com.ssafy.petcarebox.util

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.ssafy.petcarebox.dto.User

class SharedPreferencesUtil(context: Context) {

    companion object {
        private const val PREF_NAME = "smartstore_preference"
        private const val KEY_USER = "user"
        private const val KEY_NOTICE = "notice"
        private const val KEY_FCM_TOKEN = "fcm_token"
    }

    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private val gson = Gson()

    /** ------------------  유저 정보  ------------------ */

    fun setUser(user: User) {
        val json = gson.toJson(user)
        preferences.edit().putString(KEY_USER, json).apply()
    }

    fun putUser(user: User) {
        setUser(user)
    }

    fun getUser(): User {
        val json = preferences.getString(KEY_USER, null)
        return if (json.isNullOrEmpty()) {
            // 빈 객체라도 리턴해 주면 NPE 방지
            User("", "", "", 0)
        } else {
            gson.fromJson(json, User::class.java)
        }
    }

    fun clearUser() {
        preferences.edit().remove(KEY_USER).apply()
    }

    fun deleteUser() {
        // 기존 코드와 호환용 (MainActivity에서 호출)
        clearUser()
    }

    /** ------------------  FCM 토큰  ------------------ */

    fun setFcmToken(token: String) {
        preferences.edit().putString(KEY_FCM_TOKEN, token).apply()
    }

    fun getFcmToken(): String =
        preferences.getString(KEY_FCM_TOKEN, "") ?: ""

    /** ------------------  알림판(Notice)  ------------------ */

    fun setNotice(list: MutableList<String>) {
        val json = gson.toJson(list)
        preferences.edit().putString(KEY_NOTICE, json).apply()
    }

    fun getNotice(): MutableList<String> {
        val json = preferences.getString(KEY_NOTICE, "") ?: ""
        if (json.isEmpty()) return mutableListOf()

        val type = object : TypeToken<MutableList<String>>() {}.type
        return gson.fromJson(json, type)
    }
}
