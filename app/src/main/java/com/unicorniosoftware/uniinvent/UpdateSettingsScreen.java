package com.unicorniosoftware.uniinvent;

import android.app.Activity;

/** Pestana Ajustes con la tarjeta extra de verificacion de actualizaciones. */
public class UpdateSettingsScreen extends SettingsScreen {
    public UpdateSettingsScreen(Activity activity) {
        super(activity);
    }

    @Override
    public void refresh() {
        super.refresh();
        UpdateSettings.attachCard(this);
    }
}
