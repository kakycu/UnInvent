package com.unicorniosoftware.uniinvent;

import android.app.Activity;

/** Pestana Ajustes con las tarjetas extra de papel de impresion y actualizaciones. */
public class UpdateSettingsScreen extends SettingsScreen {
    public UpdateSettingsScreen(Activity activity) {
        super(activity);
    }

    @Override
    public void refresh() {
        super.refresh();
        PaperSettings.attachSection(this);
        UpdateSettings.attachCard(this);
    }
}
