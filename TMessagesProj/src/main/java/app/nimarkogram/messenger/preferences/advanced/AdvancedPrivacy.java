/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences.advanced;

import org.telegram.messenger.ContactsController;
import org.telegram.messenger.UserConfig;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_account;

/** Applies the advanced privacy toggles that must be mirrored to Telegram's servers. */
public final class AdvancedPrivacy {

    private AdvancedPrivacy() {
    }

    public static void applyLastSeen(boolean hidden) {
        send(new TLRPC.TL_inputPrivacyKeyStatusTimestamp(),
                hidden ? new TLRPC.TL_inputPrivacyValueDisallowAll() : new TLRPC.TL_inputPrivacyValueAllowAll(),
                ContactsController.PRIVACY_RULES_TYPE_LASTSEEN);
    }

    public static void applyUnknownCalls(boolean blocked) {
        send(new TLRPC.TL_inputPrivacyKeyPhoneCall(),
                blocked ? new TLRPC.TL_inputPrivacyValueAllowContacts() : new TLRPC.TL_inputPrivacyValueAllowAll(),
                ContactsController.PRIVACY_RULES_TYPE_CALLS);
    }

    private static void send(TLRPC.InputPrivacyKey key, TLRPC.InputPrivacyRule rule, int rulesType) {
        final int account = UserConfig.selectedAccount;
        if (account < 0 || account >= UserConfig.MAX_ACCOUNT_COUNT) {
            return;
        }
        TL_account.setPrivacy req = new TL_account.setPrivacy();
        req.key = key;
        req.rules.add(rule);
        ConnectionsManager.getInstance(account).sendRequest(req, (response, error) -> {
            if (error == null && response instanceof TL_account.privacyRules) {
                ContactsController.getInstance(account)
                        .setPrivacyRules(((TL_account.privacyRules) response).rules, rulesType);
            }
        }, ConnectionsManager.RequestFlagFailOnServerErrors);
    }
}
