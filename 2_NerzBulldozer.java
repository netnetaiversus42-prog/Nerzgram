package org.telegram.messenger;

import java.util.ArrayList;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

public class NerzBulldozer {

    public interface BulldozerCallback {
        void onProgress(int deletedCount);
        void onComplete(int totalDeleted);
    }

    public static void startBulldozer(int currentAccount, long dialogId, BulldozerCallback callback) {
        if (!NerzConfig.bulldozerEnabled) return;
        searchAndDeleteBatch(currentAccount, dialogId, 0, 0, callback);
    }

    private static void searchAndDeleteBatch(int currentAccount, long dialogId, int offsetId, int totalDeleted, BulldozerCallback callback) {
        MessagesController messagesController = MessagesController.getInstance(currentAccount);
        ConnectionsManager connectionsManager = ConnectionsManager.getInstance(currentAccount);
        UserConfig userConfig = UserConfig.getInstance(currentAccount);

        TLRPC.TL_messages_search req = new TLRPC.TL_messages_search();
        req.peer = messagesController.getInputPeer(dialogId);
        if (req.peer == null) {
            if (callback != null) callback.onComplete(totalDeleted);
            return;
        }
        req.q = "";
        req.filter = new TLRPC.TL_inputMessagesFilterEmpty();
        req.from_id = messagesController.getInputPeer(userConfig.getClientUserId());
        req.limit = 100;
        req.offset_id = offsetId;

        connectionsManager.sendRequest(req, (response, error) -> {
            if (error != null || !(response instanceof TLRPC.messages_Messages)) {
                AndroidUtilities.runOnUIThread(() -> {
                    if (callback != null) callback.onComplete(totalDeleted);
                });
                return;
            }

            TLRPC.messages_Messages res = (TLRPC.messages_Messages) response;
            if (res.messages == null || res.messages.isEmpty()) {
                AndroidUtilities.runOnUIThread(() -> {
                    if (callback != null) callback.onComplete(totalDeleted);
                });
                return;
            }

            ArrayList<Integer> idsToDelete = new ArrayList<>();
            int lastId = offsetId;

            for (TLRPC.Message msg : res.messages) {
                if (msg.out || msg.from_id != null && msg.from_id.user_id == userConfig.getClientUserId()) {
                    idsToDelete.add(msg.id);
                }
                if (lastId == 0 || msg.id < lastId) {
                    lastId = msg.id;
                }
            }

            if (!idsToDelete.isEmpty()) {
                messagesController.deleteMessages(idsToDelete, null, null, dialogId, 0, true, 0);
            }

            int updatedTotal = totalDeleted + idsToDelete.size();
            int nextOffset = lastId;

            AndroidUtilities.runOnUIThread(() -> {
                if (callback != null) callback.onProgress(updatedTotal);
            });

            if (res.messages.size() < 100) {
                AndroidUtilities.runOnUIThread(() -> {
                    if (callback != null) callback.onComplete(updatedTotal);
                });
            } else {
                Utilities.globalQueue.postRunnable(() -> {
                    searchAndDeleteBatch(currentAccount, dialogId, nextOffset, updatedTotal, callback);
                }, 450);
            }
        });
    }
}
