package com.example.securefolder.utils

import android.content.Context
import android.content.Intent
import com.example.securefolder.data.model.AppInfo

object AppUtils {

    fun getInstalledApps(context: Context): List<AppInfo> {
        val pm = context.packageManager

        val intent = Intent(Intent.ACTION_MAIN, null)
        intent.addCategory(Intent.CATEGORY_LAUNCHER)

        val resolveInfoList = pm.queryIntentActivities(intent, 0)

        val appList = mutableListOf<AppInfo>()

        for (resolveInfo in resolveInfoList) {
            val name = resolveInfo.loadLabel(pm).toString()
            val icon = resolveInfo.loadIcon(pm)
            val packageName = resolveInfo.activityInfo.packageName

            appList.add(AppInfo(name, packageName, icon))
        }

        return appList.sortedBy { it.name }
    }
}