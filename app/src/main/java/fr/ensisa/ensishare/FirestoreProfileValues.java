package fr.ensisa.ensishare;

import com.google.firebase.firestore.DocumentSnapshot;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;

public final class FirestoreProfileValues {

    private FirestoreProfileValues() {
    }

    public static String read(DocumentSnapshot document, String... expectedKeys) {
        for (String key : expectedKeys) {
            Object value = document.get(key);
            if (value != null && !value.toString().trim().isEmpty()) {
                return value.toString().trim();
            }
        }

        for (Map.Entry<String, Object> field : document.getData().entrySet()) {
            String storedKey = normalize(field.getKey());
            for (String expectedKey : expectedKeys) {
                if (storedKey.equals(normalize(expectedKey))) {
                    Object value = field.getValue();
                    if (value != null && !value.toString().trim().isEmpty()) {
                        return value.toString().trim();
                    }
                }
            }
        }
        return null;
    }

    private static String normalize(String value) {
        String withoutAccents = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccents
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }
}
