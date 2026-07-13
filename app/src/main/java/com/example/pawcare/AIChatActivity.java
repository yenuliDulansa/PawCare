package com.example.pawcare;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AIChatActivity — FINAL VERSION (Groq API)
 *
 * Switched from Gemini to Groq API because:
 *  - Groq gives a simple gsk_ API key with no OAuth complications
 *  - Groq is completely free with generous rate limits
 *  - Groq responses are faster than Gemini free tier
 *
 * For report documentation:
 *  PURPOSE  : Pet health Q&A chatbot
 *  MODEL    : LLaMA 3 (llama3-8b-8192) via Groq API
 *  INPUT    : User question + system prompt (JSON body)
 *  OUTPUT   : AI-generated pet health advice
 *  API CALL : POST https://api.groq.com/openai/v1/chat/completions
 *             Authorization: Bearer gsk_...
 */
public class AIChatActivity extends AppCompatActivity {

    private ListView             listViewChat;
    private TextInputEditText    etMessage;
    private ImageButton          btnSend;
    private TextView             tvTyping;

    private ChatAdapter            chatAdapter;
    private ArrayList<ChatMessage> chatMessages;

    private final ExecutorService executor    = Executors.newSingleThreadExecutor();
    private final Handler         mainHandler = new Handler(Looper.getMainLooper());

    // Minimum gap between requests to avoid spam
    private long lastRequestTime = 0;
    private static final long MIN_GAP = 2000; // 2 seconds

    // Groq model names to try in order — if one fails, try the next
    private static final String[] MODELS = {
            "llama-3.1-8b-instant",
            "llama-3.3-70b-versatile",
            "gemma2-9b-it"
    };

    private static final String SYSTEM_PROMPT =
            "You are PawCare AI, a friendly and knowledgeable pet health assistant. " +
                    "Answer questions about pet health, behaviour, nutrition, vaccinations, and care " +
                    "in simple, clear language. Keep responses under 150 words. " +
                    "Always recommend consulting a qualified veterinarian for serious medical concerns. " +
                    "Never definitively diagnose a disease.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_chat);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        listViewChat = findViewById(R.id.listViewChat);
        etMessage    = findViewById(R.id.etMessage);
        btnSend      = findViewById(R.id.btnSend);
        tvTyping     = findViewById(R.id.tvTyping);

        chatMessages = new ArrayList<>();
        chatAdapter  = new ChatAdapter(this, chatMessages);
        listViewChat.setAdapter(chatAdapter);

        // Welcome message
        addAIMessage("Hi! 🐾 I'm PawCare AI. Ask me anything about your pet's health, " +
                "diet, vaccinations, or behaviour!");

        // Bottom navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(R.id.nav_ai);
            bottomNav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(this, HomeActivity.class));
                    return true;
                } else if (id == R.id.nav_reminders) {
                    startActivity(new Intent(this, RemindersActivity.class));
                    return true;
                }
                return true;
            });
        }

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String userText = etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(userText)) return;

        // Rate limit guard
        long now = System.currentTimeMillis();
        if (now - lastRequestTime < MIN_GAP) {
            addAIMessage("⏳ Please wait a moment before sending another message.");
            return;
        }
        lastRequestTime = now;

        // Show user bubble
        chatMessages.add(new ChatMessage(userText, true));
        chatAdapter.notifyDataSetChanged();
        scrollToBottom();

        etMessage.setText("");
        btnSend.setEnabled(false);
        tvTyping.setVisibility(View.VISIBLE);

        String apiKey = getString(R.string.groq_api_key);

        executor.execute(() -> {
            String reply = callWithFallback(userText, apiKey);
            mainHandler.post(() -> {
                tvTyping.setVisibility(View.GONE);
                btnSend.setEnabled(true);
                addAIMessage(reply);
            });
        });
    }

    /**
     * Tries each model in MODELS[] until one succeeds.
     * Waits 3 seconds between attempts on rate limit.
     */
    private String callWithFallback(String userMessage, String apiKey) {
        if (apiKey.trim().isEmpty()) {
            return "⚠️ API key not set. Add your Groq key to res/values/strings.xml";
        }

        for (int i = 0; i < MODELS.length; i++) {
            String result = callGroqAPI(userMessage, apiKey, MODELS[i]);

            if (result != null) {
                return result; // success
            }

            // null = rate limited, try next model
            if (i < MODELS.length - 1) {
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
            }
        }

        return "⏳ The AI is busy right now. Please wait 15 seconds and try again.";
    }

    /**
     * Calls the Groq API with the OpenAI-compatible chat completions endpoint.
     *
     * Request format:
     * POST https://api.groq.com/openai/v1/chat/completions
     * Authorization: Bearer gsk_...
     * {
     *   "model": "llama3-8b-8192",
     *   "messages": [
     *     { "role": "system", "content": "system prompt..." },
     *     { "role": "user",   "content": "user question..." }
     *   ],
     *   "max_tokens": 300
     * }
     *
     * Response format:
     * { "choices": [{ "message": { "content": "AI reply..." } }] }
     *
     * Returns AI text on success, null on 429, error string on other failures.
     */
    private String callGroqAPI(String userMessage, String apiKey, String model) {
        try {
            URL url = new URL("https://api.groq.com/openai/v1/chat/completions");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setDoOutput(true);
            conn.setConnectTimeout(20000);
            conn.setReadTimeout(20000);

            // Build JSON body: system message + user message
            JSONObject systemMsg = new JSONObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_PROMPT);

            JSONObject userMsg = new JSONObject();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);

            JSONArray messages = new JSONArray();
            messages.put(systemMsg);
            messages.put(userMsg);

            JSONObject body = new JSONObject();
            body.put("model", model);
            body.put("messages", messages);
            body.put("max_tokens", 300);

            // Send request
            OutputStream os = conn.getOutputStream();
            os.write(body.toString().getBytes("UTF-8"));
            os.flush();
            os.close();

            int code = conn.getResponseCode();

            if (code == 200) {
                // Parse response
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();

                JSONObject response = new JSONObject(sb.toString());
                String aiText = response
                        .getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content");

                return aiText.trim();

            } else if (code == 429) {
                // Rate limited — try next model
                if (conn.getErrorStream() != null) conn.getErrorStream().close();
                return null;

            } else {
                if (conn.getErrorStream() != null) conn.getErrorStream().close();
                if (code == 401) return "⚠️ Invalid API key. Check your Groq key in strings.xml";
                if (code == 403) return "⚠️ Access denied. Check your Groq API key.";
                return "⚠️ API error " + code + ". Please try again.";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "⚠️ Connection error. Check your internet and try again.";
        }
    }

    private void addAIMessage(String text) {
        chatMessages.add(new ChatMessage(text, false));
        chatAdapter.notifyDataSetChanged();
        scrollToBottom();
    }

    private void scrollToBottom() {
        listViewChat.post(() ->
                listViewChat.smoothScrollToPosition(chatMessages.size() - 1));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}