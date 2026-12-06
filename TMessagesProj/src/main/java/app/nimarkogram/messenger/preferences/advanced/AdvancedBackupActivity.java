/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences.advanced;

import android.app.Activity;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.view.View;
import android.widget.Toast;

import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;

import app.nimarkogram.messenger.preferences.BasePreferencesActivity;

public class AdvancedBackupActivity extends BasePreferencesActivity {

    private static final String EXPORT_VERSION = "_nimarko_advanced_version";
    private static final int CURRENT_EXPORT_VERSION = 1;
    private static final int REQ_EXPORT_FILE = 49901;
    private static final int REQ_IMPORT_FILE = 49902;
    private static final int MAX_BACKUP_BYTES = 1024 * 1024;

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
        items.add(UItem.asButton(3, R.drawable.msg_download_solar,
                LocaleController.getString(R.string.NM_ADV_BackupExportFile)));
        items.add(UItem.asButton(4, R.drawable.msg_round_file_solar,
                LocaleController.getString(R.string.NM_ADV_BackupImportFile)));
        items.add(UItem.asButton(5, R.drawable.msg_delete_solar,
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
                exportToFile();
                break;
            case 4:
                importFromFile();
                break;
            case 5:
                confirmReset();
                break;
        }
    }

    private String buildExportJson() {
        try {
            JSONObject json = new JSONObject();
            json.put(EXPORT_VERSION, CURRENT_EXPORT_VERSION);
            for (AdvancedSettings.Option option : AdvancedSettings.all()) {
                json.put(option.key, option.get());
            }
            return json.toString(2);
        } catch (Exception e) {
            return null;
        }
    }

    private void exportSettings() {
        String json = buildExportJson();
        if (json == null) {
            toast(R.string.NM_ADV_BackupFailed);
            return;
        }
        AndroidUtilities.addToClipboard(json);
        toast(R.string.NM_ADV_BackupExported);
    }

    private void exportToFile() {
        if (getParentActivity() == null) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_TITLE, "nimarkogram_advanced_settings.json");
            startActivityForResult(intent, REQ_EXPORT_FILE);
        } catch (Throwable t) {
            toast(R.string.NM_ADV_BackupFailed);
        }
    }

    private void importFromFile() {
        if (getParentActivity() == null) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain"});
            startActivityForResult(intent, REQ_IMPORT_FILE);
        } catch (Throwable t) {
            toast(R.string.NM_ADV_BackupFileImportFailed);
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Activity parentActivity = getParentActivity();
        if (parentActivity == null) {
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQ_EXPORT_FILE) {
            String json = buildExportJson();
            if (json == null) {
                toast(R.string.NM_ADV_BackupFailed);
                return;
            }
            try (OutputStream os = parentActivity.getContentResolver().openOutputStream(uri)) {
                if (os == null) {
                    throw new IOException("Unable to open backup file");
                }
                os.write(json.getBytes(StandardCharsets.UTF_8));
                os.flush();
                toast(R.string.NM_ADV_BackupFileExported);
            } catch (Throwable t) {
                toast(R.string.NM_ADV_BackupFailed);
            }
        } else if (requestCode == REQ_IMPORT_FILE) {
            final String json;
            try {
                json = readBackup(parentActivity, uri);
            } catch (Throwable t) {
                toast(R.string.NM_ADV_BackupFileImportFailed);
                return;
            }
            confirmImportText(json);
        }
    }

    private String readBackup(Activity activity, Uri uri) throws IOException {
        try (InputStream is = activity.getContentResolver().openInputStream(uri)) {
            if (is == null) {
                throw new IOException("Unable to open backup file");
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream(8192);
            byte[] buffer = new byte[4096];
            int read;
            int total = 0;
            while ((read = is.read(buffer)) != -1) {
                if (read > MAX_BACKUP_BYTES - total) {
                    throw new IOException("Backup is too large");
                }
                bos.write(buffer, 0, read);
                total += read;
            }
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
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

    private void confirmImportText(String json) {
        if (getParentActivity() == null) {
            return;
        }
        int count = countMatching(json);
        if (count <= 0) {
            toast(R.string.NM_ADV_BackupFileImportFailed);
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.NM_ADV_BackupImportFile));
        builder.setMessage(LocaleController.formatString(R.string.NM_ADV_BackupFileImportConfirmCount, count));
        builder.setPositiveButton(LocaleController.getString(R.string.NM_ADV_BackupImport), (dialog, which) -> applyImported(json));
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private void importSettings() {
        Context context = getContext();
        if (context == null) {
            return;
        }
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
        applyImported(text.toString());
    }

    private void applyImported(String text) {
        int imported = applyJson(text);
        if (imported <= 0) {
            toast(R.string.NM_ADV_BackupImportFailed);
            return;
        }
        if (listView != null && listView.adapter != null) {
            listView.adapter.update(true);
        }
        if (getParentActivity() != null) {
            Toast.makeText(getParentActivity(),
                    LocaleController.formatString(R.string.NM_ADV_BackupImported, imported),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isSupportedVersion(JSONObject json) {
        int version = json.optInt(EXPORT_VERSION, CURRENT_EXPORT_VERSION);
        return version >= 1 && version <= CURRENT_EXPORT_VERSION;
    }

    private boolean isBooleanValue(JSONObject json, String key) {
        Object value = json.opt(key);
        if (value instanceof Boolean) {
            return true;
        }
        return value instanceof String
                && ("true".equalsIgnoreCase((String) value) || "false".equalsIgnoreCase((String) value));
    }

    private int countMatching(String text) {
        try {
            JSONObject json = new JSONObject(text);
            if (!isSupportedVersion(json)) {
                return -1;
            }
            int count = 0;
            Iterator<String> keys = json.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                if (AdvancedSettings.find(key) != null && isBooleanValue(json, key)) {
                    count++;
                }
            }
            return count;
        } catch (Exception e) {
            return -1;
        }
    }

    private int applyJson(String text) {
        try {
            JSONObject json = new JSONObject(text);
            if (!isSupportedVersion(json)) {
                return -1;
            }
            int imported = 0;
            Iterator<String> keys = json.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                AdvancedSettings.Option option = AdvancedSettings.find(key);
                if (option != null && isBooleanValue(json, key)) {
                    option.set(json.optBoolean(key, option.get()));
                    imported++;
                }
            }
            return imported;
        } catch (Exception e) {
            return -1;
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
        if (getParentActivity() == null) {
            return;
        }
        try {
            Toast.makeText(getParentActivity(), res, Toast.LENGTH_SHORT).show();
        } catch (Resources.NotFoundException e) {
            Toast.makeText(getParentActivity(), "Done", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
