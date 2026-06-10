package fr.ensisa.ensishare;

import android.app.Application;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import fr.ensisa.ensishare.ai.manager.AIProviderManager;
import fr.ensisa.ensishare.ai.provider.GeminiProvider;
import fr.ensisa.ensishare.ai.provider.GroqProvider;
import okhttp3.OkHttpClient;

public class EnsiShareApplication extends Application {

    private AIProviderManager aiProviderManager;

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applySavedTheme(this);

        OkHttpClient aiHttpClient = new OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .callTimeout(75, TimeUnit.SECONDS)
                .build();

        aiProviderManager = new AIProviderManager(
                new GroqProvider(aiHttpClient, readKeys(BuildConfig.GROQ_API_KEYS)),
                new GeminiProvider(aiHttpClient, readGeminiKeys())
        );
    }

    public AIProviderManager getAIProviderManager() {
        return aiProviderManager;
    }

    private List<String> readGeminiKeys() {
        return readKeys(BuildConfig.GEMINI_API_KEYS);
    }

    private List<String> readKeys(String value) {
        String configuredKeys = value.trim();
        if (configuredKeys.isEmpty()) {
            return Collections.emptyList();
        }
        return Arrays.asList(configuredKeys.split("[,;\\r\\n]+"));
    }
}
