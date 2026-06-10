package fr.ensisa.ensishare;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import fr.ensisa.ensishare.ai.callback.AIResultCallback;
import fr.ensisa.ensishare.ai.config.AIConfig;
import fr.ensisa.ensishare.ai.exception.AIProviderException;
import fr.ensisa.ensishare.ai.manager.AIProviderManager;
import fr.ensisa.ensishare.ai.model.AIMessage;
import fr.ensisa.ensishare.ai.model.AIRequest;
import fr.ensisa.ensishare.ai.model.AIResponse;

public class AideActivity extends BaseNavigationActivity {

    private static final String CONVERSATION_PREFS = "assistant_conversations";
    private static final String CONVERSATION_KEY_PREFIX = "messages_";
    private static final String JSON_ROLE = "role";
    private static final String JSON_CONTENT = "content";
    private static final Pattern MARKDOWN_BULLET_PATTERN =
            Pattern.compile("(?m)^\\s*[-*+]\\s+");
    private static final Pattern MARKDOWN_HEADING_PATTERN =
            Pattern.compile("(?m)^\\s*#{1,6}\\s+(.+)$");
    private static final Pattern MARKDOWN_ITALIC_PATTERN =
            Pattern.compile("(?<!\\*)\\*([^*\\n]+)\\*(?!\\*)");
    private static final Pattern IMPORTANT_TEXT_PATTERN =
            Pattern.compile("\\*\\*(.+?)\\*\\*");

    private final List<AIMessage> conversationHistory = new ArrayList<>();

