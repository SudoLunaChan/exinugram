/*
 * ExInuGram: native port of Copy Profile (copyprofile.plugin by @mihailkotovski & @mishabotov).
 *
 * Commands: .copy in reply to a user, .backup, .restore — plus the profile action menu entry.
 * Behaviour, defaults, backup JSON layout and avatar folder match the original plugin.
 */

package com.exteragram.messenger.exinu

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.exteragram.messenger.exinu.preferences.ExInuCopyProfileActivity
import org.json.JSONObject
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.FileLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.ImageLoader
import org.telegram.messenger.MessagesController
import org.telegram.messenger.MessagesStorage
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.SendMessagesHelper
import org.telegram.messenger.UserConfig
import org.telegram.tgnet.ConnectionsManager
import org.telegram.tgnet.TLRPC
import org.telegram.tgnet.TLObject
import org.telegram.tgnet.tl.TL_account
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.LaunchActivity
import org.telegram.ui.Components.BulletinFactory
import java.io.File
import java.io.FileOutputStream
import java.util.ArrayList

object ExInuCopyProfile {

    private const val AVATAR_DIR = "/storage/emulated/0/Download/exteraGram/"
    private const val BACKUP_AVATAR = AVATAR_DIR + "profile_backup_avatar.jpg"
    private const val MAX_AVATAR_BYTES = 10 * 1024 * 1024

    private val main = Handler(Looper.getMainLooper())

    // Pending upload state, mirroring the plugin's fields.
    @Volatile private var uploadingAvatarPath: String? = null
    private var bigPhotoSize: TLRPC.PhotoSize? = null
    private var smallPhotoSize: TLRPC.PhotoSize? = null
    private var uploadObserver: NotificationCenter.NotificationCenterDelegate? = null

    // ---------------------------------------------------------------- logging / bulletins

    private fun log(message: String) {
        if (ExInuConfig.cpShowDetailedLogs || !message.startsWith("[CopyProfile]")) {
            FileLog.d("[CopyProfile] $message")
        }
    }

    private fun lastFragment(): BaseFragment? {
        return try {
            LaunchActivity.getLastFragment()
        } catch (_: Throwable) {
            null
        }
    }

    private fun showSuccess(message: String) {
        main.post {
            val fragment = lastFragment()
            if (fragment != null) {
                try {
                    BulletinFactory.of(fragment).createSimpleBulletin(message, null).show()
                    return@post
                } catch (_: Throwable) {
                }
            }
            log("Success: $message")
        }
    }

    private fun showError(message: String) {
        main.post {
            val fragment = lastFragment()
            if (fragment != null) {
                try {
                    BulletinFactory.of(fragment).createSimpleBulletin(message, null).show()
                    return@post
                } catch (_: Throwable) {
                }
            }
            log("Error: $message")
        }
    }

    // ---------------------------------------------------------------- hooks

    /** Intercepts .copy / .backup / .restore before the message is sent. Returns true to cancel. */
    @JvmStatic
    fun onSendMessage(account: Int, params: SendMessagesHelper.SendMessageParams?): Boolean {
        val raw = params?.message ?: return false
        val message = raw.trim().lowercase()
        if (message != ".copy" && message != ".backup" && message != ".restore") return false
        try {
            when (message) {
                ".copy" -> {
                    val reply = params.replyToMsg
                    if (reply == null) {
                        showError(".copy должна использоваться в ответ на сообщение пользователя")
                        return true
                    }
                    val targetId = userIdFromReply(reply)
                    if (targetId == null) {
                        showError("Пользователь не найден")
                        return true
                    }
                    Thread { copyProfileAsync(account, targetId) }.start()
                    return true
                }
                ".backup" -> {
                    if (!ExInuConfig.cpEnableBackup) {
                        showError("Функция бекапа отключена в настройках")
                        return true
                    }
                    Thread { backupProfileAsync(account) }.start()
                    return true
                }
                ".restore" -> {
                    if (!ExInuConfig.cpEnableBackup) {
                        showError("Функция бекапа отключена в настройках")
                        return true
                    }
                    Thread { restoreProfileAsync(account) }.start()
                    return true
                }
            }
        } catch (t: Throwable) {
            log("CopyProfile error: ${t.message}")
        }
        return false
    }

    /** Profile menu entry: copy from a ProfileActivity. */
    @JvmStatic
    fun copyFromProfile(account: Int, user: TLRPC.User?) {
        if (user == null) {
            showError("Пользователь не найден")
            return
        }
        log("Profile menu clicked for user: ${user.first_name} (ID: ${user.id})")
        val id = user.id
        Thread { copyProfileAsync(account, id) }.start()
    }

    @JvmStatic
    fun openSettings(fragment: BaseFragment?) {
        try {
            fragment?.presentFragment(ExInuCopyProfileActivity())
        } catch (t: Throwable) {
            FileLog.e(t)
        }
    }

    private fun userIdFromReply(reply: org.telegram.messenger.MessageObject): Long? {
        try {
            val owner = reply.messageOwner
            if (owner != null && owner.from_id != null && owner.from_id.user_id != 0L) {
                val id = owner.from_id.user_id
                log("Found user ID from messageOwner: $id")
                return id
            }
            val inner = reply.replyMessageObject
            if (inner != null) {
                val o = inner.messageOwner
                if (o != null && o.from_id != null && o.from_id.user_id != 0L) {
                    val id = o.from_id.user_id
                    log("Found user ID from replyMessageObject: $id")
                    return id
                }
            }
        } catch (t: Throwable) {
            log("Error getting user ID: ${t.message}")
            return null
        }
        log("No user ID found in reply message")
        return null
    }

