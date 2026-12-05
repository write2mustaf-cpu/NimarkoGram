/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.components;

import java.util.ArrayList;
import java.util.List;

/** Immutable-by-convention description of a rich card with inline actions. */
public final class RichCardData {

    public CharSequence title;
    public CharSequence description;
    public CharSequence footer;
    public int logoRes;
    public int accentColor;
    public final List<RichCardButton> buttons = new ArrayList<>();

    public RichCardData title(CharSequence value) {
        title = value;
        return this;
    }

    public RichCardData description(CharSequence value) {
        description = value;
        return this;
    }

    public RichCardData footer(CharSequence value) {
        footer = value;
        return this;
    }

    public RichCardData logo(int resId) {
        logoRes = resId;
        return this;
    }

    public RichCardData accent(int color) {
        accentColor = color;
        return this;
    }

    public RichCardData addButton(RichCardButton button) {
        if (button != null) {
            buttons.add(button);
        }
        return this;
    }

    public RichCardData addButton(CharSequence label, int iconRes, String url) {
        return addButton(new RichCardButton(label, iconRes, url, null));
    }

    public RichCardData addButton(CharSequence label, int iconRes, Runnable action) {
        return addButton(new RichCardButton(label, iconRes, null, action));
    }
}
