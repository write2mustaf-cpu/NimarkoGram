/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences;

import android.widget.FrameLayout;
import app.nimarkogram.messenger.infocards.preferences.InfoCardsPreferencesActivity;
import app.nimarkogram.messenger.distribution.ClientUpdates;
import org.telegram.messenger.browser.Browser;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;

import app.nimarkogram.messenger.distribution.ClientPlugins;
import app.nimarkogram.messenger.utils.AppRestartHelper;
import app.nimarkogram.messenger.preferences.advanced.AdvancedSettings;
import app.nimarkogram.messenger.preferences.advanced.AdvancedSettingsActivity;
import app.nimarkogram.messenger.preferences.advanced.AdvancedBackupActivity;
import app.nimarkogram.messenger.preferences.advanced.AdvancedPresetsActivity;
import app.nimarkogram.messenger.preferences.advanced.AboutPreferencesActivity;
import app.nimarkogram.messenger.distribution.ClientRelays;

import java.util.ArrayList;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.ActionBarMenuItem;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Cells.SettingsSearchCell;
import org.telegram.ui.ProfileActivity;
import org.telegram.ui.SettingsActivity;
import org.telegram.ui.Components.EmptyTextProgressView;
import org.telegram.ui.Components.IconBackgroundColors;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

public class MainPreferencesActivity extends BasePreferencesActivity {

    public static final int ID_GENERAL      = 1;
    public static final int ID_APPEARANCE   = 2;
    public static final int ID_CHATS        = 3;
    public static final int ID_CAMERA       = 4;
    public static final int ID_PRIVACY      = 6;

    public static final int ID_RESTART      = 10;

    public static final int ID_PLUGINS        = 20;
    public static final int ID_DEBUG          = 21;
    private static final int ID_EXPERIMENTAL   = 22;
    public static final int ID_NIMARKO_MEDIA  = 23;
    public static final int ID_BANNERS        = 25;
    public static final int ID_UPDATES        = 26;
    public static final int ID_WSBYPASS       = 27;
    public static final int ID_TEXTANIM       = 28;
    public static final int ID_PILLSTACK      = 29;
    public static final int ID_SOURCE_CODE    = 30;
    public static final int ID_ABOUT          = 49;
    public static final int ID_ADV_ADMIN      = 50;
    public static final int ID_ADV_RESET      = 51;
    public static final int ID_ADV_BACKUP     = 52;
    public static final int ID_ADV_PRESETS    = 53;
    public static final int ID_ADV_ACCOUNT    = 40;
    public static final int ID_ADV_CHATS      = 41;
    public static final int ID_ADV_PRIVACY    = 42;
    public static final int ID_ADV_NOTIFS     = 43;
    public static final int ID_ADV_DATA       = 44;
    public static final int ID_ADV_FOLDERS    = 45;
    public static final int ID_ADV_DEVICES    = 46;
    public static final int ID_ADV_POWER      = 47;
    public static final int ID_ADV_LANGUAGE   = 48;

    private static final String SOURCE_REPOSITORY_URL = "https://github.com/write2mustaf-cpu/NimarkoGram";
    private static final int SEARCH_MENU_ID = 1000;

    private ActionBarMenuItem searchItem;
    private EmptyTextProgressView emptyView;
    private boolean searching;
    private String searchQuery = "";
    private View searchRefreshHost;
    private Runnable searchRefresh;

    private UItem category(int id, IconBackgroundColors colors, int icon, int title, int subtitle, String alias) {
        return SettingsActivity.SettingCell.Factory.of(
                        id, colors.top, colors.bottom, icon,
                        LocaleController.getString(title),
                        subtitle == 0 ? null : LocaleController.getString(subtitle))
                .setSearchable(this)
                .setLinkAlias(alias, this);
    }

