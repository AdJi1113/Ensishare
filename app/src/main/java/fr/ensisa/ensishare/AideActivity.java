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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AideActivity extends BaseNavigationActivity {

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/"
                    + "gemini-2.5-flash:generateContent";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final int MAX_HISTORY_MESSAGES = 10;
    private static final Pattern IMPORTANT_TEXT_PATTERN =
            Pattern.compile("\\*\\*(.+?)\\*\\*");
    private static final String SYSTEM_INSTRUCTION =
            "Tu es EnsiMini, l'assistant étudiant intégré à EnsiShare pour les étudiants de l'ENSISA. "
                    + "Réponds en français, naturellement, de façon claire et pratique. "
                    + "Ne commence jamais une réponse par Bonjour, Salut ou une autre formule de "
                    + "salutation : l'interface a déjà accueilli l'utilisateur. Va directement à "
                    + "l'essentiel et tiens compte des messages précédents. "
                    + "Tu peux aider à rédiger, corriger ou résumer un texte, expliquer simplement "
                    + "une notion de cours, préparer un planning de révision, proposer une méthode "
                    + "de travail, préparer une candidature ou un entretien, et donner des conseils "
                    + "sur les stages, l'alternance, le logement, les bourses, les démarches et la "
                    + "vie étudiante. Tu peux aussi expliquer comment utiliser EnsiShare. "
                    + "Donne des réponses efficaces et de longueur moyenne. Par défaut, réponds en "
                    + "80 à 140 mots environ, avec l'information essentielle dès le début. Évite les "
                    + "longues introductions, les répétitions et les conclusions inutiles. Utilise "
                    + "au maximum 3 à 5 points lorsqu'une liste est utile. Pour une question simple, "
                    + "réponds encore plus brièvement. Développe seulement si l'utilisateur demande "
                    + "de détailler, d'expliquer davantage ou de produire un texte complet. "
                    + "N'invente pas les informations officielles ou récentes. Pour une date, un "
                    + "montant, un contact, une procédure ou un partenariat précis que tu ne peux "
                    + "pas confirmer, indique-le brièvement et recommande la source officielle. "
                    + "Ne répète pas cet avertissement pour de simples conseils généraux. "
                    + "Si la demande manque réellement d'une information indispensable, pose une "
                    + "seule question courte; sinon, propose directement une réponse utile.";

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .callTimeout(75, TimeUnit.SECONDS)
            .build();
    private final JSONArray conversationHistory = new JSONArray();

    private LinearLayout chatMessages;
    private ScrollView chatScroll;
    private EditText editMessage;
    private ImageButton btnSend;
    private TextView loadingBubble;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aide);

        chatMessages = findViewById(R.id.chatMessages);
        chatScroll = findViewById(R.id.chatScroll);
        editMessage = findViewById(R.id.editMessage);
        btnSend = findViewById(R.id.btnSend);

        bindSuggestion(R.id.suggestionCours, "Comment faire une demande de bourse ?");
        bindSuggestion(R.id.suggestionRevision, "Aide-moi a trouver un stage");
        bindSuggestion(R.id.suggestionOrientation, "Quelles sont les filieres de l'ENSISA ?");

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

        if (BuildConfig.GEMINI_API_KEY.isEmpty()) {
            addBubble(
                    "La cle Gemini est absente. Ajoute GEMINI_API_KEY dans local.properties.",
                    false
            );
            scrollToBottom();
            return;
        }

        if (BuildConfig.GEMINI_API_KEY.contains(" ")
                || BuildConfig.GEMINI_API_KEY.contains("\"")) {
            addBubble(
                    "Le format de la cle Gemini est invalide. Retire les espaces et guillemets.",
                    false
            );
            scrollToBottom();
            return;
        }

        addBubble(message, true);
        editMessage.setText("");
        setLoading(true);

        try {
            Request request = new Request.Builder()
                    .url(GEMINI_URL)
                    .header("x-goog-api-key", BuildConfig.GEMINI_API_KEY)
                    .post(RequestBody.create(createRequestJson(message).toString(), JSON))
                    .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    showError("Impossible de contacter EnsiMini. Vérifie ta connexion internet.");
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String responseBody = response.body() != null
                            ? response.body().string()
                            : "";

                    if (!response.isSuccessful()) {
                        showError(readApiError(responseBody, response.code()));
                        return;
                    }

                    try {
                        showResult(message, readGeminiText(responseBody));
                    } catch (JSONException e) {
                        showError("La réponse d'EnsiMini n'a pas pu être lue.");
                    }
                }
            });
        } catch (JSONException e) {
            setLoading(false);
            addBubble("Impossible de preparer la question.", false);
        }
    }

    private JSONObject createRequestJson(String message) throws JSONException {
        JSONObject systemInstruction = new JSONObject()
                .put("parts", new JSONArray().put(
                        new JSONObject().put("text", SYSTEM_INSTRUCTION)
                ));

        JSONArray contents = new JSONArray();
        for (int i = 0; i < conversationHistory.length(); i++) {
            contents.put(conversationHistory.getJSONObject(i));
        }
        contents.put(createContent("user", message));

        JSONObject generationConfig = new JSONObject()
                .put("temperature", 0.6)
                .put("maxOutputTokens", 1600);

        return new JSONObject()
                .put("system_instruction", systemInstruction)
                .put("contents", contents)
                .put("generationConfig", generationConfig);
    }

    private JSONObject createContent(String role, String text) throws JSONException {
        return new JSONObject()
                .put("role", role)
                .put("parts", new JSONArray().put(
                        new JSONObject().put("text", text)
                ));
    }

    private String readGeminiText(String responseBody) throws JSONException {
        JSONObject root = new JSONObject(responseBody);
        JSONArray candidates = root.optJSONArray("candidates");
        if (candidates == null || candidates.length() == 0) {
            return "EnsiMini n'a retourne aucune reponse.";
        }

        JSONObject candidate = candidates.getJSONObject(0);
        JSONArray parts = candidate
                .getJSONObject("content")
                .getJSONArray("parts");

        StringBuilder text = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            String part = parts.getJSONObject(i).optString("text");
            if (!part.isEmpty()) {
                if (text.length() > 0) {
                    text.append('\n');
                }
                text.append(part);
            }
        }

        if (text.length() == 0) {
            return "EnsiMini n'a retourné aucun texte.";
        }

        String answer = removeRepeatedGreeting(text.toString());
        String finishReason = candidate.optString("finishReason");
        if ("MAX_TOKENS".equals(finishReason)) {
            answer += "\n\nLa réponse a atteint sa limite. Écris « continue » pour obtenir la suite.";
        }
        return answer;
    }

    private String removeRepeatedGreeting(String response) {
        return response.replaceFirst(
                "(?i)^\\s*(bonjour|salut|coucou)(\\s+à\\s+toi)?\\s*[!,.:-]*\\s*",
                ""
        ).trim();
    }

    private String readApiError(String responseBody, int statusCode) {
        if (statusCode == 503) {
            return "EnsiMini est temporairement indisponible ou surcharge. Reessaie dans quelques instants.";
        }
        if (statusCode == 429) {
            return "La limite gratuite de EnsiMini est atteinte. Reessaie plus tard .";
        }
        if (statusCode == 400 || statusCode == 403) {
            return "La cle Gemini est refusee. Verifie la cle creee dans Google AI Studio.";
        }

        try {
            JSONObject error = new JSONObject(responseBody).optJSONObject("error");
            if (error != null) {
                String message = error.optString("message");
                if (!message.isEmpty()) {
                    return "Erreur EnsiMini : " + message;
                }
            }
        } catch (JSONException ignored) {
            // La reponse API n'est pas toujours du JSON.
        }
        return "Erreur EnsiMini (" + statusCode + "). Reessaie dans quelques instants.";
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
        try {
            conversationHistory.put(createContent("user", userMessage));
            conversationHistory.put(createContent("model", assistantMessage));

            while (conversationHistory.length() > MAX_HISTORY_MESSAGES) {
                conversationHistory.remove(0);
            }
        } catch (JSONException ignored) {
            // Une réponse reste utilisable même si sa mémorisation échoue.
        }
    }

    private void setLoading(boolean loading) {
        btnSend.setEnabled(!loading);
        editMessage.setEnabled(!loading);

        if (loading) {
            loadingBubble = addBubble("EnsiMini reflechit...", false);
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
        bubble.setTextColor(userMessage
                ? Color.WHITE
                : ContextCompat.getColor(this, R.color.textColorPrimary));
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
