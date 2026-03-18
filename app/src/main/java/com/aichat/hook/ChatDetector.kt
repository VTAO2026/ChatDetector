package com.aichat.hook

import android.app.Activity
import android.os.Bundle
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage
import java.io.File

class ChatDetector : IXposedHookLoadPackage {
    
    companion object {
        const val TAG = "ChatDetector"
        const val TARGET_PKG = "com.pangdaishu.huanyou"
        const val OUTPUT_FILE = "/sdcard/Download/ai_chat_current.txt"
    }
    
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != TARGET_PKG) return
        
        try {
            XposedHelpers.findAndHookMethod(
                "com.yicheng.assemble.activity.KiwiChatActivity",
                lpparam.classLoader,
                "onCreate",
                Bundle::class.java,
                object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val activity = param.thisObject as Activity
                        try {
                            val extras = activity.intent?.extras
                            val chatId = extras?.getLong("chatId", -1L) ?: -1L
                            val chatName = extras?.getString("chatName") ?: "Unknown"
                            
                            val info = "chatId=$chatId\nchatName=$chatName\npackage=${activity.packageName}"
                            File(OUTPUT_FILE).writeText(info)
                            android.util.Log.d(TAG, "Chat: $chatName (ID: $chatId)")
                        } catch (e: Exception) {
                            android.util.Log.e(TAG, "Error: ${e.message}")
                        }
                    }
                }
            )
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Hook error: ${e.message}")
        }
    }
}
