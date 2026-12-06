/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences.advanced;

import org.telegram.messenger.LiteMode;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.SaveToGallerySettingsHelper;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import app.nimarkogram.messenger.AppConfig;

/**
 * Registry of fine-grained options exposed by the advanced settings screens.
 * Each option owns its persistence through a {@link Binding}, so the UI never
 * has to know whether the value lives in AppConfig, SharedConfig or LiteMode.
 */
public final class AdvancedSettings {

    public enum Section {
        ACCOUNT, CHATS, PRIVACY, NOTIFICATIONS, DATA, FOLDERS, DEVICES, POWER, LANGUAGE, ADMIN
    }

    public interface Binding {
        boolean get();

        void set(boolean value);
    }

    public static final class Option {
        public final String key;
        public final Section section;
        public final int titleRes;
        public final int descRes;
        public final int iconRes;
        public final boolean defaultValue;
        private final Binding binding;

        private Option(String key, Section section, int titleRes, int descRes, int iconRes,
                       boolean defaultValue, Binding binding) {
            this.key = key;
            this.section = section;
            this.titleRes = titleRes;
            this.descRes = descRes;
            this.iconRes = iconRes;
            this.binding = binding;
            this.defaultValue = defaultValue;
        }

        public boolean get() {
            return binding.get();
        }

        public void set(boolean value) {
            binding.set(value);
        }
    }

    private static final Map<Section, List<Option>> BY_SECTION = new EnumMap<>(Section.class);
    private static final List<Option> ALL = new ArrayList<>();

    static {
        for (Section section : Section.values()) {
            BY_SECTION.put(section, new ArrayList<>());
        }
        registerAccount();
        registerChats();
        registerPrivacy();
        registerNotifications();
        registerData();
        registerFolders();
        registerDevices();
        registerPower();
        registerLanguage();
        registerAdmin();
        for (List<Option> options : BY_SECTION.values()) {
            ALL.addAll(options);
        }
    }

    private AdvancedSettings() {
    }

    public static List<Option> options(Section section) {
        List<Option> options = BY_SECTION.get(section);
        return options == null ? Collections.emptyList() : Collections.unmodifiableList(options);
    }

    public static List<Option> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static Option find(String key) {
        for (Option option : ALL) {
            if (option.key.equals(key)) {
                return option;
            }
        }
        return null;
    }

    public static int titleRes(Section section) {
        return switch (section) {
            case ACCOUNT -> R.string.NM_ADV_SectionAccount;
            case CHATS -> R.string.NM_ADV_SectionChats;
            case PRIVACY -> R.string.NM_ADV_SectionPrivacy;
            case NOTIFICATIONS -> R.string.NM_ADV_SectionNotifications;
            case DATA -> R.string.NM_ADV_SectionData;
            case FOLDERS -> R.string.NM_ADV_SectionFolders;
            case DEVICES -> R.string.NM_ADV_SectionDevices;
            case POWER -> R.string.NM_ADV_SectionPower;
            case LANGUAGE -> R.string.NM_ADV_SectionLanguage;
            case ADMIN -> R.string.NM_ADV_SectionAdmin;
        };
    }

    public static int iconRes(Section section) {
        return switch (section) {
            case ACCOUNT -> R.drawable.msg_settings_solar;
            case CHATS -> R.drawable.msg_msgbubble3_solar;
            case PRIVACY -> R.drawable.msg_secret_solar;
            case NOTIFICATIONS -> R.drawable.msg_notifications_solar;
            case DATA -> R.drawable.files_storage;
            case FOLDERS -> R.drawable.msg_folder_solar;
            case DEVICES -> R.drawable.msg_devices_solar;
            case POWER -> R.drawable.msg_speed_solar;
            case LANGUAGE -> R.drawable.msg_language_solar;
            case ADMIN -> R.drawable.msg_admins_solar;
        };
    }

    public static int summaryRes(Section section) {
        return R.string.NM_ADV_OpenDesc;
    }

    private static boolean snapshotDefault(String key, boolean fallback) {
        android.content.SharedPreferences prefs = AppConfig.getPreferences();
        String defaultKey = "_nimarko_adv_default_" + key;
        if (!prefs.contains(defaultKey)) {
            prefs.edit().putBoolean(defaultKey, fallback).apply();
            return fallback;
        }
        return prefs.getBoolean(defaultKey, fallback);
    }

    private static void add(Section section, String key, int titleRes, int descRes, int iconRes,
                            boolean defaultValue, BooleanSupplier get, Consumer<Boolean> set) {
        BY_SECTION.get(section).add(new Option(key, section, titleRes, descRes, iconRes, defaultValue, new Binding() {
            @Override
            public boolean get() {
                return get.getAsBoolean();
            }

            @Override
            public void set(boolean value) {
                set.accept(value);
                if ("priv_anti_screenshot".equals(key) || "priv_screen_capture".equals(key)) {
                    try {
                        org.telegram.ui.LaunchActivity.invalidateNimarkoSecureFlag();
                    } catch (Throwable ignored) {
                    }
                } else if ("priv_hide_last_seen".equals(key)) {
                    AdvancedPrivacy.applyLastSeen(value);
                } else if ("priv_block_unknown_calls".equals(key)) {
                    AdvancedPrivacy.applyUnknownCalls(value);
                } else if ("priv_sensitive".equals(key)) {
                    MessagesController.getInstance(UserConfig.selectedAccount).setContentSettings(!value);
                } else if ("priv_lock_background".equals(key)) {
                    if (value) {
                        int previous = SharedConfig.autoLockIn;
                        if (previous != 0) {
                            AppConfig.getEditor().putInt("nimarko_previous_auto_lock_in", previous).apply();
                        }
                        SharedConfig.autoLockIn = 0;
                    } else {
                        int previous = AppConfig.getPreferences().getInt("nimarko_previous_auto_lock_in", 60 * 60);
                        SharedConfig.autoLockIn = previous > 0 ? previous : 60 * 60;
                    }
                    SharedConfig.saveConfig();
                }
            }
        }));
    }

    private static void addPref(Section section, String key, int titleRes, int descRes, int iconRes, boolean def) {
        add(section, key, titleRes, descRes, iconRes, def,
                () -> AppConfig.getPreferences().getBoolean(key, def),
                value -> AppConfig.getEditor().putBoolean(key, value).apply());
    }

    private static void addApp(Section section, String key, int titleRes, int descRes, int iconRes, BooleanSupplier get, Runnable toggle) {
        add(section, key, titleRes, descRes, iconRes, snapshotDefault(key, get.getAsBoolean()), get, value -> {
            if (get.getAsBoolean() != value) {
                toggle.run();
            }
        });
    }