    @Override
    public View createView(Context context) {
        cancelSearchRefresh();
        searching = false;
        searchQuery = "";
        View view = super.createView(context);
        ActionBarMenu menu = actionBar.createMenu();
        searchItem = menu.addItem(SEARCH_MENU_ID, R.drawable.outline_header_search)
                .setIsSearchField(true)
                .setActionBarMenuItemSearchListener(new ActionBarMenuItem.ActionBarMenuItemSearchListener() {
                    @Override
                    public void onSearchExpand() {
                        searching = true;
                        searchQuery = "";
                        refreshSearch(false);
                    }

                    @Override
                    public void onSearchCollapse() {
                        searching = false;
                        searchQuery = "";
                        refreshSearch(false);
                    }

                    @Override
                    public void onTextChanged(EditText editText) {
                        searchQuery = SettingsSearchIndex.normalize(editText.getText().toString());
                        refreshSearch(true);
                    }
                });
        searchItem.setSearchFieldHint(LocaleController.getString(R.string.NM_SettingsSearchHint));
        searchItem.setContentDescription(LocaleController.getString(R.string.Search));
        emptyView = new EmptyTextProgressView(context, null, getResourceProvider());
        emptyView.setText(LocaleController.getString(R.string.NM_SettingsSearchNoResults));
        emptyView.showTextView();
        ((FrameLayout) view).addView(
                emptyView,
                org.telegram.ui.Components.LayoutHelper.createFrame(
                        org.telegram.ui.Components.LayoutHelper.MATCH_PARENT,
                        org.telegram.ui.Components.LayoutHelper.MATCH_PARENT));
        listView.setEmptyView(emptyView);
        return view;
    }

