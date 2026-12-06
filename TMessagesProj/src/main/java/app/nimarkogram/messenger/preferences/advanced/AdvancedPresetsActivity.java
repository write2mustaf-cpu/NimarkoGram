/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences.advanced;

import android.content.res.Resources;
import android.view.View;
import android.widget.Toast;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import app.nimarkogram.messenger.preferences.BasePreferencesActivity;

public class AdvancedPresetsActivity extends BasePreferencesActivity {

    private static final String[] PERFORMANCE_OFF = {
            "power_stickers", "power_emoji", "power_chat_background", "power_chat_spoiler",
            "power_chat_blur", "power_chat_scale", "power_chat_thanos", "power_liquid_glass",
            "power_calls", "power_autoplay_video", "power_autoplay_gif", "power_particles",
            "chats_animate_emoji", "chats_animate_stickers", "chats_auto_gif", "chats_auto_video",
            "chats_round_media", "chats_bubble_shadow", "chats_bubble_gradient",
            "chats_bubble_radius_large"
    };

    private static final String[] PERFORMANCE_ON = {
            "power_reduce_motion", "power_low_battery"
    };

    private static final String[] PRIVACY_ON = {
            "priv_hide_last_seen", "priv_hide_online", "priv_hide_read", "priv_hide_typing",
            "priv_anti_screenshot", "priv_hide_notification_text", "priv_lock_background",
            "priv_hide_forward", "priv_block_unknown_calls", "acc_hide_phone",
            "acc_hide_phone_groups", "acc_hide_phone_search"
    };

    private static final String[] PRIVACY_OFF = {
            "priv_screen_capture", "acc_exact_last_seen"
    };

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.NM_ADV_PresetsTitle);
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(LocaleController.getString(R.string.NM_ADV_PresetsTitle)));
        items.add(UItem.asShadow(LocaleController.getString(R.string.NM_ADV_PresetsDesc)));
        items.add(UItem.asButton(1, R.drawable.msg_speed_solar,
                LocaleController.getString(R.string.NM_ADV_PresetPerformance),
                LocaleController.getString(R.string.NM_ADV_PresetPerformanceDesc)));
        items.add(UItem.asButton(2, R.drawable.msg_secret_solar,
                LocaleController.getString(R.string.NM_ADV_PresetPrivacy),
                LocaleController.getString(R.string.NM_ADV_PresetPrivacyDesc)));
        items.add(UItem.asButton(3, R.drawable.msg_retry_solar,
                LocaleController.getString(R.string.NM_ADV_PresetDefault),
                LocaleController.getString(R.string.NM_ADV_PresetDefaultDesc)));
        items.add(UItem.asShadow(LocaleController.getString(R.string.NM_ADV_AutoSaved)));
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case 1:
                confirm(R.string.NM_ADV_PresetPerformance, this::applyPerformance);
                break;
            case 2:
                confirm(R.string.NM_ADV_PresetPrivacy, this::applyPrivacy);
                break;
            case 3:
                confirm(R.string.NM_ADV_PresetDefault, this::applyDefaults);
                break;
        }
    }

    private void confirm(int titleRes, Runnable action) {
        if (getParentActivity() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(titleRes));
        builder.setMessage(LocaleController.getString(R.string.NM_ADV_PresetConfirm));
        builder.setPositiveButton(LocaleController.getString(R.string.Apply), (dialog, which) -> action.run());
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void applyPerformance() {
        int count = 0;
        for (String key : PERFORMANCE_OFF) {
            count += set(key, false);
        }
        for (String key : PERFORMANCE_ON) {
            count += set(key, true);
        }
        finishApplying(count);
    }

    private void applyPrivacy() {
        int count = 0;
        for (String key : PRIVACY_ON) {
            count += set(key, true);
        }
        for (String key : PRIVACY_OFF) {
            count += set(key, false);
        }
        finishApplying(count);
    }

    private void applyDefaults() {
        int count = 0;
        for (AdvancedSettings.Option option : AdvancedSettings.all()) {
            option.set(option.defaultValue);
            count++;
        }
        finishApplying(count);
    }

    private int set(String key, boolean value) {
        AdvancedSettings.Option option = AdvancedSettings.find(key);
        if (option == null) {
            return 0;
        }
        option.set(value);
        return 1;
    }

    private void finishApplying(int count) {
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
        if (getParentActivity() != null) {
            try {
                Toast.makeText(getParentActivity(),
                        count == 0
                                ? LocaleController.getString(R.string.NM_ADV_PresetNone)
                                : LocaleController.formatString(R.string.NM_ADV_PresetApplied, count),
                        Toast.LENGTH_SHORT).show();
            } catch (Resources.NotFoundException e) {
                Toast.makeText(getParentActivity(), "Done", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
