/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.components;

/** One inline action displayed under a rich card. */
public final class RichCardButton {

    public final CharSequence label;
    public final int iconRes;
    public final String url;
    public final Runnable action;
    public CharSequence value;
    public boolean accent;

    public RichCardButton(CharSequence label, int iconRes, String url, Runnable action) {
        this.label = label;
        this.iconRes = iconRes;
        this.url = url;
        this.action = action;
    }

    public RichCardButton value(CharSequence value) {
        this.value = value;
        return this;
    }

    public RichCardButton accent(boolean accent) {
        this.accent = accent;
        return this;
    }
}
