package fr.ensisa.ensishare;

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

    private static final Pattern IMPORTANT_TEXT_PATTERN =
            Pattern.compile("\\*\\*(.+?)\\*\\*");

    private final List<AIMessage> conversationHistory = new ArrayList<>();

    private AIProviderManager aiProviderManager;
    private LinearLayout chatMessages;
    private ScrollView chatScroll;
    private EditText editMessage;
    private ImageButton btnSend;
    private TextView loadingBubble;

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

        bindSuggestion(R.id.suggestionCours, "Comment faire une demande de bourse ?");
        bindSuggestion(R.id.suggestionRevision, "Aide-moi à trouver un stage");
        bindSuggestion(
                R.id.suggestionOrientation,
                "Quelles sont les filières de l'ENSISA ?"
        );

        btnSend.setOnClickListener(v -> sendMessage());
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
    }

    private void setLoading(boolean loading) {
        btnSend.setEnabled(!loading);
        editMessage.setEnabled(!loading);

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
        bubble.setTypeface(ResourcesCompat.getFont(this, R.font.manrope_regular));
        bubble.setTextColor(userMessage
                ? Color.WHITE
                : ContextCompat.getColor(this, R.color.aiResponseText));
        bubble.setPadding(dp(15), dp(12), dp(15), dp(12));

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
        SpannableStringBuilder formatted = new SpannableStringBuilder();
        Matcher matcher = IMPORTANT_TEXT_PATTERN.matcher(message);
        int lastEnd = 0;

        while (matcher.find()) {
            formatted.append(message, lastEnd, matcher.start());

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

        formatted.append(message, lastEnd, message.length());
        return formatted;
    }

    private void scrollToBottom() {
        chatScroll.post(() -> chatScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