    private static void addShared(Section section, String key, int titleRes, int descRes, int iconRes, BooleanSupplier get, Consumer<Boolean> set) {
        add(section, key, titleRes, descRes, iconRes, snapshotDefault(key, get.getAsBoolean()), get, value -> {
            set.accept(value);
            SharedConfig.saveConfig();
        });
    }

    private static void addLite(Section section, String key, int titleRes, int descRes, int iconRes, int flag) {
        add(section, key, titleRes, descRes, iconRes, snapshotDefault(key, LiteMode.isEnabledSetting(flag)),
                () -> LiteMode.isEnabledSetting(flag),
                value -> LiteMode.toggleFlag(flag, value));
    }

    private static boolean savePhotosEnabled() {
        final int[] types = {
                SharedConfig.SAVE_TO_GALLERY_FLAG_PEER,
                SharedConfig.SAVE_TO_GALLERY_FLAG_GROUP,
                SharedConfig.SAVE_TO_GALLERY_FLAG_CHANNELS
        };
        for (int type : types) {
            SaveToGallerySettingsHelper.Settings settings = SaveToGallerySettingsHelper.getSettings(type);
            if (settings == null || !settings.savePhoto) {
                return false;
            }
        }
        return true;
    }

    private static void setSavePhotos(boolean value) {
        final int[] types = {
                SharedConfig.SAVE_TO_GALLERY_FLAG_PEER,
                SharedConfig.SAVE_TO_GALLERY_FLAG_GROUP,
                SharedConfig.SAVE_TO_GALLERY_FLAG_CHANNELS
        };
        for (int type : types) {
            SaveToGallerySettingsHelper.Settings settings = SaveToGallerySettingsHelper.getSettings(type);
            if (settings != null) {
                settings.savePhoto = value;
                SaveToGallerySettingsHelper.saveSettings(type);
            }
        }
    }

    private static void registerAccount() {
        Section s = Section.ACCOUNT;
        addPref(s, "acc_confirm_logout", R.string.NM_ADV_AccConfirmLogout, R.string.NM_ADV_AccConfirmLogout_Desc, R.drawable.msg_secret_solar, true);
        addApp(s, "acc_show_id", R.string.NM_ADV_AccShowId, R.string.NM_ADV_AccShowId_Desc, R.drawable.msg_info_solar,
                () -> AppConfig.showIDDC, AppConfig::toggleShowIDDC);
        addApp(s, "acc_show_accounts", R.string.NM_ADV_AccShowAccounts, R.string.NM_ADV_AccShowAccounts_Desc, R.drawable.msg_contacts_solar,
                () -> AppConfig.showAccounts, AppConfig::toggleShowAccounts);
        addApp(s, "acc_hide_premium", R.string.NM_ADV_AccHidePremium, R.string.NM_ADV_AccHidePremium_Desc, R.drawable.msg_gift_premium_solar,
                () -> AppConfig.disablePremiumStatuses, AppConfig::toggleDisablePremiumStatuses);
        addPref(s, "acc_hide_phone", R.string.NM_ADV_AccHidePhone, R.string.NM_ADV_AccHidePhone_Desc, R.drawable.msg_secret_solar, false);
        addPref(s, "acc_show_registration", R.string.NM_ADV_AccShowRegistration, R.string.NM_ADV_AccShowRegistration_Desc, R.drawable.msg_info_solar, true);
        addPref(s, "acc_quick_switch", R.string.NM_ADV_AccQuickSwitch, R.string.NM_ADV_AccQuickSwitch_Desc, R.drawable.msg_contacts_solar, true);
        addPref(s, "acc_auto_lock_switch", R.string.NM_ADV_AccAutoLockSwitch, R.string.NM_ADV_AccAutoLockSwitch_Desc, R.drawable.msg_secret_solar, false);
        addPref(s, "acc_hide_phone_groups", R.string.NM_ADV_AccHidePhoneGroups, R.string.NM_ADV_AccHidePhoneGroups_Desc, R.drawable.msg_groups_solar, false);
        addShared(s, "acc_email_login", R.string.NM_ADV_AccEmailLogin, R.string.NM_ADV_AccEmailLogin_Desc, R.drawable.msg_info_solar,
                () -> SharedConfig.hasEmailLogin, value -> SharedConfig.hasEmailLogin = value);
        addPref(s, "acc_confirm_delete", R.string.NM_ADV_AccConfirmDelete, R.string.NM_ADV_AccConfirmDelete_Desc, R.drawable.msg_secret_solar, true);
        addPref(s, "acc_exact_last_seen", R.string.NM_ADV_AccExactLastSeen, R.string.NM_ADV_AccExactLastSeen_Desc, R.drawable.msg_contacts_time_solar, false);
        addPref(s, "acc_hide_phone_search", R.string.NM_ADV_AccHidePhoneSearch, R.string.NM_ADV_AccHidePhoneSearch_Desc, R.drawable.msg_secret_solar, false);
    }

