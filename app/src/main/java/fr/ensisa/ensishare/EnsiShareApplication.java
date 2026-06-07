package fr.ensisa.ensishare;

import android.app.Application;

public class EnsiShareApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applySavedTheme(this);
    }
}
