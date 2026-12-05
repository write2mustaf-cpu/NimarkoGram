/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences.advanced;

import android.content.ClipboardManager;
import android.content.Context;
import android.view.View;
import android.widget.Toast;

import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import app.nimarkogram.messenger.preferences.BasePreferencesActivity;

public class AdvancedBackupActivity extends BasePreferencesActivity {

    private static final String EXPORT_VERSION = "_nimarko_advanced_version";

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.NM_ADV_BackupTitle);
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(LocaleController.getString(R.string.NM_ADV_BackupTitle)));
        items.add(UItem.asShadow(LocaleController.getString(R.string.NM_ADV_BackupDesc)));
        items.add(UItem.asButton(1, R.drawable.msg_copy_solar,
                LocaleController.getString(R.string.NM_ADV_BackupExport)));
        items.add(UItem.asButton(2, R.drawable.msg_retry_solar,
                LocaleController.getString(R.string.NM_ADV_BackupImport)));
        items.add(UItem.asButton(3, R.drawable.msg_delete_solar,
                LocaleController.getString(R.string.NM_ADV_BackupReset)));
        items.add(UItem.asShadow(LocaleController.getString(R.string.NM_ADV_AutoSaved)));
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case 1:
                exportSettings();
                break;
            case 2:
                confirmImport();
                break;
            case 3:
                confirmReset();
                break;
        }
    }

    private void exportSettings() {
        try {
            JSONObject json = new JSONObject();
            json.put(EXPORT_VERSION, 1);
            for (AdvancedSettings.Option option : AdvancedSettings.all()) {
                json.put(option.key, option.get());
            }
            AndroidUtilities.addToClipboard(json.toString(2));
            toast(R.string.NM_ADV_BackupExported);
        } catch (Exception e) {
            toast(R.string.NM_ADV_BackupFailed);
        }
    }

    private void confirmImport() {
        if (getParentActivity() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.NM_ADV_BackupImport));
        builder.setMessage(LocaleController.getString(R.string.NM_ADV_BackupImportConfirm));
        builder.setPositiveButton(LocaleController.getString(R.string.NM_ADV_BackupImport), (dialog, which) -> importSettings());
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void importSettings() {
        Context context = getContext();
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null || !clipboard.hasPrimaryClip() || clipboard.getPrimaryClip() == null
                || clipboard.getPrimaryClip().getItemCount() == 0) {
            toast(R.string.NM_ADV_BackupEmpty);
            return;
        }
        CharSequence text = clipboard.getPrimaryClip().getItemAt(0).coerceToText(context);
        if (text == null || text.length() == 0) {
            toast(R.string.NM_ADV_BackupEmpty);
            return;
        }
        try {
            JSONObject json = new JSONObject(text.toString());
            int imported = 0;
            java.util.Iterator<String> keys = json.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                AdvancedSettings.Option option = AdvancedSettings.find(key);
                if (option != null) {
                    option.set(json.optBoolean(key, option.get()));
                    imported++;
                }
            }
            if (imported == 0) {
                toast(R.string.NM_ADV_BackupImportFailed);
                return;
            }
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
            Toast.makeText(getParentActivity(),
                    LocaleController.formatString(R.string.NM_ADV_BackupImported, imported),
                    Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            toast(R.string.NM_ADV_BackupImportFailed);
        }
    }

    private void confirmReset() {
        if (getParentActivity() == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.NM_ADV_BackupReset));
        builder.setMessage(LocaleController.getString(R.string.NM_ADV_ResetAll_Desc));
        builder.setPositiveButton(LocaleController.getString(R.string.Reset), (dialog, which) -> {
            for (AdvancedSettings.Option option : AdvancedSettings.all()) {
                option.set(option.defaultValue);
            }
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void toast(int res) {
        if (getParentActivity() != null) {
            Toast.makeText(getParentActivity(), res, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