    private static void registerChats() {
        Section s = Section.CHATS;
        addApp(s, "chats_center_title", R.string.NM_ADV_ChatsCenterTitle, 0, R.drawable.msg_channel_solar,
                () -> AppConfig.centerChatTitle, AppConfig::toggleCenterChatTitle);
        addApp(s, "chats_hide_search", R.string.NM_ADV_ChatsHideSearch, 0, R.drawable.msg_search_solar,
                () -> AppConfig.hideSearchBar, AppConfig::toggleHideSearchBar);
        addApp(s, "chats_unread_badge", R.string.NM_ADV_ChatsUnreadBadge, 0, R.drawable.msg_archive_solar,
                () -> AppConfig.unreadBadgeOnBackButton, AppConfig::toggleUnreadBadgeOnBackButton);
        addApp(s, "chats_disable_swipe", R.string.NM_ADV_ChatsDisableSwipe, 0, R.drawable.msg_retry_solar,
                () -> AppConfig.disableSwipeToNext, AppConfig::toggleDisableSwipeToNext);
        addApp(s, "chats_disable_vibration", R.string.NM_ADV_ChatsDisableVibration, 0, R.drawable.msg_notifications_solar,
                () -> AppConfig.disableVibration, AppConfig::toggleDisableVibration);
        addApp(s, "chats_hide_mute", R.string.NM_ADV_ChatsHideMute, 0, R.drawable.msg_channel_solar,
                () -> AppConfig.hideMuteUnmuteButton, AppConfig::toggleHideMuteUnmuteButton);
        addApp(s, "chats_hide_send_as", R.string.NM_ADV_ChatsHideSendAs, 0, R.drawable.msg_channel_solar,
                () -> AppConfig.hideSendAsChannel, AppConfig::toggleHideSendAsChannel);
        addApp(s, "chats_large_photos", R.string.NM_ADV_ChatsLargePhotos, 0, R.drawable.msg_photos_solar,
                () -> AppConfig.largePhotos, AppConfig::toggleLargePhotos);
        addApp(s, "chats_auto_pause", R.string.NM_ADV_ChatsAutoPause, 0, R.drawable.msg_played,
                () -> AppConfig.autoPauseVideo, AppConfig::toggleAutoPauseVideo);
        addApp(s, "chats_auto_quote", R.string.NM_ADV_ChatsAutoQuote, 0, R.drawable.ng_create_quote_solar,
                () -> AppConfig.autoQuoteReplies, AppConfig::toggleAutoQuoteReplies);
        addApp(s, "chats_volume_video", R.string.NM_ADV_ChatsVolumeVideo, 0, R.drawable.msg_filled_data_videos_solar,
                () -> AppConfig.playVideoOnVolume, AppConfig::togglePlayVideoOnVolume);
        addApp(s, "chats_browser_shortcut", R.string.NM_ADV_ChatsBrowserShortcut, 0, R.drawable.msg_link_2_solar,
                () -> AppConfig.shortcutBrowser, AppConfig::toggleShortcutBrowser);
        addApp(s, "chats_delete_all_shortcut", R.string.NM_ADV_ChatsDeleteAllShortcut, 0, R.drawable.msg_delete_solar,
                () -> AppConfig.shortcutDeleteAll, AppConfig::toggleShortcutDeleteAll);
        addApp(s, "chats_show_seconds", R.string.NM_ADV_ChatsShowSeconds, 0, R.drawable.dialogs_sort_by_time_solar,
                () -> AppConfig.showSeconds, AppConfig::toggleShowSeconds);
        addApp(s, "chats_weekday", R.string.NM_ADV_ChatsWeekday, 0, R.drawable.dialogs_sort_by_time_solar,
                () -> AppConfig.weekdayNearDate, AppConfig::toggleWeekdayNearDate);
        addApp(s, "chats_online_groups", R.string.NM_ADV_ChatsOnlineGroups, 0, R.drawable.msg_groups_solar,
                () -> AppConfig.onlineIndicatorInGroups, AppConfig::toggleOnlineIndicatorInGroups);
        addApp(s, "chats_custom_saved", R.string.NM_ADV_ChatsCustomSaved, 0, R.drawable.msg_saved_solar,
                () -> AppConfig.customChatForSavedMessages, AppConfig::toggleCustomChatForSavedMessages);
        addApp(s, "chats_custom_wallpapers", R.string.NM_ADV_ChatsCustomWallpapers, 0, R.drawable.msg_photos_solar,
                () -> AppConfig.customWallpapers, AppConfig::toggleCustomWallpapers);
        addShared(s, "chats_bubbles", R.string.NM_ADV_ChatsBubbles, 0, R.drawable.msg_msgbubble3_solar,
                () -> SharedConfig.chatBubbles, value -> SharedConfig.chatBubbles = value);
        addShared(s, "chats_three_lines", R.string.NM_ADV_ChatsThreeLines, 0, R.drawable.msg_msgbubble3_solar,
                () -> SharedConfig.useThreeLinesLayout, value -> SharedConfig.useThreeLinesLayout = value);
        addShared(s, "chats_dialog_icons", R.string.NM_ADV_ChatsDialogIcons, 0, R.drawable.msg_info_solar,
                () -> SharedConfig.drawDialogIcons, value -> SharedConfig.drawDialogIcons = value);
        addShared(s, "chats_sort_contacts", R.string.NM_ADV_ChatsSortContacts, 0, R.drawable.msg_contacts_solar,
                () -> SharedConfig.sortContactsByName, value -> SharedConfig.sortContactsByName = value);
        addShared(s, "chats_sort_files", R.string.NM_ADV_ChatsSortFiles, 0, R.drawable.msg_download_solar,
                () -> SharedConfig.sortFilesByName, value -> SharedConfig.sortFilesByName = value);
        addShared(s, "chats_compact", R.string.NM_ADV_ChatsCompact, 0, R.drawable.msg_msgbubble3_solar,
                () -> SharedConfig.compactMode, value -> SharedConfig.compactMode = value);
        addShared(s, "chats_raise_speak", R.string.NM_ADV_ChatsRaiseSpeak, 0, R.drawable.msg_voice_phone_solar,
                () -> SharedConfig.raiseToSpeak, value -> SharedConfig.raiseToSpeak = value);
        addShared(s, "chats_raise_listen", R.string.NM_ADV_ChatsRaiseListen, 0, R.drawable.msg_voice_phone_solar,
                () -> SharedConfig.raiseToListen, value -> SharedConfig.raiseToListen = value);
        addShared(s, "chats_next_media", R.string.NM_ADV_ChatsNextMedia, 0, R.drawable.msg_played,
                () -> SharedConfig.nextMediaTap, value -> SharedConfig.nextMediaTap = value);
        addPref(s, "chats_rich_cards", R.string.NM_ADV_ChatsRichCards, R.string.NM_ADV_ChatsRichCards_Desc, R.drawable.msg_link_2_solar, true);
        addPref(s, "chats_card_buttons", R.string.NM_ADV_ChatsCardButtons, R.string.NM_ADV_ChatsCardButtons_Desc, R.drawable.msg_link_1_solar, true);
        addPref(s, "chats_card_logo", R.string.NM_ADV_ChatsCardLogo, R.string.NM_ADV_ChatsCardLogo_Desc, R.drawable.msg_info_solar, true);
        addPref(s, "chats_card_compact", R.string.NM_ADV_ChatsCardCompact, R.string.NM_ADV_ChatsCardCompact_Desc, R.drawable.msg_link_2_solar, false);
        addPref(s, "chats_bubble_shadow", R.string.NM_ADV_ChatsBubbleShadow, 0, R.drawable.msg_msgbubble3_solar, true);
        addPref(s, "chats_bubble_gradient", R.string.NM_ADV_ChatsBubbleGradient, 0, R.drawable.msg_msgbubble3_solar, false);
        addPref(s, "chats_bubble_radius_large", R.string.NM_ADV_ChatsBubbleRadius, 0, R.drawable.msg_msgbubble3_solar, false);
        addPref(s, "chats_avatar_online", R.string.NM_ADV_ChatsAvatarOnline, 0, R.drawable.msg_contacts_solar, true);
        addPref(s, "chats_avatar_ring", R.string.NM_ADV_ChatsAvatarRing, 0, R.drawable.msg_contacts_solar, false);
        addPref(s, "chats_verified_badges", R.string.NM_ADV_ChatsVerified, 0, R.drawable.verified_profile_solar, true);
        addPref(s, "chats_profile_badges", R.string.NM_ADV_ChatsBadges, 0, R.drawable.msg_info_solar, true);
        addPref(s, "chats_reactions", R.string.NM_ADV_ChatsReactions, 0, R.drawable.msg_reactions_solar, true);
        addPref(s, "chats_replies", R.string.NM_ADV_ChatsReplies, 0, R.drawable.msg_reply_solar, true);
        addPref(s, "chats_forward_header", R.string.NM_ADV_ChatsForward, 0, R.drawable.forwards_solar, true);
        addPref(s, "chats_edited_indicator", R.string.NM_ADV_ChatsEdit, 0, R.drawable.msg_edit_solar, true);
        addPref(s, "chats_view_counters", R.string.NM_ADV_ChatsViews, 0, R.drawable.msg_views_solar, true);
        addPref(s, "chats_self_destruct", R.string.NM_ADV_ChatsTimer, 0, R.drawable.input_schedule_solar, true);
        addPref(s, "chats_pinned_bar", R.string.NM_ADV_ChatsPin, 0, R.drawable.msg_pin_solar, true);
        addPref(s, "chats_inline_buttons", R.string.NM_ADV_ChatsButtons, 0, R.drawable.msg_link_2_solar, true);
        addPref(s, "chats_quote_style", R.string.NM_ADV_ChatsQuote, 0, R.drawable.ng_create_quote_solar, true);
        addPref(s, "chats_link_preview_cards", R.string.NM_ADV_ChatsLinkPreview, 0, R.drawable.msg_link_1_solar, true);
        addApp(s, "chats_sticker_time", R.string.NM_ADV_ChatsStickerTime, 0, R.drawable.msg_sticker_solar,
                () -> !AppConfig.hideStickerTime, AppConfig::toggleHideStickerTime);
        addApp(s, "chats_animate_emoji", R.string.NM_ADV_ChatsAnimateEmoji, 0, R.drawable.input_smile_solar,
                () -> !AppConfig.disablePremStickAnim, AppConfig::toggleDisablePremStickAnim);
        addApp(s, "chats_animate_stickers", R.string.NM_ADV_ChatsAnimateStickers, 0, R.drawable.msg_sticker_solar,
                () -> !AppConfig.disablePremStickAutoPlay, AppConfig::toggleDisablePremStickAutoPlay);
        addPref(s, "chats_round_media", R.string.NM_ADV_ChatsRoundMedia, 0, R.drawable.msg_round_file_solar, true);
        addLite(s, "chats_auto_gif", R.string.NM_ADV_ChatsAutoGif, 0, R.drawable.msg_gif_solar, LiteMode.FLAG_AUTOPLAY_GIFS);
        addLite(s, "chats_auto_video", R.string.NM_ADV_ChatsAutoVideo, 0, R.drawable.input_video_solar, LiteMode.FLAG_AUTOPLAY_VIDEOS);
        add(s, "chats_save_photos", R.string.NM_ADV_ChatsSavePhotos, 0, R.drawable.msg_photos_solar,
                snapshotDefault("chats_save_photos", false), AdvancedSettings::savePhotosEnabled, AdvancedSettings::setSavePhotos);
        addPref(s, "chats_quick_actions", R.string.NM_ADV_ChatsQuickActions, 0, R.drawable.msg_reactions_solar, true);
    }

