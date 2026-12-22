package com.unicorniosoftware.uniinvent;

import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.journeyapps.barcodescanner.CaptureActivity;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

/** Pantalla de escaneo con boton de linterna para los codigos de barras. */
public class ScannerActivity extends CaptureActivity implements DecoratedBarcodeView.TorchListener {

    private static final int COLOR_ON_BG = 0xFFFFC107;
    private static final int COLOR_ON_FG = 0xFF111827;
    private static final int COLOR_OFF_BG = 0xCC111827;
    private static final int COLOR_OFF_FG = 0xFFFFFFFF;

    private DecoratedBarcodeView barcodeScannerView;
    private LinearLayout torchButton;
    private TextView torchIcon;
    private TextView torchLabel;
    private boolean torchOn = false;

    @Override
    protected DecoratedBarcodeView initializeContent() {
        Ui.applyTheme(this);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        barcodeScannerView = new DecoratedBarcodeView(this);
        barcodeScannerView.setTorchListener(this);
        root.addView(barcodeScannerView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        boolean hasFlash = getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH);

        LinearLayout torch = Ui.row(this);
        torch.setGravity(Gravity.CENTER);
        torch.setPadding(Ui.dp(this, 14.0f), Ui.dp(this, 9.0f), Ui.dp(this, 16.0f), Ui.dp(this, 9.0f));
        torch.setClickable(true);
        torch.setFocusable(true);
        torch.setContentDescription("linterna");

        torchIcon = Ui.faIcon(this, "\uf0eb", COLOR_OFF_FG, 18.0f);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        iconLp.rightMargin = Ui.dp(this, 7.0f);
        torch.addView(torchIcon, iconLp);

        torchLabel = Ui.tv(this, "Linterna", 13.0f, COLOR_OFF_FG, true);
        torch.addView(torchLabel);

        torch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (torchOn) {
                    barcodeScannerView.setTorchOff();
                } else {
                    barcodeScannerView.setTorchOn();
                }
            }
        });

        FrameLayout.LayoutParams torchLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        torchLp.gravity = Gravity.TOP | Gravity.END;
        torchLp.topMargin = Ui.dp(this, 24.0f);
        torchLp.rightMargin = Ui.dp(this, 16.0f);
        root.addView(torch, torchLp);

        torchButton = torch;
        if (!hasFlash) {
            torchButton.setVisibility(View.GONE);
        }
        updateTorchUi();

        setContentView(root);
        return barcodeScannerView;
    }

    private void updateTorchUi() {
        if (torchButton == null) {
            return;
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(torchOn ? COLOR_ON_BG : COLOR_OFF_BG);
        bg.setCornerRadius(Ui.dp(this, 22.0f));
        torchButton.setBackground(bg);
        int fg = torchOn ? COLOR_ON_FG : COLOR_OFF_FG;
        if (torchIcon != null) {
            torchIcon.setTextColor(fg);
        }
        if (torchLabel != null) {
            torchLabel.setTextColor(fg);
        }
    }

    @Override
    public void onTorchOn() {
        torchOn = true;
        updateTorchUi();
    }

    @Override
    public void onTorchOff() {
        torchOn = false;
        updateTorchUi();
    }

    @Override
    protected void onPause() {
        if (barcodeScannerView != null && torchOn) {
            barcodeScannerView.setTorchOff();
        }
        super.onPause();
    }
}
