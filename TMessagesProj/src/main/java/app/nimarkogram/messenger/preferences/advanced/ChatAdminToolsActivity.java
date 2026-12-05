/* Modifications Copyright (C) 2026 Ettacent */

package app.nimarkogram.messenger.preferences.advanced;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ChannelAdminLogActivity;
import org.telegram.messenger.ChatObject;
import org.telegram.ui.ChatActivity;
import org.telegram.ui.ChatEditActivity;
import org.telegram.ui.ChatUsersActivity;
import org.telegram.ui.Components.AlertsCreator;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.ManageLinksActivity;
import org.telegram.ui.StatisticActivity;

import java.util.ArrayList;

import app.nimarkogram.messenger.preferences.BasePreferencesActivity;
import app.nimarkogram.messenger.preferences.helpers.SettingsHelper;

public class ChatAdminToolsActivity extends BasePreferencesActivity {

    private final long chatId;
    private final ArrayList<AdvancedSettings.Option> options;

    public ChatAdminToolsActivity(long chatId) {
        this.chatId = chatId;
        this.options = new ArrayList<>(AdvancedSettings.options(AdvancedSettings.Section.ADMIN));
    }

    @Override
    public String getTitle() {
        return LocaleController.getString(R.string.NM_ADMIN_Title);
    }

    @Override
    public void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        TLRPC.Chat chat = getMessagesController().getChat(chatId);
        items.add(UItem.asHeader(chat != null && chat.title != null ? chat.title : LocaleController.getString(R.string.NM_ADMIN_Title)));
        items.add(UItem.asShadow(LocaleController.getString(R.string.NM_ADMIN_Overview)));

        items.add(UItem.asButton(1, R.drawable.msg_admins_solar, LocaleController.getString(R.string.NM_ADMIN_Administrators)));
        items.add(UItem.asButton(2, R.drawable.msg_user_remove_solar, LocaleController.getString(R.string.NM_ADMIN_Banned)));
        items.add(UItem.asButton(6, R.drawable.msg_groups_solar, LocaleController.getString(R.string.NM_ADMIN_Members)));
        final boolean channel = chat != null && ChatObject.isChannel(chat);
        if (channel) {
            items.add(UItem.asButton(3, R.drawable.msg_log_solar, LocaleController.getString(R.string.NM_ADMIN_Log)));
            items.add(UItem.asButton(4, R.drawable.msg_link_2_solar, LocaleController.getString(R.string.NM_ADMIN_Links)));
        }
        items.add(UItem.asButton(5, R.drawable.msg_settings_solar, LocaleController.getString(R.string.NM_ADMIN_Permissions)));
        final TLRPC.ChatFull info = getMessagesController().getChatFull(chatId);
        if (info != null && info.can_view_stats) {
            items.add(UItem.asButton(7, R.drawable.msg_stats_solar, LocaleController.getString(R.string.NM_ADMIN_Statistics)));
        }
        items.add(UItem.asButton(14, R.drawable.msg_info_solar, LocaleController.getString(R.string.NM_ADMIN_CopyInfo)));
        items.add(UItem.asButton(15, R.drawable.msg_share_solar, LocaleController.getString(R.string.NM_ADMIN_ShareChat)));
        items.add(UItem.asButton(16, R.drawable.msg_message_solar, LocaleController.getString(R.string.NM_ADMIN_OpenChat)));
        items.add(UItem.asButton(8, R.drawable.msg_copy_solar, LocaleController.getString(R.string.NM_ADMIN_CopyId)));
        if (chat != null && !TextUtils.isEmpty(chat.username)) {
            items.add(UItem.asButton(9, R.drawable.msg_link_2_solar, LocaleController.getString(R.string.NM_ADMIN_CopyLink)));
            items.add(UItem.asButton(11, R.drawable.msg_filled_menu_users_solar, LocaleController.getString(R.string.NM_ADMIN_CopyUsername)));
        }
        if (chat != null && !TextUtils.isEmpty(chat.title)) {
            items.add(UItem.asButton(12, R.drawable.msg_copy_solar, LocaleController.getString(R.string.NM_ADMIN_CopyTitle)));
        }
        if (chat != null && ChatObject.canAddUsers(chat)) {
            items.add(UItem.asButton(13, R.drawable.msg_link_2_solar, LocaleController.getString(R.string.NM_ADMIN_CopyInvite)));
            items.add(UItem.asButton(17, R.drawable.msg_delete_solar, LocaleController.getString(R.string.NM_ADMIN_RevokeInvite)));
        }
        if (info != null && info.linked_chat_id != 0) {
            items.add(UItem.asButton(10, R.drawable.msg_discussion_solar, LocaleController.getString(R.string.NM_ADMIN_Discussion)));
        }
        items.add(UItem.asShadow(null));