    @Override
    public void fillItems(ArrayList<UItem> arrayList, UniversalAdapter universalAdapter) {
        if (searching) {
            fillSearchItems(arrayList);
            return;
        }

        arrayList.add(UItem.asHeader(LocaleController.getString(R.string.NM_SettingsSectionMain)));
        arrayList.add(category(ID_GENERAL, IconBackgroundColors.BLUE,
                R.drawable.msg_settings_solar, R.string.NM_Cat_General, R.string.NM_SettingsSummaryGeneral, "nimarko_general"));
        arrayList.add(category(ID_APPEARANCE, IconBackgroundColors.PURPLE,
                R.drawable.msg_theme_solar, R.string.NM_Cat_Appearance, R.string.NM_SettingsSummaryAppearance, "nimarko_appearance"));
        if (org.telegram.messenger.BuildConfig.NIMARKO_PLAY) arrayList.add(privacyCategory());
        arrayList.add(category(ID_CHATS, IconBackgroundColors.BLUE_DEEP,
                R.drawable.msg_msgbubble3_solar, R.string.NM_Cat_Chats, R.string.NM_SettingsSummaryChats, "nimarko_chats"));
        arrayList.add(category(ID_CAMERA, IconBackgroundColors.CYAN,
                R.drawable.camera_solar, R.string.NM_Cat_Camera, R.string.NM_SettingsSummaryCamera, "nimarko_camera"));
        arrayList.add(UItem.asShadow(null));

        if (!org.telegram.messenger.BuildConfig.NIMARKO_PLAY) {
            arrayList.add(UItem.asHeader(LocaleController.getString(R.string.NM_SettingsSectionPrivacyNetwork)));
            arrayList.add(privacyCategory());
            arrayList.add(category(ID_WSBYPASS, IconBackgroundColors.BLUE_DEEP,
                    R.drawable.msg_satellite_solar, R.string.NM_WSB_Title, R.string.NM_SettingsSummaryBypass, "nimarko_wsbypass"));
            arrayList.add(UItem.asShadow(null));
        }

        arrayList.add(UItem.asHeader(LocaleController.getString(R.string.NM_SettingsSectionFeatures)));
        if (ClientPlugins.supported()) {
            arrayList.add(category(ID_PLUGINS, IconBackgroundColors.PURPLE,
                    R.drawable.msg_plugins, R.string.Plugins, R.string.NM_SettingsSummaryPlugins, "nimarko_plugins"));
        }
        arrayList.add(category(ID_NIMARKO_MEDIA, IconBackgroundColors.BLUE_DEEP,
                R.drawable.msg_download_solar, R.string.NM_DownloadMedia, R.string.NM_SettingsSummaryMedia, "nimarko_media"));
        arrayList.add(category(ID_BANNERS, IconBackgroundColors.ORANGE,
                R.drawable.msg_photos_solar, R.string.NM_BAN_Title, R.string.NM_SettingsSummaryBanners, "nimarko_banners"));
        arrayList.add(category(ID_TEXTANIM, IconBackgroundColors.PURPLE,
                R.drawable.msg_edit_solar, R.string.NM_TA_Title, R.string.NM_SettingsSummaryTextAnimation, "nimarko_textanim"));
        arrayList.add(category(ID_PILLSTACK, IconBackgroundColors.CYAN,
                R.drawable.msg_search_solar, R.string.NM_CARDS_Title, R.string.NM_SettingsSummaryInfoCards, "nimarko_infocards"));
        arrayList.add(UItem.asShadow(null));

        arrayList.add(UItem.asHeader(LocaleController.getString(R.string.NM_ADV_Title)));
        arrayList.add(advancedCategory(ID_ADV_ACCOUNT, AdvancedSettings.Section.ACCOUNT, "nimarko_adv_account"));
        arrayList.add(advancedCategory(ID_ADV_CHATS, AdvancedSettings.Section.CHATS, "nimarko_adv_chats"));
        arrayList.add(advancedCategory(ID_ADV_PRIVACY, AdvancedSettings.Section.PRIVACY, "nimarko_adv_privacy"));
        arrayList.add(advancedCategory(ID_ADV_NOTIFS, AdvancedSettings.Section.NOTIFICATIONS, "nimarko_adv_notifications"));
        arrayList.add(advancedCategory(ID_ADV_DATA, AdvancedSettings.Section.DATA, "nimarko_adv_data"));
        arrayList.add(advancedCategory(ID_ADV_FOLDERS, AdvancedSettings.Section.FOLDERS, "nimarko_adv_folders"));
        arrayList.add(advancedCategory(ID_ADV_DEVICES, AdvancedSettings.Section.DEVICES, "nimarko_adv_devices"));
        arrayList.add(advancedCategory(ID_ADV_POWER, AdvancedSettings.Section.POWER, "nimarko_adv_power"));
        arrayList.add(advancedCategory(ID_ADV_LANGUAGE, AdvancedSettings.Section.LANGUAGE, "nimarko_adv_language"));
        arrayList.add(advancedCategory(ID_ADV_ADMIN, AdvancedSettings.Section.ADMIN, "nimarko_adv_admin"));
        arrayList.add(category(ID_ADV_PRESETS, IconBackgroundColors.PURPLE,
                R.drawable.msg_speed_solar, R.string.NM_ADV_PresetsTitle, R.string.NM_ADV_PresetsSummary, "nimarko_adv_presets"));
        arrayList.add(category(ID_ADV_BACKUP, IconBackgroundColors.CYAN,
                R.drawable.msg_copy_solar, R.string.NM_ADV_BackupTitle, R.string.NM_ADV_BackupSummary, "nimarko_adv_backup"));
        arrayList.add(category(ID_ADV_RESET, IconBackgroundColors.RED,
                R.drawable.msg_retry_solar, R.string.NM_ADV_ResetAll, R.string.NM_ADV_ResetAll_Desc, "nimarko_adv_reset"));
        arrayList.add(UItem.asShadow(null));

        arrayList.add(UItem.asHeader(LocaleController.getString(R.string.NM_SettingsSectionApp)));
        if (!org.telegram.messenger.BuildConfig.NIMARKO_PLAY) {
            arrayList.add(category(ID_UPDATES, IconBackgroundColors.BLUE,
                    R.drawable.msg_info_solar, R.string.UP_CheckForUpdates, R.string.NM_SettingsSummaryUpdates, "nimarko_updates"));
        }
        arrayList.add(category(ID_ABOUT, IconBackgroundColors.PURPLE,
                R.drawable.msg_info_filled_solar, R.string.NM_ABOUT_Title, R.string.NM_ABOUT_Summary, "nimarko_about"));
        arrayList.add(category(ID_DEBUG, IconBackgroundColors.GRAY,
                R.drawable.msg_log_solar, R.string.NM_SettingsAdvanced, R.string.NM_SettingsSummaryAdvanced, "nimarko_debug"));
        arrayList.add(category(ID_SOURCE_CODE, IconBackgroundColors.BLUE_DEEP,
                R.drawable.msg_link_2_solar, R.string.NM_HUB_SourceCode, R.string.NM_SettingsSummarySource, "nimarko_source_code"));
        arrayList.add(category(ID_RESTART, IconBackgroundColors.ORANGE_DEEP,
                R.drawable.msg_retry_solar, R.string.NM_HUB_Restart, R.string.NM_SettingsSummaryRestart, "nimarko_restart"));
        arrayList.add(UItem.asShadow(null));
    }

