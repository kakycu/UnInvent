package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

/** Pestana Ajustes con las tarjetas extra de papel de impresion y actualizaciones. */
public class UpdateSettingsScreen extends SettingsScreen {
    public UpdateSettingsScreen(Activity activity) {
        super(activity);
    }

    @Override
    public void refresh() {
        super.refresh();
        TextView about = findByContentDescription(this, "sobre_y_actualizar");
        if (about != null) {
            about.setText("Sobre App y Autor");
        }
        PaperSettings.attachSection(this);
        UpdateSettings.attachCard(this);
    }

    private static TextView findByContentDescription(View view, String description) {
        CharSequence cd = view.getContentDescription();
        if (cd != null && description.contentEquals(cd) && view instanceof TextView) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findByContentDescription(group.getChildAt(i), description);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
