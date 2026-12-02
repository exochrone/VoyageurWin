package com.jb.voyageur.core.ui.util

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch

@Composable
actual fun rememberFileSaver(mimeType: String, onDataRequested: suspend () -> ByteArray?): (String) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mimeType)) { uri ->
        if (uri != null) {
            scope.launch {
                val data = onDataRequested()
                if (data != null) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { 
                            it.write(data)
                            it.flush()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }
    return { fileName -> launcher.launch(fileName) }
}
