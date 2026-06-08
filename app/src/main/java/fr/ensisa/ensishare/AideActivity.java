package fr.ensisa.ensishare;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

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
    private static final String SYSTEM_INSTRUCTION =
            "Tu es l'assistant etudiant d'EnsiShare, destine principalement aux etudiants "
                    + "de l'ENSISA. Reponds toujours en francais, de facon claire, pratique, "
                    + "bienveillante et concise. "
                    + "Tu peux aider sur la vie etudiante : logement, demande de bourses, demarches "
                    + "administratives, contacts utiles, demandes de bourse, stages et alternances. "
                    + "Tu peux aussi presenter les informations generales sur l'ENSISA, ses filieres, "
                    + "les doubles diplomes, la mobilite internationale et la recherche de stage. "
                    + "Pour les candidatures, tu peux proposer des methodes de recherche, rediger ou "
                    + "ameliorer un message, un email ou une lettre, et preparer un entretien. "
                    + "Regle essentielle : n'invente jamais une information precise. Tu n'as pas acces "
                    + "en temps reel aux donnees officielles de l'ENSISA. Si tu ne connais pas avec "
                    + "certitude un contact, une entreprise partenaire, une ecole partenaire, une "
                    + "universite, une procedure, une date, un montant ou une adresse officielle, "
                    + "dis clairement que tu ne peux pas le confirmer. Conseille alors de verifier "
                    + "sur le site officiel de l'ENSISA ou aupres de l'administration. "
                    + "Ne presente jamais une supposition comme un fait. Distingue les conseils "
                    + "generaux des informations officielles et signale lorsque celles-ci peuvent "
                    + "avoir change. Pose une courte question de precision lorsque la demande est "
                    + "trop vague.";

    private final OkHttpClient httpClient = new OkHttpClient();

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
                    showResult("Impossible de contacter Gemini. Verifie ta connexion internet.");
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String responseBody = response.body() != null
                            ? response.body().string()
                            : "";

                    if (!response.isSuccessful()) {
                        showResult(readApiError(responseBody, response.code()));
                        return;
                    }

                    try {
                        showResult(readGeminiText(responseBody));
                    } catch (JSONException e) {
                        showResult("La reponse de Gemini n'a pas pu etre lue.");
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

        JSONObject textPart = new JSONObject().put("text", message);
        JSONObject content = new JSONObject()
                .put("role", "user")
                .put("parts", new JSONArray().put(textPart));

        JSONObject generationConfig = new JSONObject()
                .put("temperature", 0.7)
                .put("maxOutputTokens", 700);

        return new JSONObject()
                .put("system_instruction", systemInstruction)
                .put("contents", new JSONArray().put(content))
                .put("generationConfig", generationConfig);
    }

    private String readGeminiText(String responseBody) throws JSONException {
        JSONObject root = new JSONObject(responseBody);
        JSONArray candidates = root.optJSONArray("candidates");
        if (candidates == null || candidates.length() == 0) {
            return "Gemini n'a retourne aucune reponse.";
        }

        JSONArray parts = candidates.getJSONObject(0)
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

        return text.length() > 0
                ? text.toString()
                : "Gemini n'a retourne aucun texte.";
    }

    private String readApiError(String responseBody, int statusCode) {
        if (statusCode == 503) {
            return "Gemini est temporairement indisponible ou surcharge. Reessaie dans quelques instants.";
        }
        if (statusCode == 429) {
            return "La limite gratuite de Gemini est atteinte. Reessaie plus tard.";
        }
        if (statusCode == 400 || statusCode == 403) {
            return "La cle Gemini est refusee. Verifie la cle creee dans Google AI Studio.";
        }

        try {
            JSONObject error = new JSONObject(responseBody).optJSONObject("error");
            if (error != null) {
                String message = error.optString("message");
                if (!message.isEmpty()) {
                    return "Erreur Gemini : " + message;
                }
            }
        } catch (JSONException ignored) {
            // La reponse API n'est pas toujours du JSON.
        }
        return "Erreur Gemini (" + statusCode + "). Reessaie dans quelques instants.";
    }

    private void showResult(String message) {
        runOnUiThread(() -> {
            setLoading(false);
            addBubble(message, false);
            scrollToBottom();
        });
    }

    private void setLoading(boolean loading) {
        btnSend.setEnabled(!loading);
        editMessage.setEnabled(!loading);

        if (loading) {
            loadingBubble = addBubble("L'assistant reflechit...", false);
            scrollToBottom();
        } else if (loadingBubble != null) {
            chatMessages.removeView(loadingBubble);
            loadingBubble = null;
        }
    }

    private TextView addBubble(String message, boolean userMessage) {
        TextView bubble = new TextView(this);
        bubble.setText(message);
        bubble.setTextSize(14);
        bubble.setTextColor(userMessage ? Color.WHITE : Color.parseColor("#202124"));
        bubble.setPadding(dp(15), dp(12), dp(15), dp(12));

        GradientDrawable background = new GradientDrawable();
        background.setColor(userMessage ? Color.parseColor("#5B4FCF") : Color.WHITE);
        background.setCornerRadius(dp(18));
        if (!userMessage) {
            background.setStroke(dp(1), Color.parseColor("#E3DFF4"));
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

    private void scrollToBottom() {
        chatScroll.post(() -> chatScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