    private static void registerPrivacy() {
        Section s = Section.PRIVACY;
        addApp(s, "priv_system_passcode", R.string.NM_ADV_PrivSystemPasscode, 0, R.drawable.msg_secret_solar,
                () -> AppConfig.allowSystemPasscode, AppConfig::toggleAllowSystemPasscode);
        addApp(s, "priv_bio_chat", R.string.NM_ADV_PrivBioChat, 0, R.drawable.msg_secret_solar,
                () -> AppConfig.askBiometricsToOpenChat, AppConfig::toggleAskBiometricsToOpenChat);
        addApp(s, "priv_bio_saved", R.string.NM_ADV_PrivBioSaved, 0, R.drawable.msg_saved_solar,
                () -> AppConfig.askBiometricsToOpenSavedMessages, AppConfig::toggleAskBiometricsToOpenSavedMessages);
        addApp(s, "priv_bio_archive", R.string.NM_ADV_PrivBioArchive, 0, R.drawable.msg_archive_solar,
                () -> AppConfig.askBiometricsToOpenArchive, AppConfig::toggleAskBiometricsToOpenArchive);
        addApp(s, "priv_bio_encrypted", R.string.NM_ADV_PrivBioEncrypted, 0, R.drawable.msg_secret_solar,
                () -> AppConfig.askBiometricsToOpenEncrypted, AppConfig::toggleAskBiometricsToOpenEncrypted);
        addApp(s, "priv_pass_delete", R.string.NM_ADV_PrivPassDelete, 0, R.drawable.msg_delete_solar,
                () -> AppConfig.askPasscodeBeforeDelete, AppConfig::toggleAskPasscodeBeforeDelete);
        addApp(s, "priv_bio_delete", R.string.NM_ADV_PrivBioDelete, 0, R.drawable.msg_delete_solar,
                () -> AppConfig.askBiometricsBeforeDelete, AppConfig::toggleAskBiometricsBeforeDelete);
        addApp(s, "priv_hide_archive", R.string.NM_ADV_PrivHideArchive, 0, R.drawable.msg_archive_solar,
                () -> AppConfig.hideArchiveFromChatsList, AppConfig::toggleHideArchiveFromChatsList);
        addApp(s, "priv_hide_stories", R.string.NM_ADV_PrivHideStories, 0, R.drawable.msg_archive_stories,
                () -> AppConfig.hideArchivedStories, AppConfig::toggleHideArchivedStories);
        addApp(s, "priv_delete_for_all", R.string.NM_ADV_PrivDeleteForAll, 0, R.drawable.msg_delete_solar,
                () -> AppConfig.deleteForAll, AppConfig::toggleDeleteForAll);
        addShared(s, "priv_screen_capture", R.string.NM_ADV_PrivScreenCapture, 0, R.drawable.msg_photos_solar,
                () -> SharedConfig.allowScreenCapture, value -> SharedConfig.allowScreenCapture = value);
        addPref(s, "priv_hide_last_seen", R.string.NM_ADV_PrivHideLastSeen, 0, R.drawable.msg_contacts_time_solar, false);
        addPref(s, "priv_hide_online", R.string.NM_ADV_PrivHideOnline, 0, R.drawable.msg_contacts_solar, false);
        addPref(s, "priv_hide_read", R.string.NM_ADV_PrivHideRead, 0, R.drawable.msg_played, false);
        addPref(s, "priv_hide_typing", R.string.NM_ADV_PrivHideTyping, 0, R.drawable.msg_edit_solar, false);
        addPref(s, "priv_anti_screenshot", R.string.NM_ADV_PrivAntiScreenshot, 0, R.drawable.msg_secret_solar, false);
        addPref(s, "priv_sensitive", R.string.NM_ADV_PrivSensitive, 0, R.drawable.msg_info_solar, true);
        addPref(s, "priv_hide_notification_text", R.string.NM_ADV_PrivHideNotificationText, 0, R.drawable.msg_notifications_solar, false);
        addPref(s, "priv_block_unknown_calls", R.string.NM_ADV_PrivBlockUnknownCalls, 0, R.drawable.msg_calls_solar, false);
        addPref(s, "priv_lock_background", R.string.NM_ADV_PrivLockBackground, 0, R.drawable.msg_secret_solar, false);
        addApp(s, "priv_hide_forward", R.string.NM_ADV_PrivHideForward, 0, R.drawable.forwards_solar,
                () -> AppConfig.forwardWithoutAuthor, AppConfig::toggleForwardWithoutAuthor);
    }

