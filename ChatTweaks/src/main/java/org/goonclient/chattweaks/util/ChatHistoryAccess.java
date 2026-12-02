package org.goonclient.chattweaks.util;

import org.goonclient.chattweaks.features.ChatHistoryEntry;

import java.util.List;

public interface ChatHistoryAccess {
    boolean chattweaks$isEmpty();

    List<ChatHistoryEntry> chattweaks$captureHistory();

    void chattweaks$beginSession(List<ChatHistoryEntry> restored, boolean clear, long sessionTime);
}
