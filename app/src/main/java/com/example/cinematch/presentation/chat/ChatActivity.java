package com.example.cinematch.presentation.chat;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematch.R;
import com.example.cinematch.model.chat.Message;
import com.example.cinematch.model.chat.OpenAiRequest;
import com.example.cinematch.model.chat.OpenAiResponse;
import com.example.cinematch.network.ApiManager; // ✅ Usunięto podwójny import
import com.example.cinematch.network.ApiService;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rvChat;
    private TextInputEditText etMessage;
    private FloatingActionButton btnSend, fabNewChat;
    private ProgressBar progressBar;
    private TextView retryText, tvChatHeader;

    private ChatAdapter adapter;
    private final List<Message> chatList = new ArrayList<>();
    private String lastPrompt = "";
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_chat);

        rvChat       = findViewById(R.id.rvChat);
        etMessage    = findViewById(R.id.etMessage);
        btnSend      = findViewById(R.id.btnSend);
        fabNewChat   = findViewById(R.id.fabNewChat);
        progressBar  = findViewById(R.id.progressBar);
        retryText    = findViewById(R.id.retryText);
        tvChatHeader = findViewById(R.id.tvChatHeader);

        sharedPreferences = getSharedPreferences("cinechat", Context.MODE_PRIVATE);

        rvChat.setLayoutManager(new LinearLayoutManager(this));
        rvChat.setItemAnimator(new DefaultItemAnimator());
        adapter = new ChatAdapter(chatList);
        rvChat.setAdapter(adapter);

        btnSend.setOnClickListener(v -> {
            String txt = etMessage.getText().toString().trim();
            if (!txt.isEmpty()) {
                etMessage.setText("");
                hideKeyboard();
                sendPrompt(txt);
            }
        });

        fabNewChat.setOnClickListener(v -> startNewChat("Cześć! W czym mogę pomóc?"));
        retryText.setOnClickListener(v -> sendPrompt(lastPrompt));

        if (chatList.isEmpty()) {
            // Zmieniono domyślny prompt na bardziej ogólny
            sendPrompt("Poleć mi jakiś ciekawy film na wieczór.");
        }
    }

    private void sendPrompt(String userInput) {
        lastPrompt = userInput;
        updateChatUI("user", userInput);
        showLoading(true);

        Message userMessage = new Message("user", userInput);
        OpenAiRequest request = new OpenAiRequest("gpt-3.5-turbo", Collections.singletonList(userMessage));

        // ✅ KLUCZOWA POPRAWKA: Używamy nowej, poprawnej metody z ApiManager
        ApiService api = ApiManager.getOpenAiApiService();
        Call<OpenAiResponse> call = api.getChatResponse(request);

        call.enqueue(new Callback<OpenAiResponse>() {
            @Override
            public void onResponse(Call<OpenAiResponse> call, Response<OpenAiResponse> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().choices != null && !response.body().choices.isEmpty()) {
                    try {
                        String reply = response.body().choices.get(0).message.getContent().trim();
                        updateChatUI("assistant", reply);
                        cacheLastResponse(reply);
                    } catch (Exception e) {
                        showRetry("⚠️ Błąd przetwarzania odpowiedzi AI.");
                    }
                } else {
                    showRetry("⚠️ Nie udało się uzyskać odpowiedzi od AI.");
                }
            }

            @Override
            public void onFailure(Call<OpenAiResponse> call, Throwable t) {
                showLoading(false);
                String cached = getCachedResponse();
                if (!cached.isEmpty()) {
                    updateChatUI("assistant", "🔁 Odpowiedź offline: " + cached);
                } else {
                    showRetry("🚫 Brak połączenia z AI. Kliknij, by spróbować ponownie.");
                }
            }
        });
    }

    private void updateChatUI(String role, String content) {
        chatList.add(new Message(role, content));
        adapter.notifyItemInserted(chatList.size() - 1);
        rvChat.smoothScrollToPosition(chatList.size() - 1);
    }

    private void showLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        retryText.setVisibility(View.GONE);
    }

    private void showRetry(String msg) {
        retryText.setText(msg);
        retryText.setVisibility(View.VISIBLE);
    }

    private void cacheLastResponse(String response) {
        sharedPreferences.edit().putString("last_ai_reply", response).apply();
    }

    private String getCachedResponse() {
        return sharedPreferences.getString("last_ai_reply", "");
    }

    private void hideKeyboard() {
        try {
            View view = this.getCurrentFocus();
            if (view != null) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        } catch (Exception ignored) {}
    }

    private void startNewChat(String initialPrompt) {
        chatList.clear();
        adapter.notifyDataSetChanged();
        sendPrompt(initialPrompt);
    }
}