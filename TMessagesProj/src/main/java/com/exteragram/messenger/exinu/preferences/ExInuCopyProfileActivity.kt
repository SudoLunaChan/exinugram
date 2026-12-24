/*
 * ExInuGram: Copy Profile settings — native port of copyprofile.plugin.
 */

package com.exteragram.messenger.exinu.preferences

import android.view.View
import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.R
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import java.util.ArrayList

class ExInuCopyProfileActivity : ExInuHubActivity() {

    private enum class CpItem {
        COPY_NAME,
        COPY_BIO,
        COPY_EMOJI_STATUS,
        COPY_NAME_COLOR,
        COPY_PROFILE_COLOR,
        COPY_AVATAR,
        COPY_PROFILE_PHOTO,
        COPY_PERSONAL_PHOTO,
        COPY_FALLBACK_PHOTO,
        ENABLE_BACKUP,
        BACKUP_NAME,
        BACKUP_BIO,
        BACKUP_EMOJI_STATUS,
        BACKUP_NAME_COLOR,
        BACKUP_PROFILE_COLOR,
        BACKUP_AVATAR,
        BACKUP_PROFILE_PHOTO,
        BACKUP_PERSONAL_PHOTO,
        BACKUP_FALLBACK_PHOTO,
        SHOW_DETAILED_LOGS,
        AUTO_SAVE_AVATARS
    }

    override fun getTitle(): String = getString(R.string.ExinuCopyProfileTitle)

