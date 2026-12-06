/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences.advanced;

import app.nimarkogram.messenger.AppConfig;

/**
 * Read-side accessors for the advanced settings that are consumed outside the
 * preferences UI. Keeping the keys and defaults here avoids scattering raw
 * preference lookups across Telegram's core classes.
 */
public final class AdvancedPrefs {

    private AdvancedPrefs() {
    }

    public static boolean get(String key, boolean def) {
        return AppConfig.getPreferences().getBoolean(key, def);
    }

    public static boolean chatReactions() {
        return get("chats_reactions", true);
    }

    public static boolean chatViewCounters() {
        return get("chats_view_counters", true);
    }

    public static boolean chatEditedIndicator() {
        return get("chats_edited_indicator", true);
    }

    public static boolean chatInlineButtons() {
        return get("chats_inline_buttons", true);
    }

    public static boolean chatPinnedBar() {
        return get("chats_pinned_bar", true);
    }

    public static boolean chatForwardHeader() {
        return get("chats_forward_header", true);
    }

    public static boolean chatAvatarRing() {
        return get("chats_avatar_ring", false);
    }

    public static boolean chatBubbleShadow() {
        return get("chats_bubble_shadow", true);
    }

    public static boolean chatBubbleGradient() {
        return get("chats_bubble_gradient", false);
    }

    public static boolean chatsRichCards() {
        return get("chats_rich_cards", true) && get("chats_link_preview_cards", true);
    }

    public static boolean chatCardButtons() {
        return get("chats_card_buttons", true) && chatInlineButtons();
    }

    public static boolean chatAvatarOnline() {
        return get("chats_avatar_online", true);
    }

    public static boolean chatVerifiedBadges() {
        return get("chats_verified_badges", true);
    }

    public static boolean notificationPreview() {
        return get("notif_preview", true) && !get("priv_hide_notification_text", false);
    }
}
