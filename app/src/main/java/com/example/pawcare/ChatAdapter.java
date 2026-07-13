package com.example.pawcare;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;

/**
 * ChatAdapter — custom ArrayAdapter for the AI chat ListView.
 * Each row (list_item_chat.xml) contains BOTH a user bubble and an AI bubble.
 * Only the correct one is shown based on ChatMessage.isUser().
 * Follows Practical 04 custom ListView adapter pattern.
 */
public class ChatAdapter extends ArrayAdapter<ChatMessage> {

    private final Context              context;
    private final ArrayList<ChatMessage> messages;

    public ChatAdapter(Context context, ArrayList<ChatMessage> messages) {
        super(context, R.layout.list_item_chat, messages);
        this.context  = context;
        this.messages = messages;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            LayoutInflater inflater = LayoutInflater.from(context);
            convertView = inflater.inflate(R.layout.list_item_chat, parent, false);

            holder = new ViewHolder();
            holder.layoutUser  = convertView.findViewById(R.id.layoutUser);
            holder.layoutAI    = convertView.findViewById(R.id.layoutAI);
            holder.tvUserMsg   = convertView.findViewById(R.id.tvUserMessage);
            holder.tvAIMsg     = convertView.findViewById(R.id.tvAIMessage);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ChatMessage message = messages.get(position);

        if (message.isUser()) {
            // Show user bubble, hide AI bubble
            holder.layoutUser.setVisibility(View.VISIBLE);
            holder.layoutAI.setVisibility(View.GONE);
            holder.tvUserMsg.setText(message.getText());
        } else {
            // Show AI bubble, hide user bubble
            holder.layoutUser.setVisibility(View.GONE);
            holder.layoutAI.setVisibility(View.VISIBLE);
            holder.tvAIMsg.setText(message.getText());
        }

        return convertView;
    }

    static class ViewHolder {
        LinearLayout layoutUser;
        LinearLayout layoutAI;
        TextView     tvUserMsg;
        TextView     tvAIMsg;
    }
}