    private fun backupInfo(): String {
        if (!ExInuConfig.cpBackupExists) return getString(R.string.ExinuCopyProfileNoBackup)
        val name = (ExInuConfig.cpBackupFirstName + " " + ExInuConfig.cpBackupLastName).trim()
        return if (name.isEmpty()) getString(R.string.ExinuCopyProfileBackupSaved)
        else org.telegram.messenger.LocaleController.formatString(R.string.ExinuCopyProfileBackupSavedName, name)
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(banner(R.drawable.exinu_banner_marin_2, R.string.ExinuBannerCopyTitle, R.string.ExinuBannerCopySubtitle))

        items.add(UItem.asHeader(getString(R.string.ExinuCopyProfileSettingsHeader)))
        items.add(uCheck(CpItem.COPY_NAME, getString(R.string.ExinuCpCopyName), ExInuConfig.cpCopyName, linkAlias = "exinuCpCopyName"))
        items.add(uCheck(CpItem.COPY_BIO, getString(R.string.ExinuCpCopyBio), ExInuConfig.cpCopyBio, linkAlias = "exinuCpCopyBio"))
        items.add(uCheck(CpItem.COPY_EMOJI_STATUS, getString(R.string.ExinuCpCopyEmoji), ExInuConfig.cpCopyEmojiStatus, linkAlias = "exinuCpCopyEmoji"))
        items.add(uCheck(CpItem.COPY_NAME_COLOR, getString(R.string.ExinuCpCopyNameColor), ExInuConfig.cpCopyNameColor, linkAlias = "exinuCpCopyNameColor"))
        items.add(uCheck(CpItem.COPY_PROFILE_COLOR, getString(R.string.ExinuCpCopyProfileColor), ExInuConfig.cpCopyProfileColor, linkAlias = "exinuCpCopyProfileColor"))

        items.add(UItem.asHeader(getString(R.string.ExinuCopyProfileAvatarHeader)))
        items.add(uCheck(CpItem.COPY_AVATAR, getString(R.string.ExinuCpCopyAvatar), ExInuConfig.cpCopyAvatar, linkAlias = "exinuCpCopyAvatar"))
        items.add(uCheck(CpItem.COPY_PROFILE_PHOTO, getString(R.string.ExinuCpCopyProfilePhoto), ExInuConfig.cpCopyProfilePhoto, linkAlias = "exinuCpCopyProfilePhoto"))
        items.add(uCheck(CpItem.COPY_PERSONAL_PHOTO, getString(R.string.ExinuCpCopyPersonalPhoto), ExInuConfig.cpCopyPersonalPhoto, linkAlias = "exinuCpCopyPersonalPhoto"))
        items.add(uCheck(CpItem.COPY_FALLBACK_PHOTO, getString(R.string.ExinuCpCopyFallbackPhoto), ExInuConfig.cpCopyFallbackPhoto, linkAlias = "exinuCpCopyFallbackPhoto"))
        items.add(UItem.asShadow(getString(R.string.ExinuCopyProfileCommandHint)))

        items.add(UItem.asHeader(getString(R.string.ExinuCopyProfileBackupHeader)))
        items.add(
            uCheck(
                CpItem.ENABLE_BACKUP,
                getString(R.string.ExinuCpEnableBackup),
                ExInuConfig.cpEnableBackup,
                linkAlias = "exinuCpEnableBackup"
            )
        )
        if (ExInuConfig.cpEnableBackup) {
            items.add(uCheck(CpItem.BACKUP_NAME, getString(R.string.ExinuCpBackupName), ExInuConfig.cpBackupName, linkAlias = "exinuCpBackupName"))
            items.add(uCheck(CpItem.BACKUP_BIO, getString(R.string.ExinuCpBackupBio), ExInuConfig.cpBackupBio, linkAlias = "exinuCpBackupBio"))
            items.add(uCheck(CpItem.BACKUP_EMOJI_STATUS, getString(R.string.ExinuCpBackupEmoji), ExInuConfig.cpBackupEmojiStatus, linkAlias = "exinuCpBackupEmoji"))
            items.add(uCheck(CpItem.BACKUP_NAME_COLOR, getString(R.string.ExinuCpBackupNameColor), ExInuConfig.cpBackupNameColor, linkAlias = "exinuCpBackupNameColor"))
            items.add(uCheck(CpItem.BACKUP_PROFILE_COLOR, getString(R.string.ExinuCpBackupProfileColor), ExInuConfig.cpBackupProfileColor, linkAlias = "exinuCpBackupProfileColor"))
            items.add(uCheck(CpItem.BACKUP_AVATAR, getString(R.string.ExinuCpBackupAvatar), ExInuConfig.cpBackupAvatar, linkAlias = "exinuCpBackupAvatar"))
            items.add(uCheck(CpItem.BACKUP_PROFILE_PHOTO, getString(R.string.ExinuCpBackupProfilePhoto), ExInuConfig.cpBackupProfilePhoto, linkAlias = "exinuCpBackupProfilePhoto"))
            items.add(uCheck(CpItem.BACKUP_PERSONAL_PHOTO, getString(R.string.ExinuCpBackupPersonalPhoto), ExInuConfig.cpBackupPersonalPhoto, linkAlias = "exinuCpBackupPersonalPhoto"))
            items.add(uCheck(CpItem.BACKUP_FALLBACK_PHOTO, getString(R.string.ExinuCpBackupFallbackPhoto), ExInuConfig.cpBackupFallbackPhoto, linkAlias = "exinuCpBackupFallbackPhoto"))
            items.add(UItem.asShadow(backupInfo()))
        }

        items.add(UItem.asShadow(getString(R.string.ExinuCopyProfileBackupInfo)))
        items.add(UItem.asHeader(getString(R.string.ExinuCopyProfileAdditional)))
        items.add(
            uCheck(
                CpItem.SHOW_DETAILED_LOGS,
                getString(R.string.ExinuCpDetailedLogs),
                ExInuConfig.cpShowDetailedLogs,
                getString(R.string.ExinuCpDetailedLogsInfo),
                linkAlias = "exinuCpDetailedLogs"
            )
        )
        items.add(
            uCheck(
                CpItem.AUTO_SAVE_AVATARS,
                getString(R.string.ExinuCpAutoSaveAvatars),
                ExInuConfig.cpAutoSaveAvatars,
                getString(R.string.ExinuCpAutoSaveAvatarsInfo),
                linkAlias = "exinuCpAutoSaveAvatars"
            )
        )
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        when (item.id) {
            CpItem.COPY_NAME.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpCopyName = it }
            CpItem.COPY_BIO.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpCopyBio = it }
            CpItem.COPY_EMOJI_STATUS.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpCopyEmojiStatus = it }
            CpItem.COPY_NAME_COLOR.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpCopyNameColor = it }
            CpItem.COPY_PROFILE_COLOR.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpCopyProfileColor = it }
            CpItem.COPY_AVATAR.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpCopyAvatar = it }
            CpItem.COPY_PROFILE_PHOTO.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpCopyProfilePhoto = it }
            CpItem.COPY_PERSONAL_PHOTO.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpCopyPersonalPhoto = it }
            CpItem.COPY_FALLBACK_PHOTO.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpCopyFallbackPhoto = it }
            CpItem.ENABLE_BACKUP.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) {
                ExInuConfig.cpEnableBackup = it
                listView.adapter?.update(true)
            }
            CpItem.BACKUP_NAME.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpBackupName = it }
            CpItem.BACKUP_BIO.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpBackupBio = it }
            CpItem.BACKUP_EMOJI_STATUS.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpBackupEmojiStatus = it }
            CpItem.BACKUP_NAME_COLOR.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpBackupNameColor = it }
            CpItem.BACKUP_PROFILE_COLOR.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpBackupProfileColor = it }
            CpItem.BACKUP_AVATAR.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpBackupAvatar = it }
            CpItem.BACKUP_PROFILE_PHOTO.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpBackupProfilePhoto = it }
            CpItem.BACKUP_PERSONAL_PHOTO.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpBackupPersonalPhoto = it }
            CpItem.BACKUP_FALLBACK_PHOTO.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpBackupFallbackPhoto = it }
            CpItem.SHOW_DETAILED_LOGS.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpShowDetailedLogs = it }
            CpItem.AUTO_SAVE_AVATARS.ordinal + 1 -> toggleBooleanSettingAndRefresh(item) { ExInuConfig.cpAutoSaveAvatars = it }
        }
    }
}