    private AIProviderManager aiProviderManager;
    private LinearLayout chatMessages;
    private ScrollView chatScroll;
    private EditText editMessage;
    private ImageButton btnSend;
    private ImageButton btnClearConversation;
    private TextView loadingBubble;
    private int initialChatChildCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aide);

        aiProviderManager = ((EnsiShareApplication) getApplication())
                .getAIProviderManager();
        chatMessages = findViewById(R.id.chatMessages);
        chatScroll = findViewById(R.id.chatScroll);
        editMessage = findViewById(R.id.editMessage);
        btnSend = findViewById(R.id.btnSend);
        btnClearConversation = findViewById(R.id.btnClearConversation);
        initialChatChildCount = chatMessages.getChildCount();

        restoreConversation();

        bindSuggestion(R.id.suggestionCours, "Comment faire une demande de bourse ?");
        bindSuggestion(R.id.suggestionRevision, "Aide-moi à trouver un stage");
        bindSuggestion(
                R.id.suggestionOrientation,
                "Quelles sont les filières de l'ENSISA ?"
        );

        btnSend.setOnClickListener(v -> sendMessage());
        btnClearConversation.setOnClickListener(v -> confirmClearConversation());
        updateClearButton();
    }

    private void bindSuggestion(int viewId, String message) {
        findViewById(viewId).setOnClickListener(v -> {
            editMessage.setText(message);
            editMessage.setSelection(message.length());
        });
    }

    private void sendMessage() {
        String message = editMessage.getText().toString().trim();
        if (message.isEmpty()) {
            return;
        }

        addBubble(message, true);
        editMessage.setText("");
        setLoading(true);

        AIRequest request = new AIRequest(
                AIConfig.SYSTEM_INSTRUCTION,
                message,
                conversationHistory,
                AIConfig.TEMPERATURE,
                AIConfig.MAX_OUTPUT_TOKENS
        );

        aiProviderManager.generate(request, new AIResultCallback() {
            @Override
            public void onSuccess(AIResponse response) {
                String answer = removeRepeatedGreeting(response.getText());
                if (response.isTruncated()) {
                    answer += "\n\nLa réponse a atteint sa limite. Écris « continue » "
                            + "pour obtenir la suite.";
                }
                showResult(message, answer);
            }

            @Override
            public void onError(AIProviderException error) {
                showError(toUserMessage(error));
            }
        });
    }

    private String toUserMessage(AIProviderException error) {
        switch (error.getErrorType()) {
            case AUTHENTICATION:
            case CONFIGURATION:
                return "La configuration de l'assistant IA est incomplète.";
            case INVALID_REQUEST:
                return "EnsiMini n'a pas pu préparer cette demande.";
            case QUOTA_EXCEEDED:
            case RATE_LIMIT:
            case NETWORK:
            case UNAVAILABLE:
                return error.getMessage();
            default:
                return "EnsiMini rencontre un problème. Réessaie dans quelques instants.";
        }
    }

    private String removeRepeatedGreeting(String response) {
        return response.replaceFirst(
                "(?i)^\\s*(bonjour|salut|coucou)(\\s+à\\s+toi)?\\s*[!,.:-]*\\s*",
                ""
        ).trim();
    }

    private void showResult(String userMessage, String assistantMessage) {
        runOnUiThread(() -> {
            setLoading(false);
            rememberExchange(userMessage, assistantMessage);
            addBubble(assistantMessage, false);
            scrollToBottom();
        });
    }

    private void showError(String message) {
        runOnUiThread(() -> {
            setLoading(false);
            addBubble(message, false);
            scrollToBottom();
        });
    }

    private void rememberExchange(String userMessage, String assistantMessage) {
        conversationHistory.add(new AIMessage(AIMessage.Role.USER, userMessage));
        conversationHistory.add(
                new AIMessage(AIMessage.Role.ASSISTANT, assistantMessage)
        );

        while (conversationHistory.size() > AIConfig.MAX_HISTORY_MESSAGES) {
            conversationHistory.remove(0);
        }

        saveConversation();
        updateClearButton();
    }

    private void confirmClearConversation() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Supprimer la conversation ?")
                .setMessage(
                        "Tous les messages de cette conversation seront "
                                + "définitivement supprimés."
                )
                .setNegativeButton("Annuler", null)
                .setPositiveButton(
                        "Supprimer",
                        (dialog, which) -> clearConversation()
                )
                .show();
    }

    private void clearConversation() {
        conversationHistory.clear();
        getSharedPreferences(CONVERSATION_PREFS, Context.MODE_PRIVATE)
                .edit()
                .remove(getConversationKey())
                .apply();

        while (chatMessages.getChildCount() > initialChatChildCount) {
            chatMessages.removeViewAt(chatMessages.getChildCount() - 1);
        }

        loadingBubble = null;
        updateClearButton();
        chatScroll.post(() -> chatScroll.fullScroll(ScrollView.FOCUS_UP));
    }

    private void updateClearButton() {
        boolean hasConversation = !conversationHistory.isEmpty();
        btnClearConversation.setEnabled(hasConversation);
        btnClearConversation.setAlpha(hasConversation ? 1f : 0.35f);
    }

    private void restoreConversation() {
        SharedPreferences preferences = getSharedPreferences(
                CONVERSATION_PREFS,
                Context.MODE_PRIVATE
        );
        String savedConversation = preferences.getString(
                getConversationKey(),
                null
        );
        if (savedConversation == null || savedConversation.isEmpty()) {
            return;
        }

        try {
            JSONArray messages = new JSONArray(savedConversation);
            for (int index = 0; index < messages.length(); index++) {
                JSONObject savedMessage = messages.getJSONObject(index);
                AIMessage.Role role = AIMessage.Role.valueOf(
                        savedMessage.getString(JSON_ROLE)
                );
                String content = savedMessage.getString(JSON_CONTENT);

                AIMessage message = new AIMessage(role, content);
                conversationHistory.add(message);
                addBubble(content, role == AIMessage.Role.USER);
            }
            scrollToBottom();
            updateClearButton();
        } catch (JSONException | IllegalArgumentException error) {
            conversationHistory.clear();
            preferences.edit().remove(getConversationKey()).apply();
            updateClearButton();
        }
    }

    private void saveConversation() {
        JSONArray messages = new JSONArray();

        try {
            for (AIMessage message : conversationHistory) {
                JSONObject savedMessage = new JSONObject();
                savedMessage.put(JSON_ROLE, message.getRole().name());
                savedMessage.put(JSON_CONTENT, message.getContent());
                messages.put(savedMessage);
            }
        } catch (JSONException error) {
            return;
        }

        getSharedPreferences(CONVERSATION_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(getConversationKey(), messages.toString())
                .apply();
    }

    private String getConversationKey() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String userId = currentUser == null ? "guest" : currentUser.getUid();
        return CONVERSATION_KEY_PREFIX + userId;
    }

    private void setLoading(boolean loading) {
        btnSend.setEnabled(!loading);
        editMessage.setEnabled(!loading);
        btnClearConversation.setEnabled(
                !loading && !conversationHistory.isEmpty()
        );

        if (loading) {
            loadingBubble = addBubble("EnsiMini réfléchit...", false);
            scrollToBottom();
        } else if (loadingBubble != null) {
            chatMessages.removeView(loadingBubble);
            loadingBubble = null;
        }
    }

    private TextView addBubble(String message, boolean userMessage) {
        TextView bubble = new TextView(this);
        bubble.setText(userMessage ? message : formatAssistantText(message));
        bubble.setTextSize(14);
        bubble.setTypeface(ResourcesCompat.getFont(
                this,
                userMessage ? R.font.sora_semibold : R.font.poppins_regular
        ));
        bubble.setTextColor(userMessage
                ? Color.WHITE
                : ContextCompat.getColor(this, R.color.aiResponseText));
        bubble.setPadding(dp(15), dp(12), dp(15), dp(12));
        bubble.setIncludeFontPadding(false);
        bubble.setLineSpacing(dp(4), 1.05f);

        GradientDrawable background = new GradientDrawable();
        background.setColor(userMessage
                ? Color.parseColor("#5B4FCF")
                : ContextCompat.getColor(this, R.color.surfaceVariant));
        background.setCornerRadius(dp(18));
        if (!userMessage) {
            background.setStroke(
                    dp(1),
                    ContextCompat.getColor(this, R.color.cardStroke)
            );
        }
        bubble.setBackground(background);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.gravity = userMessage ? Gravity.END : Gravity.START;
        params.setMargins(
                userMessage ? dp(58) : dp(43),
                dp(12),
                userMessage ? 0 : dp(42),
                0
        );
        bubble.setLayoutParams(params);
        chatMessages.addView(bubble);
        scrollToBottom();
        return bubble;
    }

    private CharSequence formatAssistantText(String message) {
        String normalizedMessage = MARKDOWN_BULLET_PATTERN
                .matcher(message)
                .replaceAll("• ");
        normalizedMessage = MARKDOWN_HEADING_PATTERN
                .matcher(normalizedMessage)
                .replaceAll("**$1**");
        normalizedMessage = MARKDOWN_ITALIC_PATTERN
                .matcher(normalizedMessage)
                .replaceAll("$1");

        SpannableStringBuilder formatted = new SpannableStringBuilder();
        Matcher matcher = IMPORTANT_TEXT_PATTERN.matcher(normalizedMessage);
        int lastEnd = 0;

        while (matcher.find()) {
            formatted.append(normalizedMessage, lastEnd, matcher.start());

            int start = formatted.length();
            formatted.append(matcher.group(1));
            int end = formatted.length();

            formatted.setSpan(
                    new StyleSpan(android.graphics.Typeface.BOLD),
                    start,
                    end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
            formatted.setSpan(
                    new RelativeSizeSpan(1.15f),
                    start,
                    end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            );
            lastEnd = matcher.end();
        }

        formatted.append(
                normalizedMessage,
                lastEnd,
                normalizedMessage.length()
        );
        return formatted;
    }

    private void scrollToBottom() {
        chatScroll.post(() -> chatScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
