package com.example.pawcare;

/**
 * ChatMessage.java — data model for one chat bubble.
 * isUser = true  → shown as a right-aligned green bubble (user message)
 * isUser = false → shown as a left-aligned white bubble (AI message)
 */
public class ChatMessage {
    private final String  text;
    private final boolean isUser; // true = user, false = AI

    public ChatMessage(String text, boolean isUser) {
        this.text   = text;
        this.isUser = isUser;
    }

    public String  getText()   { return text;   }
    public boolean isUser()    { return isUser; }
}