    private void showResetAllDialog() {
        if (getParentActivity() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.NM_ADV_ResetAll));
        builder.setMessage(LocaleController.getString(R.string.NM_ADV_ResetAll_Desc));
        builder.setPositiveButton(LocaleController.getString(R.string.Reset), (dialog, which) -> {
            for (AdvancedSettings.Section section : AdvancedSettings.Section.values()) {
                for (AdvancedSettings.Option option : AdvancedSettings.options(section)) {
                    option.set(option.defaultValue);
                }
            }
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private UItem advancedCategory(int id, AdvancedSettings.Section section, String alias) {
        int enabled = 0;
        for (AdvancedSettings.Option option : AdvancedSettings.options(section)) {
            if (option.get()) {
                enabled++;
            }
        }
        final int total = AdvancedSettings.options(section).size();
        final String summary = LocaleController.formatString(R.string.NM_ADV_SummaryCount, enabled, total);
        return SettingsActivity.SettingCell.Factory.of(
                        id,
                        org.telegram.ui.Components.IconBackgroundColors.BLUE_DEEP.top,
                        org.telegram.ui.Components.IconBackgroundColors.BLUE_DEEP.bottom,
                        AdvancedSettings.iconRes(section),
                        LocaleController.getString(AdvancedSettings.titleRes(section)),
                        summary)
                .setSearchable(this)
                .setLinkAlias(alias, this);
    }

    private UItem privacyCategory() {
        return category(ID_PRIVACY, IconBackgroundColors.GREEN,
                R.drawable.msg_secret_solar, R.string.NM_Cat_Privacy, R.string.NM_SettingsSummaryPrivacy, "nimarko_privacy");
    }

    private void fillSearchItems(ArrayList<UItem> items) {
        if (TextUtils.isEmpty(searchQuery)) {
            items.add(UItem.asHeader(LocaleController.getString(R.string.NM_SettingsQuickAccess)));
        }
        ArrayList<SettingsSearchIndex.Entry> results =
                new ArrayList<>(SettingsSearchIndex.search(searchQuery, currentAccount));
        if (results.isEmpty()) {
            return;
        }

        int previousScreen = Integer.MIN_VALUE;
        for (SettingsSearchIndex.Entry entry : results) {
            String[] path = entry.path();
            int icon = previousScreen == entry.screen ? 0 : entry.iconRes;
            ProfileActivity.SearchAdapter.SearchResult result =
                    new ProfileActivity.SearchAdapter.SearchResult(
                            entry.guid,
                            entry.title(),
                            null,
                            path != null && path.length > 0 ? path[0] : null,
                            path != null && path.length > 1 ? path[1] : null,
                            icon,
                            () -> openSearchEntry(entry));
            CharSequence title = TextUtils.isEmpty(searchQuery)
                    ? entry.title()
                    : AndroidUtilities.generateSearchName(entry.title(), null, searchQuery.trim());
            items.add(SettingsSearchCell.Factory.of(title, result));
            previousScreen = entry.screen;
        }
    }

    private void refreshSearch(boolean animated) {
        if (!animated) {
            cancelSearchRefresh();
            updateSearchList(false);
            return;
        }
        if (searchRefresh != null || listView == null) return;
        final View host = listView;
        searchRefreshHost = host;
        searchRefresh = new Runnable() {
            @Override
            public void run() {
                if (searchRefresh != this) return;
                searchRefreshHost = null;
                searchRefresh = null;
                if (listView == host && !isFinished) updateSearchList(true);
            }
        };
        host.postOnAnimation(searchRefresh);
    }

    private void updateSearchList(boolean animated) {
        if (listView != null && listView.adapter != null) {
            listView.cancelClickRunnables(true);
            for (int i = 0; i < listView.getChildCount(); i++) {
                View row = listView.getChildAt(i);
                if (row.isPressed()) row.setPressed(false);
            }
            listView.adapter.update(animated);
            if (listView.layoutManager != null) {
                listView.layoutManager.scrollToPositionWithOffset(0, 0);
            }
        }
    }

    private void cancelSearchRefresh() {
        if (searchRefreshHost != null && searchRefresh != null) {
            searchRefreshHost.removeCallbacks(searchRefresh);
        }
        searchRefreshHost = null;
        searchRefresh = null;
    }

    @Override
    public void onFragmentDestroy() {
        cancelSearchRefresh();
        super.onFragmentDestroy();
    }

    private void openSearchEntry(SettingsSearchIndex.Entry entry) {
        if (entry == null || isFinished || !SettingsSearchIndex.isAvailable(entry, currentAccount)) {
            return;
        }
        BaseFragment fragment = null;
        switch (entry.screen) {
            case SettingsSearchIndex.SCREEN_GENERAL:
                fragment = GeneralPreferencesActivity.forSetting(entry.itemId);
                break;
            case SettingsSearchIndex.SCREEN_APPEARANCE:
                fragment = AppearancePreferencesActivity.forSetting(entry.itemId);
                break;
            case SettingsSearchIndex.SCREEN_CHATS:
                fragment = ChatsPreferencesActivity.forSetting(entry.itemId);
                break;
            case SettingsSearchIndex.SCREEN_CAMERA:
                fragment = new CameraPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_PRIVACY:
                fragment = new PrivacyPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_PLUGINS:
                fragment = ClientPlugins.settings(false);
                break;
            case SettingsSearchIndex.SCREEN_PLUGIN_SETTINGS:
                fragment = ClientPlugins.settings(true);
                break;
            case SettingsSearchIndex.SCREEN_MEDIA:
                fragment = new MediaPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_BANNERS:
                fragment = new BannerPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_BYPASS:
                fragment = ClientRelays.settings(false);
                break;
            case SettingsSearchIndex.SCREEN_WHITELIST:
                fragment = ClientRelays.settings(true);
                break;
            case SettingsSearchIndex.SCREEN_TEXT_ANIMATION:
                fragment = new TextAnimPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_INFO_CARDS:
                fragment = new InfoCardsPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_ADVANCED:
                fragment = new DebugPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_ADV_PRESETS:
                fragment = new AdvancedPresetsActivity();
                break;
            case SettingsSearchIndex.SCREEN_ADV_BACKUP:
                fragment = new AdvancedBackupActivity();
                break;
            case SettingsSearchIndex.SCREEN_ADV_ACCOUNT:
                fragment = new AdvancedSettingsActivity(AdvancedSettings.Section.ACCOUNT);
                break;
            case SettingsSearchIndex.SCREEN_ADV_CHATS:
                fragment = new AdvancedSettingsActivity(AdvancedSettings.Section.CHATS);
                break;
            case SettingsSearchIndex.SCREEN_ADV_PRIVACY:
                fragment = new AdvancedSettingsActivity(AdvancedSettings.Section.PRIVACY);
                break;
            case SettingsSearchIndex.SCREEN_ADV_NOTIFICATIONS:
                fragment = new AdvancedSettingsActivity(AdvancedSettings.Section.NOTIFICATIONS);
                break;
            case SettingsSearchIndex.SCREEN_ADV_DATA:
                fragment = new AdvancedSettingsActivity(AdvancedSettings.Section.DATA);
                break;
            case SettingsSearchIndex.SCREEN_ADV_FOLDERS:
                fragment = new AdvancedSettingsActivity(AdvancedSettings.Section.FOLDERS);
                break;
            case SettingsSearchIndex.SCREEN_ADV_DEVICES:
                fragment = new AdvancedSettingsActivity(AdvancedSettings.Section.DEVICES);
                break;
            case SettingsSearchIndex.SCREEN_ADV_POWER:
                fragment = new AdvancedSettingsActivity(AdvancedSettings.Section.POWER);
                break;
            case SettingsSearchIndex.SCREEN_ADV_LANGUAGE:
                fragment = new AdvancedSettingsActivity(AdvancedSettings.Section.LANGUAGE);
                break;
            case SettingsSearchIndex.SCREEN_ADV_ADMIN:
                fragment = new AdvancedSettingsActivity(AdvancedSettings.Section.ADMIN);
                break;
            case SettingsSearchIndex.SCREEN_FOLDERS:
                fragment = new FoldersPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_BOTTOM_TABS:
                fragment = new BottomTabsPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_MESSAGES_PROFILES:
                fragment = new MessagesAndProfilesPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_MESSAGE_MENU:
                fragment = new MessageMenuPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_MESSAGE_MENU_ITEMS:
                fragment = new MessageMenuItemsPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_MESSAGE_MENU_ORDER:
                fragment = new MessageMenuOrderPreferencesActivity();
                break;
            case SettingsSearchIndex.SCREEN_MESSAGE_FILTERS:
                fragment = new MessageFiltersPreferencesActivity().openAtSetting(entry.titleRes);
                break;
            case SettingsSearchIndex.SCREEN_RECENT:
                fragment = new RecentEmojisStickersPreferencesActivity();
                break;
            case SettingsSearchIndex.ACTION_UPDATES:
                ClientUpdates.open(this);
                return;
            case SettingsSearchIndex.ACTION_SOURCE:
                Browser.openUrl(
                        getParentActivity() != null ? getParentActivity() : getContext(), SOURCE_REPOSITORY_URL);
                return;
            case SettingsSearchIndex.ACTION_RESTART:
                AppRestartHelper.triggerRebirth(getParentActivity() != null ? getParentActivity() : getContext());
                return;
            default:
                break;
        }
        if (fragment != null) {
            if (entry.itemId != 0) {
                if (fragment instanceof BasePreferencesActivity) {
                    ((BasePreferencesActivity) fragment).openAtSetting(entry.itemId);
                } else if (fragment instanceof UniversalPreferencesActivity) {
                    ((UniversalPreferencesActivity) fragment).openAtSetting(entry.itemId);
                } else if (fragment instanceof MessagesAndProfilesPreferencesActivity) {
                    ((MessagesAndProfilesPreferencesActivity) fragment).openAtSetting(entry.itemId);
                }
            }
            presentFragment(fragment);
        }
    }

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.Settings);
    }

