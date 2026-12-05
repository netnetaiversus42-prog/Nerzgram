package org.telegram.messenger;

import java.util.ArrayList;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;

public final class NerzBulldozer {
    private static final int PAGE_SIZE = 100;

    public interface BulldozerCallback {
        void onProgress(int deletedCount);
        void onComplete(int totalDeleted);
    }

    private NerzBulldozer() {
    }

    public static void startBulldozer(int currentAccount, long dialogId,
                                      BulldozerCallback callback) {
        if (!NerzConfig.bulldozerEnabled) {
            complete(callback, 0);
            return;
        }
        searchAndDeleteBatch(currentAccount, dialogId, 0, 0, callback);
    }

    private static void searchAndDeleteBatch(int currentAccount, long dialogId,
                                             int offsetId, int totalDeleted,
                                             BulldozerCallback callback) {
        MessagesController messagesController = MessagesController.getInstance(currentAccount);
        ConnectionsManager connectionsManager = ConnectionsManager.getInstance(currentAccount);
        UserConfig userConfig = UserConfig.getInstance(currentAccount);

        TLRPC.TL_messages_search request = new TLRPC.TL_messages_search();
        request.peer = messagesController.getInputPeer(dialogId);
        request.from_id = messagesController.getInputPeer(userConfig.getClientUserId());
        if (request.peer == null || request.from_id == null) {
            complete(callback, totalDeleted);
            return;
        }

        request.q = "";
        request.filter = new TLRPC.TL_inputMessagesFilterEmpty();
        request.limit = PAGE_SIZE;
        request.offset_id = offsetId;

        connectionsManager.sendRequest(request, (response, error) -> {
            if (error != null || !(response instanceof TLRPC.messages_Messages)) {
                complete(callback, totalDeleted);
                return;
            }

            TLRPC.messages_Messages result = (TLRPC.messages_Messages) response;
            if (result.messages == null || result.messages.isEmpty()) {
                complete(callback, totalDeleted);
                return;
            }

            ArrayList<Integer> idsToDelete = new ArrayList<>();
            int nextOffset = 0;
            long ownUserId = userConfig.getClientUserId();

            for (TLRPC.Message message : result.messages) {
                if (message == null) {
                    continue;
                }
                if (nextOffset == 0 || message.id < nextOffset) {
                    nextOffset = message.id;
                }
                if (message.out || (message.from_id != null
                        && message.from_id.user_id == ownUserId)) {
                    idsToDelete.add(message.id);
                }
            }

            if (nextOffset <= 0 || (offsetId != 0 && nextOffset >= offsetId)) {
                complete(callback, totalDeleted);
                return;
            }

            if (!idsToDelete.isEmpty()) {
                messagesController.deleteMessages(idsToDelete, null, null,
                        dialogId, 0, true, 0);
            }

            int updatedTotal = totalDeleted + idsToDelete.size();
            AndroidUtilities.runOnUIThread(() -> {
                if (callback != null) {
                    callback.onProgress(updatedTotal);
                }
            });

            if (result.messages.size() < PAGE_SIZE) {
                complete(callback, updatedTotal);
            } else {
                Utilities.globalQueue.postRunnable(
                        () -> searchAndDeleteBatch(currentAccount, dialogId,
                                nextOffset, updatedTotal, callback),
                        450);
            }
        });
    }

    private static void complete(BulldozerCallback callback, int totalDeleted) {
        AndroidUtilities.runOnUIThread(() -> {
            if (callback != null) {
                callback.onComplete(totalDeleted);
            }
        });
    }
}