        items.add(UItem.asHeader(LocaleController.getString(R.string.NM_ADV_SectionAdmin)));
        for (int i = 0; i < options.size(); i++) {
            AdvancedSettings.Option option = options.get(i);
            UItem item = SettingsHelper.asSwitchCG(1000 + i,
                    LocaleController.getString(option.titleRes),
                    option.descRes != 0 ? LocaleController.getString(option.descRes) : null);
            item.setChecked(option.get());
            items.add(item);
        }
        items.add(UItem.asButton(-100, R.drawable.msg_retry_solar, LocaleController.getString(R.string.NM_ADV_ResetSection)));
        items.add(UItem.asShadow(LocaleController.getString(R.string.NM_ADV_AutoSaved)));
    }

    @Override
    public void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case 1: {
                Bundle args = new Bundle();
                args.putLong("chat_id", chatId);
                args.putInt("type", ChatUsersActivity.TYPE_ADMIN);
                presentFragment(new ChatUsersActivity(args));
                return;
            }
            case 2: {
                TLRPC.Chat chat = getMessagesController().getChat(chatId);
                Bundle args = new Bundle();
                args.putLong("chat_id", chatId);
                args.putInt("type", chat != null && ChatObject.isChannel(chat)
                        ? ChatUsersActivity.TYPE_BANNED : ChatUsersActivity.TYPE_KICKED);
                presentFragment(new ChatUsersActivity(args));
                return;
            }
            case 3: {
                TLRPC.Chat chat = getMessagesController().getChat(chatId);
                if (chat != null && ChatObject.isChannel(chat)) {
                    presentFragment(new ChannelAdminLogActivity(chat));
                }
                return;
            }
            case 4: {
                TLRPC.Chat chat = getMessagesController().getChat(chatId);
                if (chat != null && ChatObject.isChannel(chat)) {
                    presentFragment(new ManageLinksActivity(Math.abs(chatId), 0, 0));
                }
                return;
            }
            case 5: {
                Bundle args = new Bundle();
                args.putLong("chat_id", chatId);
                presentFragment(new ChatEditActivity(args));
                return;
            }
            case 6: {
                Bundle args = new Bundle();
                args.putLong("chat_id", chatId);
                args.putInt("type", ChatUsersActivity.TYPE_USERS);
                presentFragment(new ChatUsersActivity(args));
                return;
            }
            case 7: {
                Bundle args = new Bundle();
                args.putLong("chat_id", chatId);
                presentFragment(new StatisticActivity(args));
                return;
            }
            case 8:
                copyAndToast(String.valueOf(chatId));
                return;
            case 9: {
                TLRPC.Chat chat = getMessagesController().getChat(chatId);
                if (chat != null && !TextUtils.isEmpty(chat.username)) {
                    copyAndToast("https://t.me/" + chat.username);
                }
                return;
            }
            case 10: {
                TLRPC.ChatFull info = getMessagesController().getChatFull(chatId);
                if (info != null && info.linked_chat_id != 0) {
                    Bundle args = new Bundle();
                    args.putLong("chat_id", info.linked_chat_id);
                    presentFragment(new ChatActivity(args));
                }
                return;
            }
            case 11: {
                TLRPC.Chat chat = getMessagesController().getChat(chatId);
                if (chat != null && !TextUtils.isEmpty(chat.username)) {
                    copyAndToast("@" + chat.username);
                }
                return;
            }
            case 12: {
                TLRPC.Chat chat = getMessagesController().getChat(chatId);
                if (chat != null && !TextUtils.isEmpty(chat.title)) {
                    copyAndToast(chat.title);
                }
                return;
            }
            case 13:
                copyInviteLink();
                return;
            case 14:
                copyAndToast(buildChatInfo());
                return;
            case 15:
                shareChatInfo();
                return;
            case 16:
                presentFragment(ChatActivity.of(chatId));
                return;
            case 17:
                confirmRevokeInvite();
                return;
            case -100:
                confirmResetOptions();
                return;
        }
        int index = item.id - 1000;
        if (index < 0 || index >= options.size()) {
            return;
        }
        AdvancedSettings.Option option = options.get(index);
        boolean value = !option.get();
        option.set(value);
        item.checked = value;
        SettingsHelper.updateCheckState(view, value);
    }

    private void copyAndToast(String text) {
        if (getParentActivity() == null) {
            return;
        }
        AndroidUtilities.addToClipboard(text);
        Toast.makeText(getParentActivity(), R.string.NM_ADMIN_Copied, Toast.LENGTH_SHORT).show();
    }

    private void confirmResetOptions() {
        if (getParentActivity() == null || options.isEmpty()) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(LocaleController.getString(R.string.NM_ADV_ResetSection));
        builder.setMessage(LocaleController.formatString(R.string.NM_ADV_ResetSectionConfirm, options.size()));
        builder.setPositiveButton(LocaleController.getString(R.string.NM_ADV_ResetSection), (dialog, which) -> {
            for (AdvancedSettings.Option option : options) {
                option.set(option.defaultValue);
            }
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        builder.setNegativeButton(LocaleController.getString(R.string.Cancel), null);
        showDialog(builder.create());
    }

    private String buildChatInfo() {
        TLRPC.Chat chat = getMessagesController().getChat(chatId);
        String title = chat != null && !TextUtils.isEmpty(chat.title) ? chat.title : String.valueOf(chatId);
        int members = 0;
        if (chat != null) {
            members = chat.participants_count;
        }
        TLRPC.ChatFull info = getMessagesController().getChatFull(chatId);
        if (info != null && info.participants_count > 0) {
            members = info.participants_count;
        }
        String type;
        if (chat != null && ChatObject.isChannel(chat)) {
            type = LocaleController.getString(chat.megagroup ? R.string.NM_ADMIN_TypeSupergroup : R.string.NM_ADMIN_TypeChannel);
        } else {
            type = LocaleController.getString(R.string.NM_ADMIN_TypeGroup);
        }
        StringBuilder builder = new StringBuilder(title);
        builder.append('\n').append(LocaleController.getString(R.string.NM_ADMIN_InfoId)).append(": ").append(chatId);
        builder.append('\n').append(LocaleController.getString(R.string.NM_ADMIN_InfoType)).append(": ").append(type);
        builder.append('\n').append(LocaleController.getString(R.string.NM_ADMIN_InfoMembers)).append(": ").append(members);
        if (chat != null && !TextUtils.isEmpty(chat.username)) {
            builder.append('\n').append(LocaleController.getString(R.string.NM_ADMIN_InfoUsername)).append(": @").append(chat.username);
        }
        return builder.toString();
    }

    private void shareChatInfo() {
        if (getParentActivity() == null) {
            return;
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, LocaleController.getString(R.string.NM_ADMIN_ShareSubject));
        intent.putExtra(Intent.EXTRA_TEXT, buildChatInfo());
        getParentActivity().startActivity(Intent.createChooser(intent, LocaleController.getString(R.string.NM_ADMIN_ShareChat)));
    }

    private void confirmRevokeInvite() {
        AlertsCreator.showSimpleConfirmAlert(this,
                LocaleController.getString(R.string.NM_ADMIN_RevokeInvite),
                LocaleController.getString(R.string.NM_ADMIN_RevokeInviteMessage),
                LocaleController.getString(R.string.RevokeLink), true, this::revokeInviteLink);
    }

    private void revokeInviteLink() {
        if (getParentActivity() == null) {
            return;
        }
        TLRPC.InputPeer peer = getMessagesController().getInputPeer(chatId);
        if (peer == null) {
            Toast.makeText(getParentActivity(), R.string.NM_ADMIN_RevokeFailed, Toast.LENGTH_SHORT).show();
            return;
        }
        TLRPC.TL_messages_exportChatInvite export = new TLRPC.TL_messages_exportChatInvite();
        export.peer = peer;
        export.legacy_revoke_permanent = true;
        getConnectionsManager().sendRequest(export, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (getParentActivity() == null) {
                return;
            }
            if (error == null && response instanceof TLRPC.TL_chatInviteExported) {
                TLRPC.TL_chatInviteExported invite = (TLRPC.TL_chatInviteExported) response;
                TLRPC.ChatFull info = getMessagesController().getChatFull(chatId);
                if (info != null) {
                    info.exported_invite = invite;
                }
                if (!TextUtils.isEmpty(invite.link)) {
                    AndroidUtilities.addToClipboard(invite.link);
                    Toast.makeText(getParentActivity(), R.string.NM_ADMIN_RevokeDoneCopied, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getParentActivity(), R.string.NM_ADMIN_RevokeDone, Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getParentActivity(), R.string.NM_ADMIN_RevokeFailed, Toast.LENGTH_SHORT).show();
            }
        }));
    }

    private void copyInviteLink() {
        if (getParentActivity() == null) {
            return;
        }
        TLRPC.InputPeer peer = getMessagesController().getInputPeer(chatId);
        if (peer == null) {
            Toast.makeText(getParentActivity(), R.string.NM_ADMIN_InviteFailed, Toast.LENGTH_SHORT).show();
            return;
        }
        TLRPC.TL_messages_exportChatInvite req = new TLRPC.TL_messages_exportChatInvite();
        req.peer = peer;
        getConnectionsManager().sendRequest(req, (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (getParentActivity() == null) {
                return;
            }
            if (response instanceof TLRPC.TL_chatInviteExported) {
                String link = ((TLRPC.TL_chatInviteExported) response).link;
                if (!TextUtils.isEmpty(link)) {
                    AndroidUtilities.addToClipboard(link);
                    Toast.makeText(getParentActivity(), R.string.NM_ADMIN_Copied, Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            Toast.makeText(getParentActivity(), R.string.NM_ADMIN_InviteFailed, Toast.LENGTH_SHORT).show();
        }));
    }

    @Override
    public boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
