/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences.advanced;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

import app.nimarkogram.messenger.components.RichCardButton;
import app.nimarkogram.messenger.components.RichCardData;
import app.nimarkogram.messenger.components.RichCardView;
import app.nimarkogram.messenger.preferences.BasePreferencesActivity;

public class ChatPreviewActivity extends BasePreferencesActivity {

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.NM_ADV_PreviewChat);
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(LocaleController.getString(R.string.NM_ADV_PreviewChat)));

        LinearLayout column = new LinearLayout(getContext());
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(6), AndroidUtilities.dp(12), AndroidUtilities.dp(6));
        column.addView(bubble(LocaleController.getString(R.string.NM_ABOUT_Description), false),
                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.START, 0, 6, 0, 6));
        column.addView(bubble(LocaleController.getString(R.string.NM_ABOUT_Name), true),
                LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.END, 0, 6, 0, 6));

        RichCardView card = new RichCardView(getContext());
        card.setData(new RichCardData()
                .title("NimarkoGram")
                .description(LocaleController.getString(R.string.NM_ABOUT_Description))
                .footer("@SourceForging")
                .logo(R.drawable.msg_channel_solar)
                .accent(0xff3d8bfd)
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_UpdatesChannel),
                        R.drawable.msg_channel_solar, AboutPreferencesActivity.UPDATES_URL, null).accent(true))
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_SupportGroup),
                        R.drawable.msg_groups_solar, AboutPreferencesActivity.SUPPORT_URL, null))
                .addButton(new RichCardButton(LocaleController.getString(R.string.NM_ABOUT_ShareApp),
                        R.drawable.msg_share_solar, null, this::shareApp)));
        column.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 10, 0, 10));

        items.add(UItem.asCustom(column));
        items.add(UItem.asShadow(LocaleController.getString(R.string.NM_ADV_AutoSaved)));
    }

    private TextView bubble(String text, boolean outgoing) {
        TextView view = new TextView(getContext());
        view.setText(text);
        view.setTextSize(16);
        view.setTextColor(Theme.getColor(outgoing ? Theme.key_chat_messageTextOut : Theme.key_chat_messageTextIn));
        view.setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(9), AndroidUtilities.dp(14), AndroidUtilities.dp(9));
        view.setMaxWidth(AndroidUtilities.dp(300));

        GradientDrawable background = new GradientDrawable();
        background.setColor(Theme.getColor(outgoing ? Theme.key_chat_outBubble : Theme.key_chat_inBubble));
        float large = AndroidUtilities.dp(18);
        float small = AndroidUtilities.dp(5);
        background.setCornerRadii(outgoing
                ? new float[]{large, large, large, large, small, small, large, large}
                : new float[]{large, large, large, large, large, large, small, small});
        view.setBackground(background);
        return view;
    }

    private void shareApp() {
        if (getParentActivity() == null) {
            return;
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, LocaleController.getString(R.string.NM_ABOUT_ShareText)
                + "\n\n" + AboutPreferencesActivity.UPDATES_URL);
        getParentActivity().startActivity(Intent.createChooser(intent,
                LocaleController.getString(R.string.NM_ABOUT_ShareApp)));
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
    }

    @Override
    public boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
