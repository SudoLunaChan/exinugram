/*
 * ExInuGram: save media opened in the disappearing / self-destructing viewer.
 * Handles both plain cached files and Telegram's encrypted .enc cache entries.
 */

package com.exteragram.messenger.exinu

import android.app.Activity
import android.net.Uri
import android.widget.FrameLayout
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.FileLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.MediaController
import org.telegram.messenger.MessageObject
import org.telegram.messenger.R
import org.telegram.messenger.Utilities
import org.telegram.messenger.secretmedia.EncryptedFileInputStream
import org.telegram.ui.Components.BulletinFactory
import java.io.File
import java.io.FileOutputStream

object ExInuMediaSave {
    @JvmStatic
    fun save(messageObject: MessageObject, account: Int, activity: Activity, container: FrameLayout?) {
        if (activity == null) return
        try {
            val base = FileLoader.getInstance(account).getPathToMessage(messageObject.messageOwner)
            val encrypted = File(base.absolutePath + ".enc")
            val attachPath = messageObject.messageOwner.attachPath
            val source = when {
                encrypted.exists() -> encrypted
                base.exists() -> base
                !attachPath.isNullOrEmpty() && File(attachPath).exists() -> File(attachPath)
                else -> null
            }
            if (source == null) {
                showError(activity, container)
                return
            }
            val type = if (messageObject.getDocument() != null) 1 else 0
            if (source !== encrypted) {
                saveFile(source, null, type, activity, container)
                return
            }
            Utilities.globalQueue.postRunnable {
                var decrypted: File? = null
                try {
                    val originalName = source.name.removeSuffix(".enc")
                    val keyFile = File(FileLoader.getInternalCacheDir(), source.name + ".key")
                    if (!keyFile.exists()) {
                        AndroidUtilities.runOnUIThread { showError(activity, container) }
                        return@postRunnable
                    }
                    val out = File(FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE), "exinu_save_${System.currentTimeMillis()}_$originalName")
                    EncryptedFileInputStream(source, keyFile).use { input ->
                        FileOutputStream(out).use { output ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                output.write(buffer, 0, read)
                            }
                        }
                    }
                    decrypted = out
                    AndroidUtilities.runOnUIThread { saveFile(out, out, type, activity, container) }
                } catch (e: Throwable) {
                    FileLog.e(e)
                    decrypted?.delete()
                    AndroidUtilities.runOnUIThread { showError(activity, container) }
                }
            }
        } catch (e: Throwable) {
            FileLog.e(e)
            showError(activity, container)
        }
    }

    private fun saveFile(source: File, temporary: File?, type: Int, activity: Activity, container: FrameLayout?) {
        try {
            MediaController.saveFile(source.absolutePath, activity, type, null, null, Utilities.Callback<Uri> {
                AndroidUtilities.runOnUIThread {
                    try {
                        if (container != null) {
                            BulletinFactory.createSaveToGalleryBulletin(container, type == 1, 0xf9222222.toInt(), -1).show()
                        }
                    } finally {
                        temporary?.delete()
                    }
                }
            })
        } catch (e: Throwable) {
            FileLog.e(e)
            temporary?.delete()
            showError(activity, container)
        }
    }

    private fun showError(activity: Activity, container: FrameLayout?) {
        if (container != null) {
            BulletinFactory.of(container, null)
                .createErrorBulletin(activity.getString(R.string.ExinuSaveMediaFailed))
                .show()
        }
    }
}