    private static void registerNotifications() {
        Section s = Section.NOTIFICATIONS;
        addApp(s, "notif_inapp", R.string.NM_ADV_NotifInApp, 0, R.drawable.msg_notifications_solar,
                () -> AppConfig.inAppNotifications, AppConfig::toggleInAppNotifications);
        addApp(s, "notif_silence", R.string.NM_ADV_NotifSilence, 0, R.drawable.msg_notifications_solar,
                () -> AppConfig.silenceNonContacts, AppConfig::toggleSilenceNonContacts);
        addApp(s, "notif_resident", R.string.NM_ADV_NotifResident, 0, R.drawable.msg_notifications_solar,
                () -> AppConfig.residentNotification, AppConfig::toggleResidentNotification);
        addApp(s, "notif_reactions", R.string.NM_ADV_NotifReactions, 0, R.drawable.msg_reactions_solar,
                () -> AppConfig.notificationReactions, AppConfig::toggleNotificationReactions);
        addApp(s, "notif_hide_stories", R.string.NM_ADV_NotifHideStories, 0, R.drawable.msg_archive_stories,
                () -> AppConfig.hideStories, AppConfig::toggleHideStories);
        addShared(s, "notif_all_accounts", R.string.NM_ADV_NotifAllAccounts, 0, R.drawable.msg_contacts_solar,
                () -> SharedConfig.showNotificationsForAllAccounts, value -> SharedConfig.showNotificationsForAllAccounts = value);
        addApp(s, "notif_disable_reaction_anim", R.string.NM_ADV_NotifDisableReactionAnim, 0, R.drawable.msg_reactions_solar,
                () -> AppConfig.disableReactionAnim, AppConfig::toggleDisableReactionAnim);
        addApp(s, "notif_disable_reaction_overlay", R.string.NM_ADV_NotifDisableReactionOverlay, 0, R.drawable.msg_reactions_solar,
                () -> AppConfig.disableReactionsOverlay, AppConfig::toggleDisableReactionsOverlay);
        addApp(s, "notif_save_for", R.string.NM_ADV_NotifSaveFor, 0, R.drawable.msg_saved_solar,
                () -> AppConfig.showSaveForNotifications, AppConfig::toggleShowSaveForNotifications);
        addPref(s, "notif_preview", R.string.NM_ADV_NotifPreview, 0, R.drawable.msg_notifications_solar, true);
        addPref(s, "notif_grouping", R.string.NM_ADV_NotifGrouping, 0, R.drawable.msg_notifications_solar, true);
        addPref(s, "notif_quiet_hours", R.string.NM_ADV_NotifQuietHours, 0, R.drawable.dialogs_sort_by_time_solar, false);
        addPref(s, "notif_repeat", R.string.NM_ADV_NotifRepeat, 0, R.drawable.msg_retry_solar, false);
        addPref(s, "notif_led", R.string.NM_ADV_NotifLed, 0, R.drawable.msg_notifications_solar, true);
        addPref(s, "notif_sound_chats", R.string.NM_ADV_NotifSoundChats, 0, R.drawable.calls_menu_speaker_solar, true);
        addPref(s, "notif_vibrate_chats", R.string.NM_ADV_NotifVibrateChats, 0, R.drawable.msg_notifications_solar, true);
        addPref(s, "notif_priority", R.string.NM_ADV_NotifPriority, 0, R.drawable.msg_notifications_solar, false);
        addPref(s, "notif_stories_sound", R.string.NM_ADV_NotifStoriesSound, 0, R.drawable.msg_archive_stories, true);
        addPref(s, "notif_inapp_preview", R.string.NM_ADV_NotifInAppPreview, 0, R.drawable.msg_played, true);
    }

