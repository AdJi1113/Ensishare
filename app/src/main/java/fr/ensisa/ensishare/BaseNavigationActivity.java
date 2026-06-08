package fr.ensisa.ensishare;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;

public abstract class BaseNavigationActivity extends AppCompatActivity {

    private static final int NAV_HOME = 0;
    private static final int NAV_RESOURCES = 1;
    private static final int NAV_PUBLISH = 2;
    private static final int NAV_HELP = 3;
    private static final int NAV_PROFILE = 4;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public void setContentView(int layoutResID) {
        if (!shouldShowBottomNavigation()) {
            super.setContentView(layoutResID);
            return;
        }

        View baseLayout = LayoutInflater.from(this)
                .inflate(R.layout.base_navigation_activity, null, false);
        FrameLayout content = baseLayout.findViewById(R.id.navigationContent);
        LayoutInflater.from(this).inflate(layoutResID, content, true);
        super.setContentView(baseLayout);
        setupBottomNavigation(baseLayout);
    }

    @Override
    public void setContentView(View view) {
        setContentView(view, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    @Override
    public void setContentView(View view, ViewGroup.LayoutParams params) {
        if (!shouldShowBottomNavigation()) {
            super.setContentView(view, params);
            return;
        }

        View baseLayout = LayoutInflater.from(this)
                .inflate(R.layout.base_navigation_activity, null, false);
        FrameLayout content = baseLayout.findViewById(R.id.navigationContent);
        content.addView(view, params);
        super.setContentView(baseLayout);
        setupBottomNavigation(baseLayout);
    }

    private boolean shouldShowBottomNavigation() {
        return FirebaseAuth.getInstance().getCurrentUser() != null;
    }

    private void setupBottomNavigation(View root) {
        root.findViewById(R.id.navAccueil).setOnClickListener(v ->
                openDestination(AnnoncesActivity.class)
        );
        root.findViewById(R.id.navRessources).setOnClickListener(v ->
                openDestination(RechercheActivity.class)
        );
        root.findViewById(R.id.navPublier).setOnClickListener(v ->
                openDestination(Tutorat_ressourcesActivity.class)
        );
        root.findViewById(R.id.navAide).setOnClickListener(v ->
                openDestination(AideActivity.class)
        );
        root.findViewById(R.id.navProfil).setOnClickListener(v ->
                openDestination(ProfileActivity.class)
        );

        updateSelectedItem(root, getSelectedNavigationItem());
    }

    private void openDestination(Class<?> destination) {
        if (destination.isInstance(this)) {
            return;
        }
        Intent intent = new Intent(this, destination);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        overridePendingTransition(0, 0);
    }

    private int getSelectedNavigationItem() {
        if (this instanceof RechercheActivity
                || this instanceof TutoratActivity) {
            return NAV_RESOURCES;
        }
        if (this instanceof PublicationActivity
                || this instanceof CategoryActivity
                || this instanceof Tutorat_ressourcesActivity) {
            return NAV_PUBLISH;
        }
        if (this instanceof AideActivity
                || this instanceof ExprimerBesoinActivity
                || this instanceof ProposerAideActivity) {
            return NAV_HELP;
        }
        if (this instanceof ProfileActivity
                || this instanceof EditProfileActivity
                || this instanceof ChangePasswordActivity) {
            return NAV_PROFILE;
        }
        return NAV_HOME;
    }

    private void updateSelectedItem(View root, int selectedItem) {
        int active = ContextCompat.getColor(this, R.color.nav_item_color);
        int inactive = ContextCompat.getColor(this, R.color.nav_item_color_inactive);

        updateItem(root, R.id.iconAccueil, R.id.labelAccueil, R.id.barAccueil,
                selectedItem == NAV_HOME, active, inactive);
        updateItem(root, R.id.iconRessourcesNav, R.id.labelRessourcesNav, R.id.barRessources,
                selectedItem == NAV_RESOURCES, active, inactive);
        updateItem(root, R.id.iconAideNav, R.id.labelAideNav, R.id.barAide,
                selectedItem == NAV_HELP, active, inactive);
        updateItem(root, R.id.iconProfil, R.id.labelProfil, R.id.barProfil,
                selectedItem == NAV_PROFILE, active, inactive);
    }

    private void updateItem(
            View root,
            int iconId,
            int labelId,
            int barId,
            boolean selected,
            int activeColor,
            int inactiveColor
    ) {
        int color = selected ? activeColor : inactiveColor;
        ImageView icon = root.findViewById(iconId);
        TextView label = root.findViewById(labelId);
        View bar = root.findViewById(barId);

        icon.setImageTintList(ColorStateList.valueOf(color));
        label.setTextColor(color);
        bar.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
    }
}
