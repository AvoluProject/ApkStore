package com.avolu.apkstore.datastore.extension

import android.content.Context
import android.content.res.Configuration
import com.avolu.apkstore.datastore.model.SortOrder
import com.avolu.apkstore.datastore.model.Theme
import com.avolu.apkstore.datastore.model.Theme.AMOLED
import com.avolu.apkstore.datastore.model.Theme.DARK
import com.avolu.apkstore.datastore.model.Theme.LIGHT
import com.avolu.apkstore.datastore.model.Theme.SYSTEM
import com.avolu.apkstore.datastore.model.Theme.SYSTEM_BLACK
import com.avolu.apkstore.utility.common.SdkCheck
import com.avolu.apkstore.R.string as stringRes
import com.avolu.apkstore.R.style as styleRes

val Configuration.isNightMode: Boolean
    get() = (uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

fun Configuration.isDarkTheme(theme: Theme): Boolean = when (theme) {
    LIGHT -> false
    DARK, AMOLED -> true
    SYSTEM, SYSTEM_BLACK -> isNightMode
}

fun Configuration.isAmoledTheme(theme: Theme): Boolean = when (theme) {
    AMOLED -> true
    SYSTEM_BLACK -> isNightMode
    else -> false
}

fun Configuration.getThemeRes(theme: Theme, dynamicTheme: Boolean): Int =
    if (SdkCheck.isSnowCake && dynamicTheme) {
        when (theme) {
            SYSTEM -> if (isNightMode) styleRes.Theme_Main_DynamicDark else styleRes.Theme_Main_DynamicLight
            SYSTEM_BLACK -> if (isNightMode) styleRes.Theme_Main_DynamicAmoled else styleRes.Theme_Main_DynamicLight
            LIGHT -> styleRes.Theme_Main_DynamicLight
            DARK -> styleRes.Theme_Main_DynamicDark
            AMOLED -> styleRes.Theme_Main_DynamicAmoled
        }
    } else {
        when (theme) {
            SYSTEM -> if (isNightMode) styleRes.Theme_Main_Dark else styleRes.Theme_Main_Light
            SYSTEM_BLACK -> if (isNightMode) styleRes.Theme_Main_Amoled else styleRes.Theme_Main_Light
            LIGHT -> styleRes.Theme_Main_Light
            DARK -> styleRes.Theme_Main_Dark
            AMOLED -> styleRes.Theme_Main_Amoled
        }
    }

fun Context?.sortOrderName(sortOrder: SortOrder) = this?.let {
    when (sortOrder) {
        SortOrder.UPDATED -> getString(stringRes.recently_updated)
        SortOrder.ADDED -> getString(stringRes.whats_new)
        SortOrder.NAME -> getString(stringRes.name)
        SortOrder.SIZE -> getString(stringRes.size)
    }
} ?: ""
