/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences.advanced;

import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import app.nimarkogram.messenger.components.RichCardButton;
import app.nimarkogram.messenger.components.RichCardData;
import app.nimarkogram.messenger.components.RichCardView;
import app.nimarkogram.messenger.preferences.BasePreferencesActivity;

public class AboutPreferencesActivity extends BasePreferencesActivity {

    public static final String EMAIL = "mwings740@gmail.com";
    public static final String UPDATES_URL = "https://t.me/SourceForging";
    public static final String TELEGRAM_URL = "https://t.me/+SiOMr4JAU8thZDFk";
    public static final String SUPPORT_URL = "https://t.me/+ZXt8aHvs5ok2ZjM0";
    public static final String FACEBOOK_URL = "https://www.facebook.com/share/1DuqpyXuTa/";
    public static final String SHAM_CASH_ID = "963793dbb5e910b81683981b2c8fd9f6";

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.NM_ABOUT_Title);
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(LocaleController.getString(R.string.NM_ABOUT_HeaderContact)));
        items.add(card(developerCard()));

        items.add(UItem.asHeader(LocaleController.getString(R.string.NM_ABOUT_HeaderLinks)));
        items.add(card(linksCard()));

        items.add(UItem.asHeader(LocaleController.getString(R.string.NM_ABOUT_HeaderDonate)));
        items.add(card(donationCard()));

        items.add(UItem.asHeader(LocaleController.getString(R.string.NM_ABOUT_Title)));
        items.add(card(appCard()));
        items.add(UItem.asShadow(null));
    }

    @Override
    public void onClick(UItem item, android.view.View view, int position, float x, float y) {
    }

    @Override
    public boolean onLongClick(UItem item, android.view.View view, int position, float x, float y) {
        return false;
    }

    private UItem card(RichCardData data) {
        RichCardView view = new RichCardView(getContext());
        view.setData(data);
        LinearLayout wrapper = new LinearLayout(getContext());
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setGravity(Gravity.CENTER_HORIZONTAL);
        wrapper.setPadding(AndroidUtilities.dp(10), AndroidUtilities.dp(6), AndroidUtilities.dp(10), AndroidUtilities.dp(6));
        wrapper.addView(view, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return UItem.asCustom(wrapper);
    }

    private RichCardData developerCard() {
        RichCardData data = new RichCardData()
                .title(LocaleController.getString(R.string.NM_ABOUT_Name))
                .description(EMAIL)
                .logo(R.drawable.msg_settings_solar)
                .accent(0xff3d8bfd)
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_EmailAction), R.drawable.msg_email_solar, null,
                        () -> openEmail(EMAIL)).accent(true))
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_CopyEmail), R.drawable.msg_copy_solar, null,
                        () -> copy(EMAIL)))
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_TelegramAction), R.drawable.msg_channel_solar,
                        TELEGRAM_URL, null));
        return data;
    }

    private RichCardData linksCard() {
        return new RichCardData()
                .title(LocaleController.getString(R.string.NM_ABOUT_HeaderLinks))
                .logo(R.drawable.msg_link_2_solar)
                .accent(0xff2f9e75)
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_UpdatesChannel), R.drawable.msg_channel_solar,
                        UPDATES_URL, null).value("@SourceForging"))
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_TelegramChannel), R.drawable.msg_channel_solar,
                        TELEGRAM_URL, null))
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_SupportGroup), R.drawable.msg_groups_solar,
                        SUPPORT_URL, null))
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_Facebook), R.drawable.msg_share_solar,
                        FACEBOOK_URL, null));
    }

    private RichCardData donationCard() {
        return new RichCardData()
                .title(LocaleController.getString(R.string.NM_ABOUT_ShamCash))
                .description(SHAM_CASH_ID)
                .footer(LocaleController.getString(R.string.NM_ABOUT_CopyId))
                .logo(R.drawable.msg_payment_card_solar)
                .accent(0xffd19a2a)
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_CopyId), R.drawable.msg_copy_filled_solar, null,
                        () -> copy(SHAM_CASH_ID)).accent(true));
    }

    private RichCardData appCard() {
        String version = LocaleController.formatString(R.string.NM_ABOUT_Version, BuildVars.BUILD_VERSION_STRING);
        return new RichCardData()
                .title("NimarkoGram")
                .description(LocaleController.getString(R.string.NM_ABOUT_Description))
                .footer(version)
                .logo(R.drawable.msg_info_filled_solar)
                .accent(0xff7a5cff)
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_ShareApp), R.drawable.msg_share_solar, null,
                        this::shareApp).accent(true));
    }

    private void openEmail(String address) {
        if (getParentActivity() == null) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + address));
            getParentActivity().startActivity(intent);
        } catch (Exception e) {
            copy(address);
        }
    }

    private void copy(String value) {
        if (getContext() == null) {
            return;
        }
        AndroidUtilities.addToClipboard(value);
        try {
            Toast.makeText(getContext(), R.string.NM_ABOUT_Copied, Toast.LENGTH_SHORT).show();
        } catch (Resources.NotFoundException e) {
            Toast.makeText(getContext(), "Copied", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareApp() {
        if (getParentActivity() == null) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT,
                    LocaleController.getString(R.string.NM_ABOUT_ShareText) + "\n\n"
                            + LocaleController.getString(R.string.NM_ABOUT_UpdatesChannel) + ": " + UPDATES_URL + "\n"
                            + LocaleController.getString(R.string.NM_ABOUT_SupportGroup) + ": " + SUPPORT_URL);
            getParentActivity().startActivity(Intent.createChooser(intent, LocaleController.getString(R.string.NM_ABOUT_ShareApp)));
        } catch (Exception ignored) {
        }
    }
}