    // ---------------------------------------------------------------- copy pipeline

    private fun copyProfileAsync(account: Int, targetUserId: Long) {
        try {
            val controller = MessagesController.getInstance(account)
            val targetUser = controller.getUser(targetUserId)
            if (targetUser == null) {
                showError("Пользователь не найден")
                return
            }
            loadUserFullInfo(account, targetUserId, targetUser)
        } catch (t: Throwable) {
            log("Error copying profile: ${t.message}")
            showError("❌ Ошибка: ${t.message}")
        }
    }

    private fun loadUserFullInfo(account: Int, targetUserId: Long, targetUser: TLRPC.User) {
        try {
            val controller = MessagesController.getInstance(account)
            val req = TLRPC.TL_users_getFullUser()
            req.id = MessagesController.getInstance(account).getInputUser(targetUser)
            ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
                if (error != null) {
                    showError("❌ Ошибка: ${error.text}")
                    return@sendRequest
                }
                if (response is TLRPC.TL_users_userFull) {
                    var user: TLRPC.User? = null
                    for (u in response.users) {
                        if (u.id == targetUserId) {
                            user = u
                            break
                        }
                    }
                    if (user != null) {
                        runOnUi { applyProfileData(account, user, response.full_user) }
                    } else {
                        showError("Пользователь не найден")
                    }
                } else {
                    showError("❌ Ошибка: Invalid response")
                }
            }
        } catch (t: Throwable) {
            log("Error loading user info: ${t.message}")
            showError("❌ Ошибка: ${t.message}")
        }
    }

    private fun applyProfileData(account: Int, targetUser: TLRPC.User?, targetUserFull: TLRPC.UserFull?) {
        try {
            val userConfig = UserConfig.getInstance(account)
            val currentUser = userConfig.currentUser
            if (currentUser == null) {
                showError("Пользователь не найден")
                return
            }
            if (targetUser == null) {
                showError("Целевой пользователь не найден")
                return
            }

            val copyName = ExInuConfig.cpCopyName
            val copyBio = ExInuConfig.cpCopyBio
            val copyAvatar = ExInuConfig.cpCopyAvatar
            val copyProfilePhoto = ExInuConfig.cpCopyProfilePhoto
            val copyPersonalPhoto = ExInuConfig.cpCopyPersonalPhoto
            val copyFallbackPhoto = ExInuConfig.cpCopyFallbackPhoto
            val copyEmojiStatus = ExInuConfig.cpCopyEmojiStatus
            val copyNameColor = ExInuConfig.cpCopyNameColor
            val copyProfileColor = ExInuConfig.cpCopyProfileColor

            var firstName: String
            var lastName: String
            if (copyName) {
                firstName = targetUser.first_name ?: ""
                lastName = targetUser.last_name ?: ""
                if (firstName.length > 64) {
                    firstName = firstName.substring(0, 64)
                    log("First name truncated to 64 characters")
                }
                if (lastName.length > 64) {
                    lastName = lastName.substring(0, 64)
                    log("Last name truncated to 64 characters")
                }
            } else {
                firstName = currentUser.first_name ?: ""
                lastName = currentUser.last_name ?: ""
            }

            var bio = ""
            if (copyBio && targetUserFull != null && !targetUserFull.about.isNullOrEmpty()) {
                bio = targetUserFull.about
                val isPremium = userConfig.isPremium()
                val bioLimit = if (isPremium) 140 else 70
                if (bio.length > bioLimit) {
                    bio = bio.substring(0, bioLimit)
                    val premiumStatus = if (isPremium) "премиум" else "обычный"
                    log("Bio truncated to $bioLimit characters (user has $premiumStatus account)")
                    showSuccess("ℹ️ Биография обрезана до $bioLimit символов ($premiumStatus аккаунт)")
                } else {
                    val premiumStatus = if (isPremium) "премиум" else "обычный"
                    log("Bio copied fully (${bio.length} characters, $premiumStatus account limit: $bioLimit)")
                }
            }

            showSuccess("Копирование профиля: $firstName $lastName")
            log("Copy settings - Name: $copyName, Bio: $copyBio")
            log("Avatar settings - Regular: $copyAvatar, Profile: $copyProfilePhoto, Personal: $copyPersonalPhoto, Fallback: $copyFallbackPhoto")
            log("Other settings - Emoji: $copyEmojiStatus, Name color: $copyNameColor, Profile color: $copyProfileColor")

            updateProfile(account, firstName, lastName, bio, false)

            if (copyAvatar) {
                if (targetUser.photo != null) {
                    log("Starting regular avatar copy...")
                    copyAvatar(account, targetUser)
                } else {
                    log("Regular avatar copy skipped - no avatar found")
                    if (ExInuConfig.cpShowDetailedLogs) showSuccess("ℹ️ Обычная аватарка не найдена")
                }
            }
            if (copyProfilePhoto) {
                if (targetUserFull?.profile_photo != null) {
                    log("Starting profile photo copy...")
                    copyPhoto(account, targetUserFull!!.profile_photo!!, "profile_photo")
                } else {
                    log("Profile photo copy skipped - no profile photo found")
                    if (ExInuConfig.cpShowDetailedLogs) showSuccess("ℹ️ Основная аватарка не найдена")
                }
            }
            if (copyPersonalPhoto) {
                if (targetUserFull?.personal_photo != null) {
                    log("Starting personal photo copy...")
                    copyPhoto(account, targetUserFull!!.personal_photo!!, "personal_photo")
                } else {
                    log("Personal photo copy skipped - no personal photo found")
                    if (ExInuConfig.cpShowDetailedLogs) showSuccess("ℹ️ Личная аватарка не найдена")
                }
            }
            if (copyFallbackPhoto) {
                if (targetUserFull?.fallback_photo != null) {
                    log("Starting fallback photo copy...")
                    copyPhoto(account, targetUserFull!!.fallback_photo!!, "fallback_photo")
                } else {
                    log("Fallback photo copy skipped - no fallback photo found")
                    if (ExInuConfig.cpShowDetailedLogs) showSuccess("ℹ️ Резервная аватарка не найдена")
                }
            }
            if (copyEmojiStatus && targetUser.emoji_status != null) {
                log("Starting emoji status copy...")
                copyEmojiStatus(account, targetUser.emoji_status!!)
            }
            if (copyNameColor && targetUser.color != null) {
                log("Starting name color copy...")
                copyColor(account, targetUser.color!!, false)
            }
            if (copyProfileColor && targetUser.profile_color != null) {
                log("Starting profile color copy...")
                copyColor(account, targetUser.profile_color!!, true)
            }
        } catch (t: Throwable) {
            log("Error applying profile data: ${t.message}")
            showError("❌ Ошибка: ${t.message}")
        }
    }

    // ---------------------------------------------------------------- updateProfile

    private fun updateProfile(account: Int, firstName: String, lastName: String, bio: String, isRestore: Boolean) {
        try {
            val req = TL_account.updateProfile()
            req.flags = 7
            req.first_name = firstName
            req.last_name = lastName
            req.about = bio
            ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
                if (error != null) {
                    showError("❌ Ошибка: ${error.text}")
                    return@sendRequest
                }
                if (response != null) {
                    val config = UserConfig.getInstance(account)
                    val currentUser = config.currentUser
                    if (currentUser != null) {
                        currentUser.first_name = firstName
                        currentUser.last_name = lastName
                    }
                    val controller = MessagesController.getInstance(account)
                    val user = controller.getUser(config.clientUserId)
                    if (user != null) {
                        user.first_name = firstName
                        user.last_name = lastName
                    }
                    val userFull = controller.getUserFull(config.clientUserId)
                    if (userFull != null) {
                        userFull.about = bio
                        userFull.flags = if (bio.isNotEmpty()) userFull.flags or 2 else userFull.flags and 2.inv()
                    }
                    config.saveConfig(true)
                    showSuccess(if (isRestore) "✅ Профиль восстановлен из бекапа!" else "✅ Профиль успешно скопирован!")
                }
            }
        } catch (t: Throwable) {
            log("Error updating profile: ${t.message}")
            showError("❌ Ошибка: ${t.message}")
        }
    }

    // ---------------------------------------------------------------- avatars / photos

    private fun copyAvatar(account: Int, targetUser: TLRPC.User) {
        try {
            val controller = MessagesController.getInstance(account)
            val req = TLRPC.TL_photos_getUserPhotos()
            req.user_id = MessagesController.getInstance(account).getInputUser(targetUser)
            req.limit = 1
            req.offset = 0
            req.max_id = 0
            ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
                if (error != null) {
                    log("Error getting user photos: ${error.text}")
                    return@sendRequest
                }
                val photos = (response as? TLRPC.photos_Photos)?.photos
                if (!photos.isNullOrEmpty()) {
                    downloadAndSetPhoto(account, photos[0], "avatar")
                }
            }
        } catch (t: Throwable) {
            log("Error copying avatar: ${t.message}")
        }
    }

    private fun copyPhoto(account: Int, photo: TLRPC.Photo, kind: String) {
        try {
            log("Copying $kind with ID: ${photo.id}")
            val largest = largestSize(photo)
            if (largest == null) {
                val msg = when (kind) {
                    "profile_photo" -> "❌ Основная аватарка не найдена"
                    "personal_photo" -> "❌ Личная аватарка не найдена"
                    else -> "❌ Резервная аватарка не найдена"
                }
                log("No suitable size found for $kind")
                showError(msg)
                return
            }
            downloadAndSetPhoto(account, photo, kind, largest)
        } catch (t: Throwable) {
            log("Error copying $kind: ${t.message}")
            showError("Ошибка копирования аватарки: ${t.message}")
        }
    }

    private fun largestSize(photo: TLRPC.Photo): TLRPC.PhotoSize? {
        var largest: TLRPC.PhotoSize? = null
        var max = 0
        for (size in photo.sizes) {
            val current = size.w * size.h
            if (current > max) {
                max = current
                largest = size
            }
        }
        return largest
    }

    private fun downloadAndSetPhoto(account: Int, photo: TLRPC.Photo, kind: String, selected: TLRPC.PhotoSize? = null) {
        try {
            val largest = selected ?: largestSize(photo) ?: return
            val loc = TLRPC.TL_inputPhotoFileLocation()
            loc.id = photo.id
            loc.access_hash = photo.access_hash
            loc.file_reference = photo.file_reference
            loc.thumb_size = largest.type
            val req = TLRPC.TL_upload_getFile()
            req.location = loc
            req.offset = 0
            req.limit = 1024 * 1024
            ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
                if (error != null) {
                    log("Error downloading $kind: ${error.text}")
                    return@sendRequest
                }
                val uploadFile = response as? TLRPC.upload_File ?: return@sendRequest
                try {
                    val buffer = uploadFile.bytes.buffer
                    buffer.rewind()
                    val bytes = ByteArray(buffer.remaining())
                    buffer.get(bytes)
                    runOnUi { setPhotoFromBytes(account, bytes, kind) }
                } catch (t: Throwable) {
                    log("Error processing $kind: ${t.message}")
                }
            }
        } catch (t: Throwable) {
            log("Error downloading $kind: ${t.message}")
        }
    }

    private fun setPhotoFromBytes(account: Int, bytes: ByteArray, kind: String) {
        try {
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (bitmap == null) {
                showError("Ошибка обработки изображения")
                return
            }
            if (ExInuConfig.cpAutoSaveAvatars) {
                saveAvatarToDownload(bytes, kind)
            }
            applyAvatarBitmap(account, bitmap)
            if (kind != "avatar") {
                showSuccess(
                    when (kind) {
                        "profile_photo" -> "✅ Основная аватарка скопирована!"
                        "personal_photo" -> "✅ Личная аватарка скопирована!"
                        else -> "✅ Резервная аватарка скопирована!"
                    }
                )
            }
        } catch (t: Throwable) {
            log("Error setting $kind: ${t.message}")
            showError("❌ Ошибка: ${t.message}")
        }
    }

    private fun applyAvatarBitmap(account: Int, bitmap: Bitmap) {
        try {
            log("Applying avatar bitmap...")
            showSuccess("Обрабатываем и устанавливаем аватарку...")
            val big = ImageLoader.scaleAndSaveImage(bitmap, 800f, 800f, 80, false, 320, 320)
            val small = ImageLoader.scaleAndSaveImage(bitmap, 150f, 150f, 80, false, 150, 150)
            if (big == null || small == null) {
                log("Failed to create photo sizes")
                showError("Ошибка создания размеров изображения")
                return
            }
            bigPhotoSize = big
            smallPhotoSize = small
            val fileLoader = FileLoader.getInstance(account)
            val bigFile = fileLoader.getPathToAttach(big, null, true)
            if (!bigFile.exists()) {
                log("Big photo file does not exist")
                showError("Файл большого изображения не найден")
                return
            }
            uploadingAvatarPath = bigFile.absolutePath
            log("Set uploading_avatar_path to: ${uploadingAvatarPath}")
            addUploadObserver(account)
            log("Starting file upload: ${uploadingAvatarPath}")
            fileLoader.uploadFile(uploadingAvatarPath, false, true, ConnectionsManager.FileTypePhoto)
            log("Upload file request sent")
        } catch (t: Throwable) {
            log("Error in applyAvatarBitmap: ${t.message}")
            showError("Ошибка применения аватарки: ${t.message}")
        }
    }

    private fun addUploadObserver(account: Int) {
        removeUploadObserver(account)
        val delegate = object : NotificationCenter.NotificationCenterDelegate {
            override fun didReceivedNotification(id: Int, acc: Int, vararg args: Any?) {
                handleUploadNotification(account, id, args)
            }
        }
        uploadObserver = delegate
        val nc = NotificationCenter.getInstance(account)
        nc.addObserver(delegate, NotificationCenter.fileUploaded)
        nc.addObserver(delegate, NotificationCenter.fileUploadFailed)
    }

    private fun removeUploadObserver(account: Int) {
        val delegate = uploadObserver ?: return
        try {
            val nc = NotificationCenter.getInstance(account)
            nc.removeObserver(delegate, NotificationCenter.fileUploaded)
            nc.removeObserver(delegate, NotificationCenter.fileUploadFailed)
        } catch (_: Throwable) {
        }
        uploadObserver = null
    }

    private fun handleUploadNotification(account: Int, id: Int, args: Array<out Any?>) {
        try {
            val location = args.getOrNull(0)?.toString()
            val inputFile = args.getOrNull(1) as? TLRPC.InputFile
            if (id == NotificationCenter.fileUploaded) {
                log("fileUploaded notification - location: $location")
                if (location != null && location == uploadingAvatarPath && inputFile != null) {
                    uploadingAvatarPath = null
                    removeUploadObserver(account)
                    runOnUi { uploadProfilePhotoRequest(account, inputFile) }
                }
            } else if (id == NotificationCenter.fileUploadFailed) {
                log("fileUploadFailed notification - location: $location")
                if (location != null && location == uploadingAvatarPath) {
                    uploadingAvatarPath = null
                    removeUploadObserver(account)
                    showError("Ошибка загрузки файла аватарки на сервер")
                }
            }
        } catch (t: Throwable) {
            log("Error in handleUploadNotification: ${t.message}")
        }
    }

    private fun uploadProfilePhotoRequest(account: Int, inputFile: TLRPC.InputFile) {
        try {
            log("Sending profile photo upload request...")
            val req = TLRPC.TL_photos_uploadProfilePhoto()
            req.file = inputFile
            req.flags = req.flags or 1
            ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
                if (error != null) {
                    log("Error uploading profile photo: ${error.text}")
                    showError("Ошибка установки аватарки: ${error.text}")
                    return@sendRequest
                }
                if (response != null) {
                    log("Profile photo uploaded successfully")
                    handleProfilePhotoResponse(account, response, bigPhotoSize, smallPhotoSize)
                } else {
                    showError("Неверный ответ сервера при установке аватарки")
                }
            }
        } catch (t: Throwable) {
            log("Error in uploadProfilePhotoRequest: ${t.message}")
            showError("Ошибка отправки запроса аватарки: ${t.message}")
        }
    }

    private fun handleProfilePhotoResponse(account: Int, response: TLObject, big: TLRPC.PhotoSize?, small: TLRPC.PhotoSize?) {
        try {
            log("Handling profile photo upload response...")
            if (response !is TLRPC.TL_photos_photo) {
                log("Unexpected response type: ${response.javaClass.simpleName}")
                showError("Неожиданный тип ответа сервера")
                return
            }
            val config = UserConfig.getInstance(account)
            val controller = MessagesController.getInstance(account)
            var currentUser = controller.getUser(config.clientUserId)
            if (currentUser == null) {
                val cfgUser = config.currentUser
                if (cfgUser == null) {
                    log("Cannot get current user")
                    showError("Не удалось получить текущего пользователя")
                    return
                }
                controller.putUser(cfgUser, false)
                currentUser = cfgUser
            } else {
                config.setCurrentUser(currentUser)
            }
            val self = currentUser!!
            val sizes = response.photo.sizes
            val smallSize = FileLoader.getClosestPhotoSizeWithSize(sizes, 150)
            val bigSize = FileLoader.getClosestPhotoSizeWithSize(sizes, 800)
            val newPhoto = TLRPC.TL_userProfilePhoto()
            newPhoto.photo_id = response.photo.id
            if (smallSize != null) newPhoto.photo_small = smallSize.location
            if (bigSize != null) newPhoto.photo_big = bigSize.location
            self.photo = newPhoto

            controller.getDialogPhotos(self.id).addPhotoAtStart(response.photo)
            val users = ArrayList<TLRPC.User>()
            users.add(self)
            MessagesStorage.getInstance(account).putUsersAndChats(users, null, false, true)

            val userFull = controller.getUserFull(config.clientUserId)
            if (userFull != null) {
                userFull.profile_photo = response.photo
                MessagesStorage.getInstance(account).updateUserInfo(userFull, false)
            }
            config.saveConfig(true)

            runOnUi {
                try {
                    NotificationCenter.getInstance(account).postNotificationName(
                        NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_ALL
                    )
                    NotificationCenter.getInstance(account).postNotificationName(NotificationCenter.mainUserInfoChanged)
                    log("Avatar successfully applied to profile")
                    showSuccess("✅ Аватарка успешно установлена в профиль!")
                } catch (t: Throwable) {
                    log("Error in UI finalization: ${t.message}")
                    showError("Аватарка установлена, но возникла ошибка обновления интерфейса: ${t.message}")
                }
            }
        } catch (t: Throwable) {
            log("Error in handleProfilePhotoResponse: ${t.message}")
            showError("Ошибка обработки ответа сервера: ${t.message}")
        }
    }

    // ---------------------------------------------------------------- emoji status / colors

    private fun copyEmojiStatus(account: Int, emojiStatus: TLRPC.EmojiStatus) {
        try {
            log("Copying emoji status: ${emojiStatus.javaClass.simpleName}")
            val req = TL_account.updateEmojiStatus()
            req.emoji_status = emojiStatus
            ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
                if (error != null) {
                    log("Error updating emoji status: ${error.text}")
                    showError("Ошибка копирования эмодзи-статуса: ${error.text}")
                    return@sendRequest
                }
                if (response != null) {
                    val config = UserConfig.getInstance(account)
                    config.currentUser?.emoji_status = emojiStatus
                    config.saveConfig(true)
                    log("Emoji status updated successfully")
                    showSuccess("✅ Эмодзи-статус успешно скопирован!")
                }
            }
        } catch (t: Throwable) {
            log("Error copying emoji status: ${t.message}")
            showError("Ошибка копирования эмодзи-статуса: ${t.message}")
        }
    }

    private fun copyColor(account: Int, peerColor: TLRPC.PeerColor, forProfile: Boolean) {
        try {
            val req = TL_account.updateColor()
            req.for_profile = forProfile
            req.flags = req.flags or 4
            val color = peerColor.color
            val backgroundEmojiId = peerColor.background_emoji_id
            val tlColor: TLRPC.TL_peerColor = if (peerColor is TLRPC.TL_peerColor) {
                peerColor
            } else {
                TLRPC.TL_peerColor().apply {
                    this.color = color
                    this.background_emoji_id = backgroundEmojiId
                    flags = if (backgroundEmojiId != 0L) 3 else 1
                }
            }
            req.color = tlColor
            ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
                if (error != null) {
                    log("Error updating ${if (forProfile) "profile" else "name"} color: ${error.text}")
                    return@sendRequest
                }
                if (response != null) {
                    val config = UserConfig.getInstance(account)
                    val currentUser = config.currentUser
                    if (currentUser != null) {
                        var target = if (forProfile) currentUser.profile_color else currentUser.color
                        if (target == null) {
                            target = TLRPC.TL_peerColor()
                            if (forProfile) currentUser.profile_color = target else currentUser.color = target
                        }
                        target.color = tlColor.color
                        target.flags = target.flags or 1
                        if (tlColor.background_emoji_id != 0L) {
                            target.background_emoji_id = tlColor.background_emoji_id
                            target.flags = target.flags or 2
                        } else {
                            target.flags = target.flags and 2.inv()
                            target.background_emoji_id = 0
                        }
                        config.saveConfig(true)
                    }
                    log("${if (forProfile) "Profile" else "Name"} color updated successfully")
                    showSuccess(if (forProfile) "✅ Цвет профиля успешно скопирован!" else "✅ Цвет имени успешно скопирован!")
                }
            }
        } catch (t: Throwable) {
            log("Error copying ${if (forProfile) "profile" else "name"} color: ${t.message}")
        }
    }

    // ---------------------------------------------------------------- backup

    private fun backupProfileAsync(account: Int) {
        try {
            val config = UserConfig.getInstance(account)
            val currentUser = config.currentUser
            if (currentUser == null) {
                showError("Пользователь не найден")
                return
            }
            val controller = MessagesController.getInstance(account)
            val userFull = controller.getUserFull(config.clientUserId)
            val backupItems = ArrayList<String>()
            var firstName = ""
            var lastName = ""
            var bio = ""

            if (ExInuConfig.cpBackupName) {
                firstName = currentUser.first_name ?: ""
                lastName = currentUser.last_name ?: ""
                backupItems.add("имя")
                log("Backing up name: $firstName $lastName")
            }
            if (ExInuConfig.cpBackupBio && userFull != null) {
                bio = userFull.about ?: ""
                if (bio.isNotEmpty()) {
                    backupItems.add("биографию")
                    log("Backing up bio: ${bio.take(50)}...")
                } else {
                    log("No bio to backup")
                }
            }
            var emojiStatusJson = ""
            if (ExInuConfig.cpBackupEmojiStatus) {
                val data = JSONObject()
                val status = currentUser.emoji_status
                if (status is TLRPC.TL_emojiStatus) {
                    data.put("type", "TL_emojiStatus")
                    data.put("document_id", status.document_id)
                    data.put("until", status.until)
                    data.put("flags", status.flags)
                    backupItems.add("эмодзи-статус")
                    log("Backing up emoji status: $data")
                } else if (status is TLRPC.TL_emojiStatusCollectible) {
                    data.put("type", "TL_emojiStatusCollectible")
                    data.put("document_id", status.document_id)
                    data.put("collectible_id", status.collectible_id)
                    data.put("until", status.until)
                    data.put("flags", status.flags)
                    backupItems.add("эмодзи-статус")
                    log("Backing up emoji status: $data")
                } else {
                    data.put("type", "TL_emojiStatusEmpty")
                    log("No emoji status to backup")
                }
                emojiStatusJson = data.toString()
            }
            var nameColorJson = ""
            if (ExInuConfig.cpBackupNameColor && currentUser.color != null) {
                val data = JSONObject()
                data.put("color", currentUser.color.color)
                data.put("background_emoji_id", currentUser.color.background_emoji_id)
                nameColorJson = data.toString()
                backupItems.add("цвет имени")
                log("Backing up name color: $data")
            }
            var profileColorJson = ""
            if (ExInuConfig.cpBackupProfileColor && currentUser.profile_color != null) {
                val data = JSONObject()
                data.put("color", currentUser.profile_color.color)
                data.put("background_emoji_id", currentUser.profile_color.background_emoji_id)
                profileColorJson = data.toString()
                backupItems.add("цвет профиля")
                log("Backing up profile color: $data")
            }

            ExInuConfig.cpBackupFirstName = firstName
            ExInuConfig.cpBackupLastName = lastName
            ExInuConfig.cpBackupBioData = bio
            ExInuConfig.cpBackupEmojiStatusData = emojiStatusJson
            ExInuConfig.cpBackupNameColorData = nameColorJson
            ExInuConfig.cpBackupProfileColorData = profileColorJson
            ExInuConfig.cpBackupExists = true

            val backupSummary = if (backupItems.isNotEmpty()) "Сохранено: ${backupItems.joinToString(", ")}" else "Бекап создан"
            log(backupSummary)

            var avatarBackupNeeded = false
            if (ExInuConfig.cpBackupAvatar && currentUser.photo != null) {
                backupItems.add("обычная аватарка")
                log("Starting regular avatar backup...")
                backupAvatar(account, currentUser)
                avatarBackupNeeded = true
            } else if (currentUser.photo == null) {
                log("No regular avatar to backup")
            }
            if (ExInuConfig.cpBackupProfilePhoto && userFull?.profile_photo != null) {
                backupItems.add("основная аватарка")
                log("Starting profile photo backup...")
                savePhotoBackupData(userFull.profile_photo!!, "backup_profile_photo_data")
                avatarBackupNeeded = true
            } else {
                log("No profile photo to backup")
            }
            if (ExInuConfig.cpBackupPersonalPhoto && userFull?.personal_photo != null) {
                backupItems.add("личная аватарка")
                log("Starting personal photo backup...")
                savePhotoBackupData(userFull.personal_photo!!, "backup_personal_photo_data")
                avatarBackupNeeded = true
            } else {
                log("No personal photo to backup")
            }
            if (ExInuConfig.cpBackupFallbackPhoto && userFull?.fallback_photo != null) {
                backupItems.add("резервная аватарка")
                log("Starting fallback photo backup...")
                savePhotoBackupData(userFull.fallback_photo!!, "backup_fallback_photo_data")
                avatarBackupNeeded = true
            } else {
                log("No fallback photo to backup")
            }
            if (!avatarBackupNeeded) {
                showSuccess("✅ $backupSummary")
            }
        } catch (t: Throwable) {
            log("Error backing up profile: ${t.message}")
            showError("❌ Ошибка: ${t.message}")
        }
    }

    private fun savePhotoBackupData(photo: TLRPC.Photo, key: String) {
        try {
            val data = JSONObject()
            data.put("id", photo.id)
            data.put("access_hash", photo.access_hash)
            data.put("dc_id", photo.dc_id)
            when (key) {
                "backup_profile_photo_data" -> ExInuConfig.cpBackupProfilePhotoData = data.toString()
                "backup_personal_photo_data" -> ExInuConfig.cpBackupPersonalPhotoData = data.toString()
                else -> ExInuConfig.cpBackupFallbackPhotoData = data.toString()
            }
            log("Photo backup data saved ($key)")
        } catch (t: Throwable) {
            log("Error saving photo backup data: ${t.message}")
        }
    }

    private fun backupAvatar(account: Int, currentUser: TLRPC.User) {
        try {
            val controller = MessagesController.getInstance(account)
            val req = TLRPC.TL_photos_getUserPhotos()
            req.user_id = MessagesController.getInstance(account).getInputUser(currentUser)
            req.limit = 1
            req.offset = 0
            req.max_id = 0
            ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
                if (error != null) {
                    log("Error getting current user photos: ${error.text}")
                    showSuccess("✅ Бекап профиля создан!")
                    return@sendRequest
                }
                val photos = (response as? TLRPC.photos_Photos)?.photos
                if (!photos.isNullOrEmpty()) {
                    downloadBackupAvatar(account, photos[0])
                } else {
                    showSuccess("✅ Бекап профиля создан!")
                }
            }
        } catch (t: Throwable) {
            log("Error backing up avatar: ${t.message}")
            showSuccess("✅ Бекап профиля создан!")
        }
    }

    private fun downloadBackupAvatar(account: Int, photo: TLRPC.Photo) {
        try {
            val largest = largestSize(photo)
            if (largest == null) {
                showSuccess("✅ Бекап профиля создан!")
                return
            }
            val loc = TLRPC.TL_inputPhotoFileLocation()
            loc.id = photo.id
            loc.access_hash = photo.access_hash
            loc.file_reference = photo.file_reference
            loc.thumb_size = largest.type
            val req = TLRPC.TL_upload_getFile()
            req.location = loc
            req.offset = 0
            req.limit = 1024 * 1024
            ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
                if (error != null) {
                    log("Error downloading backup avatar: ${error.text}")
                    showSuccess("✅ Бекап профиля создан!")
                    return@sendRequest
                }
                val uploadFile = response as? TLRPC.upload_File
                if (uploadFile?.bytes != null) {
                    try {
                        val buffer = uploadFile.bytes.buffer
                        buffer.rewind()
                        val bytes = ByteArray(buffer.remaining())
                        buffer.get(bytes)
                        saveBackupAvatarToFile(bytes)
                    } catch (t: Throwable) {
                        log("Error processing backup avatar: ${t.message}")
                    }
                }
                showSuccess("✅ Бекап профиля создан!")
            }
        } catch (t: Throwable) {
            log("Error downloading backup avatar: ${t.message}")
            showSuccess("✅ Бекап профиля создан!")
        }
    }

    private fun saveBackupAvatarToFile(bytes: ByteArray) {
        try {
            val dir = File(AVATAR_DIR)
            if (!dir.exists()) dir.mkdirs()
            val file = File(BACKUP_AVATAR)
            FileOutputStream(file).use { it.write(bytes) }
            ExInuConfig.cpBackupAvatarPath = BACKUP_AVATAR
            log("Backup avatar saved to: $BACKUP_AVATAR")
        } catch (t: Throwable) {
            log("Error saving backup avatar to file: ${t.message}")
        }
    }

    private fun saveAvatarToDownload(bytes: ByteArray, avatarType: String) {
        try {
            if (bytes.size > MAX_AVATAR_BYTES) {
                log("Avatar file too large: ${bytes.size} bytes")
                showError("Аватарка слишком большая для сохранения")
                return
            }
            val dir = File(AVATAR_DIR)
            if (!dir.exists()) dir.mkdirs()
            val timestamp = System.currentTimeMillis() / 1000
            val prefix = when (avatarType) {
                "profile_photo" -> "copied_profile_photo"
                "personal_photo" -> "copied_personal_photo"
                "fallback_photo" -> "copied_fallback_photo"
                else -> "copied_avatar"
            }
            val file = File(dir, "${prefix}_$timestamp.jpg")
            FileOutputStream(file).use { it.write(bytes) }
            val sizeKb = bytes.size / 1024
            log("Copied $avatarType saved to: ${file.absolutePath} (size: ${sizeKb}KB)")
            val typeMessage = when (avatarType) {
                "profile_photo" -> "Основная аватарка"
                "personal_photo" -> "Личная аватарка"
                "fallback_photo" -> "Резервная аватарка"
                else -> "Обычная аватарка"
            }
            showSuccess("$typeMessage сохранена: ${prefix}_$timestamp.jpg (${sizeKb}KB)")
        } catch (t: Throwable) {
            log("Error saving copied $avatarType: ${t.message}")
            showError("Ошибка сохранения аватарки: ${t.message}")
        }
    }

    // ---------------------------------------------------------------- restore

    private fun restoreProfileAsync(account: Int) {
        try {
            if (!ExInuConfig.cpBackupExists) {
                showError("❌ Бекап профиля не найден")
                return
            }
            val firstName = ExInuConfig.cpBackupFirstName
            val lastName = ExInuConfig.cpBackupLastName
            var bio = ExInuConfig.cpBackupBioData
            val isPremium = UserConfig.getInstance(account).isPremium()
            val bioLimit = if (isPremium) 140 else 70
            if (bio.isNotEmpty() && bio.length > bioLimit) {
                val originalLength = bio.length
                bio = bio.substring(0, bioLimit)
                val premiumStatus = if (isPremium) "премиум" else "обычный"
                log("Restored bio truncated from $originalLength to $bioLimit characters ($premiumStatus account)")
                showSuccess("ℹ️ Биография при восстановлении обрезана до $bioLimit символов ($premiumStatus аккаунт)")
            } else if (bio.isNotEmpty()) {
                val premiumStatus = if (isPremium) "премиум" else "обычный"
                log("Restored bio fully (${bio.length} characters, $premiumStatus account limit: $bioLimit)")
            }
            updateProfile(account, firstName, lastName, bio, true)

            val emojiStatusJson = ExInuConfig.cpBackupEmojiStatusData
            log("Emoji status backup data: $emojiStatusJson")
            if (emojiStatusJson.isNotBlank()) restoreEmojiStatus(account, emojiStatusJson)
            else log("No emoji status backup found or backup is empty")

            val nameColorJson = ExInuConfig.cpBackupNameColorData
            if (nameColorJson.isNotBlank()) restoreColor(account, nameColorJson, false)
            val profileColorJson = ExInuConfig.cpBackupProfileColorData
            if (profileColorJson.isNotBlank()) restoreColor(account, profileColorJson, true)

            if (ExInuConfig.cpBackupAvatar) restoreAvatar(account)
            if (ExInuConfig.cpBackupProfilePhoto) restorePhotoLog("backup_profile_photo_data", "Profile photo")
            if (ExInuConfig.cpBackupPersonalPhoto) restorePhotoLog("backup_personal_photo_data", "Personal photo")
            if (ExInuConfig.cpBackupFallbackPhoto) restorePhotoLog("backup_fallback_photo_data", "Fallback photo")
        } catch (t: Throwable) {
            log("Error restoring profile: ${t.message}")
            showError("❌ Ошибка: ${t.message}")
        }
    }

    private fun restoreEmojiStatus(account: Int, json: String) {
        try {
            log("Restoring emoji status from: $json")
            val data = JSONObject(json)
            val status: TLRPC.EmojiStatus = if (data.optString("type") == "TL_emojiStatus" && data.optLong("document_id", 0) > 0) {
                TLRPC.TL_emojiStatus().apply {
                    document_id = data.optLong("document_id", 0)
                    flags = data.optInt("flags", 0)
                    val untilTime = data.optInt("until", 0)
                    if (untilTime > 0) {
                        flags = flags or 1
                        until = untilTime
                    }
                }
            } else {
                TLRPC.TL_emojiStatusEmpty()
            }
            val req = TL_account.updateEmojiStatus()
            req.emoji_status = status
            ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
                if (error != null) {
                    log("Error restoring emoji status: ${error.text}")
                    showError("Ошибка восстановления эмодзи-статуса: ${error.text}")
                    return@sendRequest
                }
                if (response != null) {
                    val config = UserConfig.getInstance(account)
                    config.currentUser?.emoji_status = status
                    config.saveConfig(true)
                    log("Emoji status restored successfully")
                    showSuccess("✅ Эмодзи-статус восстановлен!")
                }
            }
        } catch (t: Throwable) {
            log("Error restoring emoji status: ${t.message}")
            showError("Ошибка восстановления эмодзи-статуса: ${t.message}")
        }
    }

    private fun restoreColor(account: Int, json: String, forProfile: Boolean) {
        try {
            val data = JSONObject(json)
            val color = TLRPC.TL_peerColor()
            color.color = data.optInt("color", 0)
            color.background_emoji_id = data.optLong("background_emoji_id", 0)
            color.flags = 1
            if (color.background_emoji_id > 0) color.flags = color.flags or 2
            copyColor(account, color, forProfile)
        } catch (t: Throwable) {
            log("Error restoring color: ${t.message}")
        }
    }

    private fun restoreAvatar(account: Int) {
        try {
            val backupFile = ExInuConfig.cpBackupAvatarPath
            if (backupFile.isNullOrEmpty()) {
                showSuccess("✅ Профиль восстановлен из бекапа!")
                return
            }
            val file = File(backupFile)
            if (!file.exists()) {
                log("Backup avatar file not found: $backupFile")
                showSuccess("✅ Профиль восстановлен из бекапа!")
                return
            }
            val bytes = file.readBytes()
            runOnUi { setPhotoFromBytes(account, bytes, "avatar_restore") }
        } catch (t: Throwable) {
            log("Error restoring avatar: ${t.message}")
            showSuccess("✅ Профиль восстановлен из бекапа!")
        }
    }

    private fun restorePhotoLog(key: String, label: String) {
        val json = when (key) {
            "backup_profile_photo_data" -> ExInuConfig.cpBackupProfilePhotoData
            "backup_personal_photo_data" -> ExInuConfig.cpBackupPersonalPhotoData
            else -> ExInuConfig.cpBackupFallbackPhotoData
        }
        if (json.isBlank()) {
            log("No $label backup data found")
            return
        }
        try {
            val data = JSONObject(json)
            log("Restoring $label with ID: ${data.optLong("id")}")
            log("$label restore completed")
        } catch (t: Throwable) {
            log("Error restoring $label: ${t.message}")
        }
    }

    private fun runOnUi(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) block() else main.post { block() }
    }
}