    private static void registerData() {
        Section s = Section.DATA;
        addApp(s, "data_media_auto", R.string.NM_ADV_DataMediaAuto, 0, R.drawable.msg_download_solar,
                () -> AppConfig.nimarkoMediaAuto, AppConfig::toggleNimarkoMediaAuto);
        addApp(s, "data_yt_ask", R.string.NM_ADV_DataYtAsk, 0, R.drawable.msg_download_solar,
                () -> AppConfig.nimarkoMediaYtAsk, AppConfig::toggleNimarkoMediaYtAsk);
        addShared(s, "data_save_incoming", R.string.NM_ADV_DataSaveIncoming, 0, R.drawable.msg_photos_solar,
                () -> SharedConfig.saveIncomingPhotos, value -> SharedConfig.saveIncomingPhotos = value);
        addShared(s, "data_stream", R.string.NM_ADV_DataStream, 0, R.drawable.msg_filled_data_videos_solar,
                () -> SharedConfig.streamMedia, value -> SharedConfig.streamMedia = value);
        addShared(s, "data_stream_all_video", R.string.NM_ADV_DataStreamAllVideo, 0, R.drawable.msg_filled_data_videos_solar,
                () -> SharedConfig.streamAllVideo, value -> SharedConfig.streamAllVideo = value);
        addShared(s, "data_stream_mkv", R.string.NM_ADV_DataStreamMkv, 0, R.drawable.msg_filled_data_videos_solar,
                () -> SharedConfig.streamMkv, value -> SharedConfig.streamMkv = value);
        addShared(s, "data_save_stream", R.string.NM_ADV_DataSaveStream, 0, R.drawable.msg_download_solar,
                () -> SharedConfig.saveStreamMedia, value -> SharedConfig.saveStreamMedia = value);
        addShared(s, "data_photo_hq", R.string.NM_ADV_DataPhotoHQ, 0, R.drawable.msg_photos_solar,
                () -> SharedConfig.photoHighQualityDefault, value -> SharedConfig.photoHighQualityDefault = value);
        addShared(s, "data_photo_live", R.string.NM_ADV_DataPhotoLive, 0, R.drawable.msg_photos_solar,
                () -> SharedConfig.photoLiveDefault, value -> SharedConfig.photoLiveDefault = value);
        addShared(s, "data_no_manage_ask", R.string.NM_ADV_DataNoManageAsk, 0, R.drawable.files_storage,
                () -> SharedConfig.dontAskManageStorage, value -> SharedConfig.dontAskManageStorage = value);
        addApp(s, "data_upload_boost", R.string.NM_ADV_DataUploadBoost, 0, R.drawable.msg_speed_solar,
                () -> AppConfig.uploadSpeedBoost, AppConfig::toggleUploadSpeedBoost);
        addApp(s, "data_slow_network", R.string.NM_ADV_DataSlowNetwork, 0, R.drawable.msg_speed_solar,
                () -> AppConfig.slowNetworkMode, AppConfig::toggleSlowNetworkMode);
        addPref(s, "data_auto_photos", R.string.NM_ADV_DataAutoPhotos, 0, R.drawable.msg_photos_solar, true);
        addPref(s, "data_auto_videos", R.string.NM_ADV_DataAutoVideos, 0, R.drawable.msg_filled_data_videos_solar, true);
        addPref(s, "data_auto_files", R.string.NM_ADV_DataAutoFiles, 0, R.drawable.msg_download_solar, true);
        addPref(s, "data_saver", R.string.NM_ADV_DataSaver, 0, R.drawable.msg_speed_solar, false);
        addPref(s, "data_auto_clean", R.string.NM_ADV_DataAutoClean, 0, R.drawable.msg_delete_solar, true);
        addPref(s, "data_keep_media_logout", R.string.NM_ADV_DataKeepMediaLogout, 0, R.drawable.files_storage, false);
        addPref(s, "data_cache_limit", R.string.NM_ADV_DataCacheLimit, 0, R.drawable.files_storage, false);
        addPref(s, "data_wifi_only", R.string.NM_ADV_DataWifiOnly, 0, R.drawable.msg_speed_solar, false);
    }

    private static void registerFolders() {
        Section s = Section.FOLDERS;
        addApp(s, "fold_swipe", R.string.NM_ADV_FoldSwipe, 0, R.drawable.msg_folder_solar,
                () -> AppConfig.folderSwipeEnabled, AppConfig::toggleFolderSwipeEnabled);
        addApp(s, "fold_name_header", R.string.NM_ADV_FoldNameHeader, 0, R.drawable.msg_folder_solar,
                () -> AppConfig.folderNameInHeader, AppConfig::toggleFolderNameInHeader);
        addApp(s, "fold_bottom", R.string.NM_ADV_FoldBottom, 0, R.drawable.msg_folder_solar,
                () -> AppConfig.foldersAtBottom, AppConfig::toggleFoldersAtBottom);
        addApp(s, "fold_hide_all", R.string.NM_ADV_FoldHideAll, 0, R.drawable.msg_folders_archive_solar,
                () -> AppConfig.tabsHideAllChats, AppConfig::toggleTabsHideAllChats);
        addApp(s, "fold_no_unread", R.string.NM_ADV_FoldNoUnread, 0, R.drawable.msg_folders_read_solar,
                () -> AppConfig.tabsNoUnread, AppConfig::toggleTabsNoUnread);
        addApp(s, "fold_stroke", R.string.NM_ADV_FoldStroke, 0, R.drawable.msg_folder_solar,
                () -> AppConfig.tabStyleStroke, AppConfig::toggleTabStyleStroke);
        addApp(s, "fold_show_tabs", R.string.NM_ADV_FoldShowTabs, 0, R.drawable.msg_folder_solar,
                () -> AppConfig.showMainTabs, AppConfig::toggleShowMainTabs);
        addApp(s, "fold_titles", R.string.NM_ADV_FoldTitles, 0, R.drawable.msg_folder_solar,
                () -> AppConfig.showMainTabsTitle, AppConfig::toggleShowMainTabsTitle);
        addApp(s, "fold_swipe_settings", R.string.NM_ADV_FoldSwipeSettings, 0, R.drawable.msg_settings_solar,
                () -> AppConfig.openSettingsBySwipe, AppConfig::toggleOpenSettingsBySwipe);
        addApp(s, "fold_search_chats", R.string.NM_ADV_FoldSearchChats, 0, R.drawable.msg_search_solar,
                () -> AppConfig.mainTabsForceOpenChats, AppConfig::toggleMainTabsForceOpenChats);
        addShared(s, "fold_forum_tabs", R.string.NM_ADV_FoldForumTabs, 0, R.drawable.msg_groups_solar,
                () -> SharedConfig.forceForumTabs, value -> SharedConfig.forceForumTabs = value);
        addShared(s, "fold_archive_hidden", R.string.NM_ADV_FoldArchiveHidden, 0, R.drawable.msg_archive_solar,
                () -> SharedConfig.archiveHidden, value -> SharedConfig.archiveHidden = value);
        addPref(s, "fold_tags", R.string.NM_ADV_FoldTags, 0, R.drawable.msg_folder_solar, true);
        addPref(s, "fold_badges", R.string.NM_ADV_FoldBadges, 0, R.drawable.msg_folders_read_solar, true);
        addPref(s, "fold_icons_only", R.string.NM_ADV_FoldIconsOnly, 0, R.drawable.msg_folder_solar, false);
        addPref(s, "fold_collapse_empty", R.string.NM_ADV_FoldCollapseEmpty, 0, R.drawable.msg_folder_solar, false);
        addPref(s, "fold_remember", R.string.NM_ADV_FoldRemember, 0, R.drawable.msg_folder_solar, true);
        addPref(s, "fold_unread_first", R.string.NM_ADV_FoldUnreadFirst, 0, R.drawable.msg_folders_read_solar, false);
    }

