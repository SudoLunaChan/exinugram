/*
 * ExInuGram: spoiler messages from blocked users.
 * Adapted from Inugram's BlockedMessagesHelper (MIT, Copyright 2026 alina sireneva).
 */

package com.exteragram.messenger.exinu.security

import com.exteragram.messenger.exinu.ExInuConfig
import org.telegram.messenger.MessageObject
import org.telegram.messenger.MessagesController
import org.telegram.tgnet.TLRPC

object BlockedMessagesHelper {
    @JvmStatic
    fun isEnabled(): Boolean = ExInuConfig.spoilerBlockedMessages

    @JvmStatic
    fun ensureBlockedPeersLoaded(account: Int) {
        if (!isEnabled()) return
        val controller = MessagesController.getInstance(account)
        if (controller.totalBlockedCount == -1 && !controller.loadingBlockedPeers) {
            controller.getBlockedPeers(true)
        }
    }

    @JvmStatic
    fun shouldSpoil(messageObject: MessageObject?): Boolean =
        messageObject != null && isEnabled() && isBlockedMessage(messageObject)

    @JvmStatic
    fun checkBlockedEntities(
        messageObject: MessageObject?,
        original: ArrayList<TLRPC.MessageEntity>?
    ): ArrayList<TLRPC.MessageEntity>? {
        if (!shouldSpoil(messageObject)) return original
        val text = messageObject?.messageOwner?.message
        if (text.isNullOrEmpty()) return original
        val entities = if (original != null) ArrayList(original) else ArrayList()
        val spoiler = TLRPC.TL_messageEntitySpoiler()
        spoiler.offset = 0
        spoiler.length = text.length
        entities.add(spoiler)
        return entities
    }

    @JvmStatic
    fun checkBlockedEntities(messageObject: MessageObject?): ArrayList<TLRPC.MessageEntity>? =
        checkBlockedEntities(messageObject, messageObject?.messageOwner?.entities)

    private fun isBlockedMessage(messageObject: MessageObject): Boolean {
        if (messageObject.messageOwner == null || messageObject.storyItem != null) return false
        if (isBlockedPeer(messageObject, messageObject.fromChatId)) return true
        if (ExInuConfig.spoilerBlockedReplies && !messageObject.isOutOwner && isReplyToBlocked(messageObject)) return true
        val forwardedFrom = messageObject.messageOwner.fwd_from?.from_id ?: return false
        return isBlockedPeer(messageObject, MessageObject.getPeerId(forwardedFrom))
    }

    private fun isReplyToBlocked(messageObject: MessageObject): Boolean {
        val reply = messageObject.replyMessageObject
        if (reply != null && reply.messageOwner != null && reply.messageOwner !is TLRPC.TL_messageEmpty &&
            isBlockedPeer(messageObject, reply.fromChatId)
        ) {
            return true
        }
        val from = messageObject.messageOwner.reply_to?.reply_from?.from_id ?: return false
        return isBlockedPeer(messageObject, MessageObject.getPeerId(from))
    }

    private fun isBlockedPeer(messageObject: MessageObject, peerId: Long): Boolean {
        if (peerId == 0L || peerId == messageObject.dialogId) return false
        val account = messageObject.currentAccount
        val controller = MessagesController.getInstance(account)
        if (peerId > 0 && controller.getUser(peerId)?.bot == true) return false
        val userFull = if (peerId > 0) controller.getUserFull(peerId) else null
        return userFull?.blocked == true || controller.blockePeers.indexOfKey(peerId) >= 0
    }
}