    @Override
    public void onClick(UItem uItem, View view, int i, float f, float f2) {
        if (uItem.object instanceof ProfileActivity.SearchAdapter.SearchResult) {
            ((ProfileActivity.SearchAdapter.SearchResult) uItem.object).openRunnable.run();
            return;
        }
        switch (uItem.id) {
            case ID_GENERAL:
                presentFragment(new GeneralPreferencesActivity());
                break;
            case ID_APPEARANCE:
                presentFragment(new AppearancePreferencesActivity());
                break;
            case ID_CHATS:
                presentFragment(new ChatsPreferencesActivity());
                break;
            case ID_CAMERA:
                presentFragment(new CameraPreferencesActivity());
                break;
            case ID_PRIVACY:
                presentFragment(new PrivacyPreferencesActivity());
                break;
            case ID_PLUGINS:
                if (ClientPlugins.supported()) presentFragment(ClientPlugins.settings(false));
                break;
            case ID_NIMARKO_MEDIA:
                presentFragment(new MediaPreferencesActivity());
                break;
            case ID_BANNERS:
                presentFragment(new BannerPreferencesActivity());
                break;
            case ID_WSBYPASS:
                if (!org.telegram.messenger.BuildConfig.NIMARKO_PLAY) presentFragment(ClientRelays.settings(false));
                break;
            case ID_PILLSTACK:
                presentFragment(new InfoCardsPreferencesActivity());
                break;
            case ID_TEXTANIM:
                presentFragment(new TextAnimPreferencesActivity());
                break;
            case ID_UPDATES:
                if (!org.telegram.messenger.BuildConfig.NIMARKO_PLAY) ClientUpdates.open(this);
                break;
            case ID_DEBUG:
                presentFragment(new DebugPreferencesActivity());
                break;
            case ID_EXPERIMENTAL:
                presentFragment(new ExperimentalPreferencesActivity());
                break;
            case ID_RESTART:
                AppRestartHelper.triggerRebirth(getParentActivity() != null ? getParentActivity() : getContext());
                break;
            case ID_SOURCE_CODE:
                Browser.openUrl(
                        getParentActivity() != null ? getParentActivity() : getContext(),
                        SOURCE_REPOSITORY_URL);
                break;
            case ID_ADV_ACCOUNT:
                presentFragment(new AdvancedSettingsActivity(AdvancedSettings.Section.ACCOUNT));
                break;
            case ID_ADV_CHATS:
                presentFragment(new AdvancedSettingsActivity(AdvancedSettings.Section.CHATS));
                break;
            case ID_ADV_PRIVACY:
                presentFragment(new AdvancedSettingsActivity(AdvancedSettings.Section.PRIVACY));
                break;
            case ID_ADV_NOTIFS:
                presentFragment(new AdvancedSettingsActivity(AdvancedSettings.Section.NOTIFICATIONS));
                break;
            case ID_ADV_DATA:
                presentFragment(new AdvancedSettingsActivity(AdvancedSettings.Section.DATA));
                break;
            case ID_ADV_FOLDERS:
                presentFragment(new AdvancedSettingsActivity(AdvancedSettings.Section.FOLDERS));
                break;
            case ID_ADV_DEVICES:
                presentFragment(new AdvancedSettingsActivity(AdvancedSettings.Section.DEVICES));
                break;
            case ID_ADV_POWER:
                presentFragment(new AdvancedSettingsActivity(AdvancedSettings.Section.POWER));
                break;
            case ID_ADV_LANGUAGE:
                presentFragment(new AdvancedSettingsActivity(AdvancedSettings.Section.LANGUAGE));
                break;
            case ID_ADV_ADMIN:
                presentFragment(new AdvancedSettingsActivity(AdvancedSettings.Section.ADMIN));
                break;
            case ID_ADV_PRESETS:
                presentFragment(new AdvancedPresetsActivity());
                break;
            case ID_ADV_BACKUP:
                presentFragment(new AdvancedBackupActivity());
                break;
            case ID_ADV_RESET:
                showResetAllDialog();
                break;
            case ID_ABOUT:
                presentFragment(new AboutPreferencesActivity());
                break;
            default:
                break;
        }
    }
}