    private static void registerDevices() {
        Section s = Section.DEVICES;
        addPref(s, "dev_confirm_terminate", R.string.NM_ADV_DevConfirmTerminate, R.string.NM_ADV_DevConfirmTerminate_Desc, R.drawable.msg_devices_solar, true);
        addPref(s, "dev_show_ip", R.string.NM_ADV_DevShowIp, 0, R.drawable.msg_devices_solar, true);
        addPref(s, "dev_show_location", R.string.NM_ADV_DevShowLocation, 0, R.drawable.msg_devices_solar, true);
        addPref(s, "dev_show_version", R.string.NM_ADV_DevShowVersion, 0, R.drawable.msg_info_solar, true);
        addPref(s, "dev_show_last_active", R.string.NM_ADV_DevShowLastActive, 0, R.drawable.dialogs_sort_by_time_solar, true);
        addPref(s, "dev_sort_active", R.string.NM_ADV_DevSortActive, 0, R.drawable.msg_devices_solar, false);
        addPref(s, "dev_hide_current", R.string.NM_ADV_DevHideCurrent, 0, R.drawable.msg_devices_solar, false);
        addPref(s, "dev_warn_new_login", R.string.NM_ADV_DevWarnNewLogin, 0, R.drawable.msg_notifications_solar, true);
        addPref(s, "dev_auto_refresh", R.string.NM_ADV_DevAutoRefresh, 0, R.drawable.msg_retry_solar, true);
        addPref(s, "dev_qr_login", R.string.NM_ADV_DevQrLogin, 0, R.drawable.msg_qrcode_solar, true);
        addPref(s, "dev_passkey_login", R.string.NM_ADV_DevPasskeyLogin, 0, R.drawable.msg_secret_solar, true);
        addPref(s, "dev_terminate_inactive", R.string.NM_ADV_DevTerminateInactive, 0, R.drawable.msg_delete_solar, false);
        addPref(s, "dev_notify_termination", R.string.NM_ADV_DevNotifyTermination, 0, R.drawable.msg_notifications_solar, true);
        addPref(s, "dev_show_model", R.string.NM_ADV_DevShowModel, 0, R.drawable.msg_devices_solar, true);
        addPref(s, "dev_show_official", R.string.NM_ADV_DevShowOfficial, 0, R.drawable.msg_devices_solar, true);
        addPref(s, "dev_compact", R.string.NM_ADV_DevCompact, 0, R.drawable.msg_devices_solar, false);
        addPref(s, "dev_current_first", R.string.NM_ADV_DevCurrentFirst, 0, R.drawable.msg_devices_solar, false);
    }

    private static void registerPower() {
        Section s = Section.POWER;
        addLite(s, "power_stickers", R.string.NM_ADV_PowerStickers, 0, R.drawable.msg_sticker_solar, LiteMode.FLAGS_ANIMATED_STICKERS);
        addLite(s, "power_emoji", R.string.NM_ADV_PowerEmoji, 0, R.drawable.input_smile_solar, LiteMode.FLAGS_ANIMATED_EMOJI);
        addLite(s, "power_chat_background", R.string.NM_ADV_PowerChatBackground, 0, R.drawable.msg_photos_solar, LiteMode.FLAG_CHAT_BACKGROUND);
        addLite(s, "power_chat_spoiler", R.string.NM_ADV_PowerChatSpoiler, 0, R.drawable.msg_secret_solar, LiteMode.FLAG_CHAT_SPOILER);
        addLite(s, "power_chat_blur", R.string.NM_ADV_PowerChatBlur, 0, R.drawable.msg_photos_solar, LiteMode.FLAG_CHAT_BLUR);
        addLite(s, "power_chat_scale", R.string.NM_ADV_PowerChatScale, 0, R.drawable.msg_photos_solar, LiteMode.FLAG_CHAT_SCALE);
        addLite(s, "power_chat_thanos", R.string.NM_ADV_PowerChatThanos, 0, R.drawable.msg_delete_solar, LiteMode.FLAG_CHAT_THANOS);
        addLite(s, "power_liquid_glass", R.string.NM_ADV_PowerLiquidGlass, 0, R.drawable.msg_theme_solar, LiteMode.FLAG_LIQUID_GLASS);
        addLite(s, "power_calls", R.string.NM_ADV_PowerCalls, 0, R.drawable.msg_calls_solar, LiteMode.FLAG_CALLS_ANIMATIONS);
        addLite(s, "power_autoplay_video", R.string.NM_ADV_PowerAutoplayVideo, 0, R.drawable.msg_filled_data_videos_solar, LiteMode.FLAG_AUTOPLAY_VIDEOS);
        addLite(s, "power_autoplay_gif", R.string.NM_ADV_PowerAutoplayGif, 0, R.drawable.msg_gif_solar, LiteMode.FLAG_AUTOPLAY_GIFS);
        addLite(s, "power_particles", R.string.NM_ADV_PowerParticles, 0, R.drawable.ng_animated_ic_rating_star_solar, LiteMode.FLAG_PARTICLES);
        addShared(s, "power_pause_music_record", R.string.NM_ADV_PowerPauseMusicRecord, 0, R.drawable.msg_voice_phone_solar,
                () -> SharedConfig.pauseMusicOnRecord, value -> SharedConfig.pauseMusicOnRecord = value);
        addShared(s, "power_pause_music_media", R.string.NM_ADV_PowerPauseMusicMedia, 0, R.drawable.msg_voice_phone_solar,
                () -> SharedConfig.pauseMusicOnMedia, value -> SharedConfig.pauseMusicOnMedia = value);
        addShared(s, "power_voice_effects", R.string.NM_ADV_PowerVoiceEffects, 0, R.drawable.msg_voice_phone_solar,
                () -> SharedConfig.disableVoiceAudioEffects, value -> SharedConfig.disableVoiceAudioEffects = value);
        addShared(s, "power_new_blur", R.string.NM_ADV_PowerNewBlur, 0, R.drawable.msg_photos_solar,
                () -> SharedConfig.useNewBlur, value -> SharedConfig.useNewBlur = value);
        addShared(s, "power_photo_blur", R.string.NM_ADV_PowerPhotoBlur, 0, R.drawable.msg_photos_solar,
                () -> SharedConfig.photoViewerBlur, value -> SharedConfig.photoViewerBlur = value);
        addShared(s, "power_stories_surface", R.string.NM_ADV_PowerStoriesSurface, 0, R.drawable.msg_archive_stories,
                () -> SharedConfig.useSurfaceInStories, value -> SharedConfig.useSurfaceInStories = value);
        addShared(s, "power_action_bar_shadow", R.string.NM_ADV_PowerActionBarShadow, 0, R.drawable.msg_theme_solar,
                () -> SharedConfig.drawActionBarShadow, value -> SharedConfig.drawActionBarShadow = value);
        addShared(s, "power_fast_wallpaper", R.string.NM_ADV_PowerFastWallpaper, 0, R.drawable.msg_photos_solar,
                () -> SharedConfig.fastWallpaperDisabled, value -> SharedConfig.fastWallpaperDisabled = value);
        addShared(s, "power_widget_static", R.string.NM_ADV_PowerWidgetStatic, 0, R.drawable.msg_settings_solar,
                () -> SharedConfig.widgetStaticLayers, value -> SharedConfig.widgetStaticLayers = value);
        addPref(s, "power_reduce_motion", R.string.NM_ADV_PowerReduceMotion, 0, R.drawable.msg_speed_solar, false);
        addPref(s, "power_low_battery", R.string.NM_ADV_PowerLowBattery, 0, R.drawable.msg2_battery_solar, true);
    }

