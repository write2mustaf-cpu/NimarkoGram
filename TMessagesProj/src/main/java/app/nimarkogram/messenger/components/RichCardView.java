/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.components;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;

/** A self-contained card with a logo, title, description and real inline buttons. */
public class RichCardView extends LinearLayout {

    private final Theme.ResourcesProvider resourcesProvider;
    private final View accentBar;
    private final LinearLayout header;
    private final ImageView logoView;
    private final TextView titleView;
    private final TextView descriptionView;
    private final TextView footerView;
    private final LinearLayout buttonsView;

    public RichCardView(Context context) {
        this(context, null);
    }

    public RichCardView(Context context, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        this.resourcesProvider = resourcesProvider;
        setOrientation(VERTICAL);
        setPadding(AndroidUtilities.dp(14), AndroidUtilities.dp(14), AndroidUtilities.dp(14), AndroidUtilities.dp(14));
        setBackground(rounded(AndroidUtilities.dp(18), Theme.getColor(Theme.key_windowBackgroundWhite, resourcesProvider)));
        setElevation(AndroidUtilities.dp(2));

        accentBar = new View(context);
        accentBar.setVisibility(GONE);
        addView(accentBar, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 3, 0, 0, 0, 12));

        header = new LinearLayout(context);
        header.setOrientation(HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        addView(header, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        logoView = new ImageView(context);
        logoView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        logoView.setPadding(AndroidUtilities.dp(9), AndroidUtilities.dp(9), AndroidUtilities.dp(9), AndroidUtilities.dp(9));
        logoView.setBackground(rounded(AndroidUtilities.dp(14), Theme.getColor(Theme.key_windowBackgroundGray, resourcesProvider)));
        header.addView(logoView, LayoutHelper.createLinear(46, 46, Gravity.CENTER_VERTICAL, 0, 0, 12, 0));

        LinearLayout titles = new LinearLayout(context);
        titles.setOrientation(VERTICAL);
        header.addView(titles, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL));

        titleView = new TextView(context);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        titleView.setTypeface(AndroidUtilities.bold());
        titleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        titleView.setMaxLines(2);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titles.addView(titleView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        descriptionView = new TextView(context);
        descriptionView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        descriptionView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourcesProvider));
        descriptionView.setLineSpacing(AndroidUtilities.dp(2), 1f);
        titles.addView(descriptionView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 2, 0, 0));

        buttonsView = new LinearLayout(context);
        buttonsView.setOrientation(VERTICAL);
        addView(buttonsView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 12, 0, 0));

        footerView = new TextView(context);
        footerView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        footerView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourcesProvider));
        footerView.setVisibility(GONE);
        addView(footerView, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 10, 0, 0));
    }

    public void setData(RichCardData data) {
        if (data == null) {
            setVisibility(GONE);
            return;
        }
        setVisibility(VISIBLE);
        final int accent = data.accentColor != 0 ? data.accentColor : Theme.getColor(Theme.key_windowBackgroundWhiteBlueIcon, resourcesProvider);
        GradientDrawable card = rounded(AndroidUtilities.dp(18), Theme.getColor(Theme.key_windowBackgroundWhite, resourcesProvider));
        card.setStroke(AndroidUtilities.dp(1), withAlpha(accent, 0x33));
        setBackground(card);
        if (data.accentColor != 0) {
            accentBar.setBackground(rounded(AndroidUtilities.dp(2), accent));
            accentBar.setVisibility(VISIBLE);
        } else {
            accentBar.setVisibility(GONE);
        }
        titleView.setText(data.title);
        descriptionView.setText(data.description);
        descriptionView.setVisibility(TextUtils.isEmpty(data.description) ? GONE : VISIBLE);
        if (data.logoRes != 0) {
            try {
                logoView.setImageResource(data.logoRes);
                logoView.setColorFilter(data.accentColor != 0 ? data.accentColor : Theme.getColor(Theme.key_windowBackgroundWhiteBlueIcon, resourcesProvider));
                logoView.setVisibility(VISIBLE);
            } catch (Resources.NotFoundException e) {
                logoView.setVisibility(GONE);
            }
        } else {
            logoView.setVisibility(GONE);
        }
        footerView.setText(data.footer);
        footerView.setVisibility(TextUtils.isEmpty(data.footer) ? GONE : VISIBLE);

        buttonsView.removeAllViews();
        for (RichCardButton button : data.buttons) {
            buttonsView.addView(createButton(button, data.accentColor), LayoutHelper.createLinear(
                    LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, 0, 0, 0, 0, buttonsView.getChildCount() == 0 ? 0 : 8));
        }
        buttonsView.setVisibility(data.buttons.isEmpty() ? GONE : VISIBLE);
    }

    private View createButton(final RichCardButton data, int accentColor) {
        LinearLayout row = new LinearLayout(getContext());
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(AndroidUtilities.dp(12), 0, AndroidUtilities.dp(12), 0);
        row.setMinimumHeight(AndroidUtilities.dp(46));
        int color = accentColor != 0 ? accentColor : Theme.getColor(Theme.key_windowBackgroundWhiteBlueIcon, resourcesProvider);
        final Drawable buttonBackground = rounded(AndroidUtilities.dp(13),
                data.accent ? withAlpha(color, 0x22) : Theme.getColor(Theme.key_windowBackgroundGray, resourcesProvider));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(color, data.accent ? 0x44 : 0x22)), buttonBackground, null));

        if (data.iconRes != 0) {
            try {
                ImageView icon = new ImageView(getContext());
                icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                icon.setImageResource(data.iconRes);
                icon.setColorFilter(data.accent ? color : Theme.getColor(Theme.key_windowBackgroundWhiteGrayIcon, resourcesProvider));
                row.addView(icon, LayoutHelper.createLinear(20, 20, Gravity.CENTER_VERTICAL, 0, 0, 10, 0));
            } catch (Resources.NotFoundException ignored) {
            }
        }

        TextView label = new TextView(getContext());
        label.setText(data.label);
        label.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        label.setTypeface(data.accent ? AndroidUtilities.bold() : Typeface.DEFAULT);
        label.setTextColor(data.accent ? color : Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
        label.setMaxLines(2);
        label.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(label, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL));

        if (!TextUtils.isEmpty(data.value)) {
            TextView value = new TextView(getContext());
            value.setText(data.value);
            value.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
            value.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourcesProvider));
            value.setMaxLines(1);
            value.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            row.addView(value, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_VERTICAL, 8, 0, 0, 0));
        }

        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(v -> {
            if (data.action != null) {
                data.action.run();
            } else if (!TextUtils.isEmpty(data.url)) {
                Browser.openUrl(getContext(), data.url);
            }
        });
        return row;
    }

    private GradientDrawable rounded(int radius, int color) {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(radius);
        shape.setColor(color);
        return shape;
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00ffffff) | (alpha << 24);
    }
}
