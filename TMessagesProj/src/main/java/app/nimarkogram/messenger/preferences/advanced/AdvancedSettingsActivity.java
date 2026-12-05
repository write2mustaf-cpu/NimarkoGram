/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences.advanced;

import android.view.View;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import app.nimarkogram.messenger.preferences.BasePreferencesActivity;
import app.nimarkogram.messenger.preferences.helpers.SettingsHelper;

public class AdvancedSettingsActivity extends BasePreferencesActivity {

    private final AdvancedSettings.Section section;
    private final ArrayList<AdvancedSettings.Option> options;

    public AdvancedSettingsActivity(AdvancedSettings.Section section) {
        this.section = section;
        this.options = new ArrayList<>(AdvancedSettings.options(section));
    }

    @Override
    public String getTitle() {
        return LocaleController.getString(AdvancedSettings.titleRes(section));
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        int enabled = 0;
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).get()) {
                enabled++;
            }
        }
        items.add(UItem.asHeader(LocaleController.getString(AdvancedSettings.titleRes(section))));
        items.add(UItem.asShadow(LocaleController.formatString(R.string.NM_ADV_EnabledCount, enabled, options.size())));
        for (int i = 0; i < options.size(); i++) {
            AdvancedSettings.Option option = options.get(i);
            UItem item = SettingsHelper.asSwitchCG(
                    i + 1,
                    LocaleController.getString(option.titleRes),
                    option.descRes != 0 ? LocaleController.getString(option.descRes) : null);
            item.setChecked(option.get());
            items.add(item);
        }
        if (section == AdvancedSettings.Section.CHATS) {
            items.add(UItem.asButton(-200, R.drawable.msg_msgbubble3_solar, LocaleController.getString(R.string.NM_ADV_PreviewChat)));
        }
        items.add(UItem.asButton(-101, R.drawable.iv_checkbox_on, LocaleController.getString(R.string.NM_ADV_EnableAll)));
        items.add(UItem.asButton(-102, R.drawable.msg_cancel_solar, LocaleController.getString(R.string.NM_ADV_DisableAll)));
        items.add(UItem.asButton(-100, R.drawable.msg_retry_solar, LocaleController.getString(R.string.NM_ADV_ResetSection)));
        items.add(UItem.asShadow(LocaleController.getString(R.string.NM_ADV_AutoSaved)));
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == -200) {
            presentFragment(new ChatPreviewActivity());
            return;
        }
        if (item.id == -100 || item.id == -101 || item.id == -102) {
            confirmBulkAction(item.id);
            return;
        }
        int index = item.id - 1;
        if (index < 0 || index >= options.size()) {
            return;
        }
        AdvancedSettings.Option option = options.get(index);
        boolean value = !option.get();
        option.set(value);
        item.checked = value;
        SettingsHelper.updateCheckState(view, value);
    }

    private void confirmBulkAction(int action) {
        if (getParentActivity() == null || options.isEmpty()) {
            return;
        }
        int titleRes = action == -101 ? R.string.NM_ADV_EnableAll
                : action == -102 ? R.string.NM_ADV_DisableAll : R.string.NM_ADV_ResetSection;
        int messageRes = action == -101 ? R.string.NM_ADV_EnableAllConfirm
                : action == -102 ? R.string.NM_ADV_DisableAllConfirm : R.string.NM_ADV_ResetSectionConfirm;
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(titleRes));
        builder.setMessage(LocaleController.formatString(messageRes, options.size()));
        builder.setPositiveButton(LocaleController.getString(titleRes), (dialog, which) -> {
            for (AdvancedSettings.Option option : options) {
                option.set(action == -100 ? option.defaultValue : action == -101);
            }
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    @Override
    public boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