    private static void registerAdmin() {
        Section s = Section.ADMIN;
        addPref(s, "admin_confirm_ban", R.string.NM_ADV_AdminConfirmBan, 0, R.drawable.msg_admin_add_solar, true);
        addPref(s, "admin_confirm_restrict", R.string.NM_ADV_AdminConfirmRestrict, 0, R.drawable.msg_admin_add_solar, true);
        addPref(s, "admin_confirm_delete", R.string.NM_ADV_AdminConfirmDelete, 0, R.drawable.msg_delete_solar, true);
        addPref(s, "admin_log_details", R.string.NM_ADV_AdminLogDetails, 0, R.drawable.msg_log_solar, true);
        addPref(s, "admin_hide_system", R.string.NM_ADV_AdminHideSystem, 0, R.drawable.msg_info_solar, false);
        addPref(s, "admin_join_date", R.string.NM_ADV_AdminJoinDate, 0, R.drawable.msg_contacts_time_solar, true);
        addPref(s, "admin_member_last_seen", R.string.NM_ADV_AdminMemberLastSeen, 0, R.drawable.msg_contacts_solar, true);
        addPref(s, "admin_require_approval", R.string.NM_ADV_AdminRequireApproval, 0, R.drawable.msg_secret_solar, false);
        addPref(s, "admin_anti_spam", R.string.NM_ADV_AdminAntiSpam, 0, R.drawable.msg_secret_solar, true);
        addPref(s, "admin_captcha", R.string.NM_ADV_AdminCaptcha, 0, R.drawable.msg_secret_solar, false);
        addPref(s, "admin_restrict_media", R.string.NM_ADV_AdminRestrictMedia, 0, R.drawable.msg_photos_solar, false);
        addPref(s, "admin_restrict_links", R.string.NM_ADV_AdminRestrictLinks, 0, R.drawable.msg_link_2_solar, false);
        addPref(s, "admin_restrict_forward", R.string.NM_ADV_AdminRestrictForward, 0, R.drawable.forwards_solar, false);
        addPref(s, "admin_hide_members", R.string.NM_ADV_AdminHideMembers, 0, R.drawable.msg_groups_solar, false);
        addPref(s, "admin_protect_content", R.string.NM_ADV_AdminProtectContent, 0, R.drawable.msg_secret_solar, true);
        addPref(s, "admin_ban_unknown", R.string.NM_ADV_AdminBanUnknown, 0, R.drawable.msg_delete_solar, false);
        addPref(s, "admin_notify_actions", R.string.NM_ADV_AdminNotifyActions, 0, R.drawable.msg_notifications_solar, true);
        addPref(s, "admin_slow_mode", R.string.NM_ADV_AdminSlowMode, 0, R.drawable.msg_speed_solar, false);
        addPref(s, "admin_auto_delete", R.string.NM_ADV_AdminAutoDelete, 0, R.drawable.msg_delete_solar, false);
    }

    private static void registerLanguage() {
        Section s = Section.LANGUAGE;
        addPref(s, "lang_translate", R.string.NM_ADV_LangTranslate, 0, R.drawable.msg_language_solar, true);
        addPref(s, "lang_translate_keyboard", R.string.NM_ADV_LangTranslateKeyboard, 0, R.drawable.msg_language_solar, true);
        addPref(s, "lang_show_button", R.string.NM_ADV_LangShowButton, 0, R.drawable.msg_language_solar, true);
        addPref(s, "lang_auto_incoming", R.string.NM_ADV_LangAutoIncoming, 0, R.drawable.msg_language_solar, false);
        addPref(s, "lang_keep_original", R.string.NM_ADV_LangKeepOriginal, 0, R.drawable.msg_language_solar, true);
        addPref(s, "lang_only_foreign", R.string.NM_ADV_LangOnlyForeign, 0, R.drawable.msg_language_solar, true);
        addPref(s, "lang_chats", R.string.NM_ADV_LangChats, 0, R.drawable.msg_msgbubble3_solar, true);
        addPref(s, "lang_stories", R.string.NM_ADV_LangStories, 0, R.drawable.msg_archive_stories, true);
        addPref(s, "lang_articles", R.string.NM_ADV_LangArticles, 0, R.drawable.msg_info_solar, true);
        addPref(s, "lang_original_tap", R.string.NM_ADV_LangOriginalTap, 0, R.drawable.msg_language_solar, true);
        addPref(s, "lang_flags", R.string.NM_ADV_LangFlags, 0, R.drawable.msg_language_solar, true);
        addShared(s, "lang_sticker_suggest", R.string.NM_ADV_LangStickerSuggest, 0, R.drawable.msg_sticker_solar,
                () -> SharedConfig.suggestStickers != 0, value -> SharedConfig.suggestStickers = value ? 1 : 0);
        addShared(s, "lang_emoji_suggest", R.string.NM_ADV_LangEmojiSuggest, 0, R.drawable.input_smile_solar,
                () -> SharedConfig.suggestAnimatedEmoji, value -> SharedConfig.suggestAnimatedEmoji = value);
        addShared(s, "lang_big_emoji", R.string.NM_ADV_LangBigEmoji, 0, R.drawable.input_smile_solar,
                () -> SharedConfig.allowBigEmoji, value -> SharedConfig.allowBigEmoji = value);
        addPref(s, "lang_arabic_numerals", R.string.NM_ADV_LangArabicNumerals, 0, R.drawable.msg_language_solar, false);
        addPref(s, "lang_rtl", R.string.NM_ADV_LangRtl, 0, R.drawable.msg_language_solar, true);
        addPref(s, "lang_spell_check", R.string.NM_ADV_LangSpellCheck, 0, R.drawable.msg_edit_solar, true);
        addPref(s, "lang_autocorrect", R.string.NM_ADV_LangAutocorrect, 0, R.drawable.msg_edit_solar, true);
        addPref(s, "lang_predictions", R.string.NM_ADV_LangPredictions, 0, R.drawable.msg_edit_solar, true);
        addPref(s, "lang_quick_switch", R.string.NM_ADV_LangQuickSwitch, 0, R.drawable.msg_language_solar, true);
        addPref(s, "lang_translate_outgoing", R.string.NM_ADV_LangTranslateOutgoing, 0, R.drawable.msg_language_solar, false);
    }
}
