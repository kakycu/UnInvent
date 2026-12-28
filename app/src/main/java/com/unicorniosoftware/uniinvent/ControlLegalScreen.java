package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.pdf.PdfRenderer;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Environment;
import android.os.ParcelFileDescriptor;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class ControlLegalScreen extends MainActivity.BaseScreen {
    private static final String DB_NAME = "guia_local.db";
    private static final String DB_DIR = "guia_legal";
    private SQLiteDatabase db;
    private LinearLayout root;
    private EditText questionInput;
    private TextView answerView;
    private LinearLayout faqContainer;
    private File evidenciasDir;
    private LinearLayout evidenciasList;

    public ControlLegalScreen(Activity activity) {
        super(activity);
        setOrientation(VERTICAL);
        setBackgroundColor(Ui.BG);
        evidenciasDir = new File(activity.getFilesDir(), "evidencias_legal");
        if (!evidenciasDir.exists()) evidenciasDir.mkdirs();
        build();
    }

    private void build() {
        removeAllViews();
        MainActivity a = activity();
        ScrollView sv = new ScrollView(a);
        sv.setFillViewport(true);
        root = Ui.column(a);
        root.setPadding(Ui.dp(a, 12), Ui.dp(a, 12), Ui.dp(a, 12), Ui.dp(a, 24));

        TextView title = Ui.title(a, "\u2696\ufe0f  Control Legal");
        root.addView(title);
        TextView sub = Ui.tv(a, "Ayuda de orientacion para cuentapropistas \u2014 no es un asistente legal ni sustituye el consejo de un abogado.", 11f, Ui.DIM, false);
        root.addView(sub, marginTop(a, 4));

        // Search card
        LinearLayout searchCard = Ui.card(a);
        questionInput = Ui.input(a, "Escribe tu duda, por ejemplo: puede el inspector confiscar mi mercancia?", "");
        questionInput.setMaxLines(4);
        searchCard.addView(questionInput, marginTop(a, 4));
        TextView askBtn = Ui.button(a, "\ud83d\udd0e Preguntar", true, 44f);
        askBtn.setOnClickListener(v -> doAsk());
        searchCard.addView(askBtn, marginTop(a, 8));
        answerView = Ui.tv(a, "", 13f, Ui.TEXT, false);
        answerView.setVisibility(View.GONE);
        searchCard.addView(answerView, marginTop(a, 8));
        root.addView(searchCard, marginTop(a, 12));

        // Cards row
        LinearLayout row = Ui.row(a);
        LinearLayout docCard = makeCard(a, "\ud83d\udcc4", "Documentos oficiales", "Leelos completos, cuando quieras");
        docCard.setOnClickListener(v -> showDocumentos());
        LinearLayout.LayoutParams docLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        docLp.rightMargin = Ui.dp(a, 6);
        row.addView(docCard, docLp);
        LinearLayout contCard = makeCard(a, "\ud83d\uddfa\ufe0f", "Directorio por provincia", "ONAT, MEP, MINCIN y mas, por provincia");
        contCard.setOnClickListener(v -> showContactos());
        LinearLayout.LayoutParams contLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        contLp.leftMargin = Ui.dp(a, 6);
        row.addView(contCard, contLp);
        root.addView(row, marginTop(a, 12));

        // Evidencias card
        LinearLayout evCard = Ui.card(a);
        LinearLayout evHeader = Ui.row(a);
        evHeader.addView(Ui.tv(a, "\ud83c\udfa4", 22f, Ui.TEXT, false));
        LinearLayout evCol = Ui.column(a);
        evCol.addView(Ui.tv(a, "Reportar / Evidencias", 14f, Ui.TEXT, true));
        evCol.addView(Ui.tv(a, "Graba o fotografia un intercambio, siempre a la vista de todos", 11f, Ui.DIM, false), marginTop(a, 2));
        LinearLayout.LayoutParams evLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        evLp.leftMargin = Ui.dp(a, 8);
        evHeader.addView(evCol, evLp);
        evCard.addView(evHeader);
        LinearLayout evBtns = Ui.row(a);
        TextView recBtn = Ui.button(a, "\ud83c\udfa4 Grabar audio", false, 40f);
        recBtn.setOnClickListener(v -> recordAudio());
        LinearLayout.LayoutParams recLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        recLp.rightMargin = Ui.dp(a, 6);
        evBtns.addView(recBtn, recLp);
        TextView photoBtn = Ui.button(a, "\ud83d\udcf7 Tomar foto", false, 40f);
        photoBtn.setText("\ud83d\udcf7 Tomar foto");
        photoBtn.setOnClickListener(v -> takePhoto());
        LinearLayout.LayoutParams photoLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        photoLp.leftMargin = Ui.dp(a, 6);
        evBtns.addView(photoBtn, photoLp);
        evCard.addView(evBtns, marginTop(a, 8));
        root.addView(evCard, marginTop(a, 12));

        // Evidencias guardadas (card con scroll interno)
        root.addView(Ui.section(a, "Evidencias guardadas"), marginTop(a, 16));
        LinearLayout savedCard = Ui.card(a);
        ScrollView savedScroll = Ui.maxHeightScroll(a, Ui.dp(a, 320));
        savedScroll.setNestedScrollingEnabled(true);
        savedScroll.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
                return false;
            }
        });
        evidenciasList = Ui.column(a);
        savedScroll.addView(evidenciasList, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        savedCard.addView(savedScroll);
        // Boton rojo eliminar todo
        TextView delAllBtn = Ui.button(a, "\ud83d\uddd1  Eliminar todo", true, 40f);
        delAllBtn.setText("\ud83d\uddd1  Eliminar todo");
        delAllBtn.setBackgroundColor(0xFFEF4444);
        delAllBtn.setTextColor(Color.WHITE);
        delAllBtn.setOnClickListener(v -> confirmDeleteAll());
        savedCard.addView(delAllBtn, marginTop(a, 10));
        root.addView(savedCard, marginTop(a, 8));
        refreshEvidencias();

        // FAQ
        root.addView(Ui.section(a, "Algunas preguntas frecuentes"), marginTop(a, 16));
        faqContainer = Ui.column(a);
        root.addView(faqContainer, marginTop(a, 8));

        sv.addView(root);
        FrameLayout host = new FrameLayout(a);
        host.addView(sv, new FrameLayout.LayoutParams(-1, -1));
        addFab(host, sv, "\uf077", Ui.dp(a, 124f), v -> sv.smoothScrollTo(0, 0));
        addFab(host, sv, "\ud83c\udfa4", Ui.dp(a, 99f), v -> recordAudio());
        addFab(host, sv, "\ud83d\udcf7", Ui.dp(a, 74f), v -> takePhoto());
        addFab(host, sv, "\uf078", Ui.dp(a, 24f), v -> sv.post(() -> sv.fullScroll(View.FOCUS_DOWN)));
        addView(host, new LinearLayout.LayoutParams(-1, -1));

        loadFaqs();
    }

    private LinearLayout makeCard(Activity a, String icon, String t1, String t2) {
        LinearLayout c = Ui.card(a);
        c.setBackground(Ui.ripple(a, Ui.CARD, 18f, 587202559));
        c.setClickable(true);
        c.setFocusable(true);
        LinearLayout r = Ui.row(a);
        r.addView(Ui.tv(a, icon, 26f, Ui.TEXT, false));
        LinearLayout col = Ui.column(a);
        col.addView(Ui.tv(a, t1, 13f, Ui.TEXT, true));
        col.addView(Ui.tv(a, t2, 10f, Ui.DIM, false), marginTop(a, 2));
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        colLp.leftMargin = Ui.dp(a, 10);
        r.addView(col, colLp);
        c.addView(r);
        return c;
    }

    // Full-screen white dialog helper
    private Dialog showFullScreen(String title, View content, boolean showDownload, final String downloadAsset, boolean whiteBg, boolean showFabs) {
        final int bgColor = whiteBg ? Color.WHITE : Ui.BG;
        final int barColor = whiteBg ? Ui.CARD2 : Ui.CARD;
        final MainActivity a = activity();
        Dialog d = new Dialog(a);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        FrameLayout rootL = new FrameLayout(a);
        rootL.setBackgroundColor(bgColor);
        LinearLayout inner = new LinearLayout(a);
        inner.setOrientation(LinearLayout.VERTICAL);

        // Title bar
        LinearLayout bar = new LinearLayout(a);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(barColor);
        bar.setPadding(Ui.dp(a, 12), Ui.dp(a, 8), Ui.dp(a, 8), Ui.dp(a, 8));
        TextView tv = Ui.tv(a, title, 15f, Ui.TEXT, true);
        LinearLayout.LayoutParams tvLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bar.addView(tv, tvLp);
        if (showDownload) {
            TextView dl = Ui.tv(a, "\uf019", 20f, Ui.TEXT, true);
            dl.setTypeface(Ui.fa(a));
            dl.setPadding(Ui.dp(a, 8), 0, Ui.dp(a, 8), 0);
            dl.setOnClickListener(v -> downloadPdf(downloadAsset));
            bar.addView(dl);
        }
        TextView close = Ui.tv(a, "\u2715", 20f, Ui.TEXT, true);
        close.setPadding(Ui.dp(a, 8), 0, Ui.dp(a, 4), 0);
        close.setOnClickListener(v -> d.dismiss());
        bar.addView(close);
        inner.addView(bar, new LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sv = new ScrollView(a);
        sv.setBackgroundColor(bgColor);
        LinearLayout wrap = Ui.column(a);
        wrap.setBackgroundColor(bgColor);
        wrap.addView(content);
        sv.addView(wrap);
        inner.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
        rootL.addView(inner, new FrameLayout.LayoutParams(-1, -1));
        if (showFabs) {
            addFullScreenFabs(rootL, sv);
        }

        d.setContentView(rootL);
        Window w = d.getWindow();
        if (w != null) {
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            w.setBackgroundDrawable(new ColorDrawable(bgColor));
        }
        d.show();
        return d;
    }

    private void ensureDb() {
        if (db != null && db.isOpen()) return;
        try {
            File dir = new File(activity().getFilesDir(), DB_DIR);
            if (!dir.exists()) dir.mkdirs();
            File dbFile = new File(dir, DB_NAME);
            if (!dbFile.exists()) {
                InputStream is = activity().getAssets().open(DB_NAME);
                OutputStream os = new FileOutputStream(dbFile);
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) os.write(buf, 0, n);
                os.close(); is.close();
            }
            db = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
        } catch (Exception e) {
            Toast.makeText(activity(), "No se pudo abrir la guia legal", Toast.LENGTH_SHORT).show();
        }
    }

    private void doAsk() {
        String q = questionInput.getText().toString().trim();
        if (q.isEmpty()) {
            Toast.makeText(activity(), "Escribe tu duda", Toast.LENGTH_SHORT).show();
            return;
        }
        ensureDb();
        if (db == null) return;
        String[] tokens = q.toLowerCase().replaceAll("[^a-z0-9 ]", " ").split("\s+");
        Cursor c = db.rawQuery("SELECT pregunta, respuesta, fuente_articulos, palabras_clave FROM preguntas", null);
        int bestScore = 0;
        String bestPreg = "", bestResp = "", bestFuente = "";
        while (c.moveToNext()) {
            String pk = c.getString(3) == null ? "" : c.getString(3).toLowerCase();
            int score = 0;
            for (String t : tokens) {
                if (t.length() < 3) continue;
                if (pk.contains(t)) score += 2;
                if (c.getString(0).toLowerCase().contains(t)) score += 1;
            }
            if (score > bestScore) {
                bestScore = score;
                bestPreg = c.getString(0);
                bestResp = c.getString(1);
                bestFuente = c.getString(2);
            }
        }
        c.close();
        if (bestScore == 0) {
            Cursor c2 = db.rawQuery("SELECT pregunta, respuesta, fuente_articulos FROM preguntas LIMIT 1", null);
            if (c2.moveToNext()) {
                bestPreg = c2.getString(0);
                bestResp = c2.getString(1);
                bestFuente = c2.getString(2);
            }
            c2.close();
        }
        answerView.setVisibility(View.VISIBLE);
        answerView.setText("Pregunta: " + bestPreg + "\n\n" + bestResp + "\n\nFuente: " + (bestFuente == null ? "" : bestFuente));
    }

    private void showDocumentos() {
        ensureDb();
        if (db == null) return;
        List<String[]> docs = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT titulo, organismo, descripcion, archivo FROM documentos ORDER BY orden", null);
        while (c.moveToNext()) {
            docs.add(new String[]{c.getString(0), c.getString(1), c.getString(2), c.getString(3)});
        }
        c.close();
        MainActivity a = activity();
        LinearLayout col = Ui.column(a);
        for (String[] d : docs) {
            LinearLayout card = Ui.card(a);
            card.setBackground(Ui.ripple(a, Ui.CARD, 18f, 587202559));
            card.setClickable(true);
            LinearLayout r = Ui.row(a);
            r.addView(Ui.tv(a, "\ud83d\udcc4", 22f, Ui.TEXT, false));
            LinearLayout cc = Ui.column(a);
            cc.addView(Ui.tv(a, d[0], 13f, Ui.TEXT, true));
            cc.addView(Ui.tv(a, d[1], 10f, Ui.ACCENT, false), marginTop(a, 2));
            if (d[2] != null && !d[2].isEmpty())
                cc.addView(Ui.tv(a, d[2], 10f, Ui.DIM, false), marginTop(a, 2));
            LinearLayout.LayoutParams ccLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            ccLp.leftMargin = Ui.dp(a, 10);
            r.addView(cc, ccLp);
            card.addView(r);
            card.setOnClickListener(v -> openPdf(d[3], d[0]));
            col.addView(card, marginTop(a, 8));
        }
        showFullScreen("\ud83d\udcc4 Documentos oficiales", col, false, null, false, true);
    }

    private void openPdf(String assetName, String title) {
        MainActivity a = activity();
        try {
            File dir = new File(a.getCacheDir(), "receipts");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, assetName);
            if (!out.exists()) {
                InputStream is = a.getAssets().open("documentos/" + assetName);
                OutputStream os = new FileOutputStream(out);
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) os.write(buf, 0, n);
                os.close(); is.close();
            }
            ParcelFileDescriptor pfd = ParcelFileDescriptor.open(out, ParcelFileDescriptor.MODE_READ_ONLY);
            PdfRenderer renderer = new PdfRenderer(pfd);
            int pageCount = renderer.getPageCount();
            DisplayMetrics dm = a.getResources().getDisplayMetrics();
            int targetWidth = dm.widthPixels - Ui.dp(a, 32);
            if (targetWidth < 100) targetWidth = dm.widthPixels;

            LinearLayout pages = Ui.column(a);
            pages.setBackgroundColor(Color.WHITE);
            for (int i = 0; i < pageCount; i++) {
                PdfRenderer.Page page = renderer.openPage(i);
                int pw = page.getWidth();
                int ph = page.getHeight();
                float scale = (float) targetWidth / (float) pw;
                int th = (int) (ph * scale);
                if (th < 1) th = 1;
                Bitmap bitmap = Bitmap.createBitmap(targetWidth, th, Bitmap.Config.ARGB_8888);
                Matrix matrix = new Matrix();
                matrix.setScale(scale, scale);
                page.render(bitmap, null, matrix, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                page.close();
                ImageView iv = new ImageView(a);
                iv.setImageBitmap(bitmap);
                iv.setAdjustViewBounds(true);
                iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                pages.addView(iv, marginTop(a, 8));
                TextView pageNum = Ui.tv(a, "Pagina " + (i + 1) + " de " + pageCount, 10f, Ui.DIM, false);
                pages.addView(pageNum, marginTop(a, 2));
            }
            renderer.close();
            pfd.close();

            showFullScreen("\ud83d\udcc4 " + title, pages, true, assetName, true, false);
        } catch (Exception e) {
            Toast.makeText(a, "No se pudo abrir el PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void downloadPdf(String assetName) {
        MainActivity a = activity();
        try {
            File src = new File(a.getCacheDir(), "receipts/" + assetName);
            if (!src.exists()) {
                File dir = new File(a.getCacheDir(), "receipts");
                if (!dir.exists()) dir.mkdirs();
                src = new File(dir, assetName);
                if (!src.exists()) {
                    InputStream is = a.getAssets().open("documentos/" + assetName);
                    OutputStream os = new FileOutputStream(src);
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = is.read(buf)) > 0) os.write(buf, 0, n);
                    os.close(); is.close();
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, assetName);
                values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                values.put(MediaStore.Downloads.IS_PENDING, 1);
                Uri uri = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    OutputStream os = a.getContentResolver().openOutputStream(uri);
                    FileInputStream fis = new FileInputStream(src);
                    byte[] buf = new byte[8192];
               
                    int n;
                    while ((n = fis.read(buf)) > 0) os.write(buf, 0, n);
                    fis.close(); os.close();
                    values.clear();
                    values.put(MediaStore.Downloads.IS_PENDING, 0);
                    a.getContentResolver().update(uri, values, null, null);
                }
            } else {
                File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!downloads.exists()) downloads.mkdirs();
                File dest = new File(downloads, assetName);
                FileInputStream fis = new FileInputStream(src);
                FileOutputStream fos = new FileOutputStream(dest);
                byte[] buf2 = new byte[8192];
                int n;
                while ((n = fis.read(buf2)) > 0) fos.write(buf2, 0, n);
                fis.close(); fos.close();
            }
            Toast.makeText(a, "PDF descargado", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(a, "No se pudo descargar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
    private void showContactos() {
        ensureDb();
        if (db == null) return;
        MainActivity a = activity();
        List<String> provs = new ArrayList<>();
        provs.add("Todas");
        Cursor c = db.rawQuery("SELECT DISTINCT provincia FROM contactos WHERE provincia IS NOT NULL ORDER BY provincia", null);
        while (c.moveToNext()) provs.add(c.getString(0));
        c.close();
        final String[] provArr = provs.toArray(new String[0]);
        Ui.builder(a).setTitle("\ud83d\uddfa\ufe0f Directorio por provincia")
                .setItems(provArr, (DialogInterface d, int which) -> showContactosFor(provArr[which]))
                .setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).show();
    }

    private void showContactosFor(String provincia) {
        ensureDb();
        if (db == null) return;
        MainActivity a = activity();
        List<String[]> contacts = new ArrayList<>();
        String sql = "SELECT institucion, ambito, provincia, utilidad, direccion, telefono, correo, telegram, sitio_web FROM contactos";
        if (!"Todas".equals(provincia)) {
            sql += " WHERE provincia = ?";
        }
        sql += " ORDER BY orden";
        Cursor c;
        if (!"Todas".equals(provincia)) c = db.rawQuery(sql, new String[]{provincia});
        else c = db.rawQuery(sql, null);
        while (c.moveToNext()) {
            contacts.add(new String[]{c.getString(0), c.getString(1), c.getString(2), c.getString(3),
                    c.getString(4), c.getString(5), c.getString(6), c.getString(7), c.getString(8)});
        }
        c.close();
        LinearLayout col = Ui.column(a);
        for (String[] ct : contacts) {
            LinearLayout card = Ui.card(a);
            card.setBackground(Ui.ripple(a, Ui.CARD, 18f, 587202559));
            card.setClickable(true);
            card.addView(Ui.tv(a, ct[0] + (ct[2] == null ? "" : "  \u2014  " + ct[2]), 13f, Ui.TEXT, true));
            if (ct[3] != null && !ct[3].isEmpty())
                card.addView(Ui.tv(a, ct[3], 10f, Ui.DIM, false), marginTop(a, 2));
            if (ct[4] != null && !ct[4].isEmpty())
                card.addView(Ui.tv(a, "\ud83d\udccd " + ct[4], 10f, Ui.DIM, false), marginTop(a, 2));
            if (ct[5] != null && !ct[5].isEmpty())
                card.addView(Ui.tv(a, "\ud83d\udcde " + ct[5], 10f, Ui.DIM, false), marginTop(a, 2));
            if (ct[6] != null && !ct[6].isEmpty())
                card.addView(Ui.tv(a, "\u2709\ufe0f " + ct[6], 10f, Ui.DIM, false), marginTop(a, 2));
            if (ct[7] != null && !ct[7].isEmpty())
                card.addView(Ui.tv(a, "Telegram: " + ct[7], 10f, Ui.DIM, false), marginTop(a, 2));
            if (ct[8] != null && !ct[8].isEmpty())
                card.addView(Ui.tv(a, "\ud83c\udf10 " + ct[8], 10f, Ui.DIM, false), marginTop(a, 2));
            col.addView(card, marginTop(a, 8));
        }
        showFullScreen("\ud83d\uddfa\ufe0f Directorio", col, false, null, false, "Todas".equals(provincia));
    }
    private void loadFaqs() {
        ensureDb();
        if (db == null || faqContainer == null) return;
        faqContainer.removeAllViews();
        MainActivity a = activity();
        Cursor c = db.rawQuery("SELECT pregunta, respuesta, fuente_articulos FROM preguntas ORDER BY id", null);
        while (c.moveToNext()) {
            final String preg = c.getString(0);
            final String resp = c.getString(1);
            final String fuente = c.getString(2);
            LinearLayout card = Ui.card(a);
            card.setBackground(Ui.ripple(a, Ui.CARD, 18f, 587202559));
            card.setClickable(true);
            LinearLayout r = Ui.row(a);
            r.addView(Ui.tv(a, "\u2753 " + preg, 12f, Ui.TEXT, true), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            final TextView chev = Ui.tv(a, "\u25be", 16f, Ui.DIM, true);
            r.addView(chev);
            card.addView(r);
            final TextView an = Ui.tv(a, (resp == null ? "" : resp) + (fuente == null ? "" : "\n\nFuente: " + fuente), 11f, Ui.DIM, false);
            an.setVisibility(View.GONE);
            card.addView(an, marginTop(a, 6));
            card.setOnClickListener(v -> {
                boolean open = an.getVisibility() != View.VISIBLE;
                an.setVisibility(open ? View.VISIBLE : View.GONE);
                chev.animate().rotation(open ? 180f : 0f).setDuration(200).start();
            });
            faqContainer.addView(card, marginTop(a, 8));
        }
        c.close();
    }

    private MediaRecorder recorder;
    private File currentAudio;
    private MediaPlayer playingPlayer;
    private TextView playingBtn;

    private void recordAudio() {
        MainActivity a = activity();
        a.requestAudio(() -> {
            try {
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("ddMMyyyy_hhmmss", java.util.Locale.getDefault());
                String ts = sdf.format(new java.util.Date());
                String ampm = new java.text.SimpleDateFormat("a", java.util.Locale.getDefault()).format(new java.util.Date()).toLowerCase();
                String fileName = "Audio_Evidenc_" + ts + ampm + ".m4a";
                currentAudio = new File(evidenciasDir, fileName);

                recorder = new MediaRecorder();
                recorder.setAudioSource(MediaRecorder.AudioSource.MIC);
                recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
                recorder.setAudioSamplingRate(44100);
                recorder.setAudioEncodingBitRate(192000);
                recorder.setOutputFile(currentAudio.getAbsolutePath());
                recorder.prepare();
                recorder.start();

                Dialog recDialog = new Dialog(a);
                recDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                recDialog.setCancelable(false);

                FrameLayout overlay = new FrameLayout(a);
                overlay.setBackgroundColor(0x8C000000);
                overlay.setClickable(true);

                // Elapsed time in top-left corner
                final TextView timeView = Ui.tv(a, "00:00:00.0", 12f, Ui.isDark(a) ? Color.WHITE : 0xFF1F1F1F, true);
                timeView.setGravity(Gravity.CENTER);

                final long startTime = System.currentTimeMillis();
                final Handler handler = new Handler(Looper.getMainLooper());
                final Runnable[] tickHolder = new Runnable[1];
                Runnable tick = new Runnable() {
                    public void run() {
                        long elapsed = System.currentTimeMillis() - startTime;
                        int ms = (int) ((elapsed % 1000) / 100);
                        int sec = (int) ((elapsed / 1000) % 60);
                        int min = (int) ((elapsed / 60000) % 60);
                        int hr = (int) (elapsed / 3600000);
                        timeView.setText(String.format(java.util.Locale.getDefault(), "%02d:%02d:%02d.%d", hr, min, sec, ms));
                        handler.postDelayed(this, 100);
                    }
                };
                tickHolder[0] = tick;
                handler.post(tick);

                LinearLayout box = new LinearLayout(a);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setGravity(Gravity.CENTER);
                boolean dark = Ui.isDark(a);
                int modalBg = dark ? 0xFF202020 : 0xFFF3F3F3;
                int modalText = dark ? Color.WHITE : 0xFF1F1F1F;
                int modalSub = dark ? 0xFFA0A0A0 : 0xFF595959;
                int btnBg = dark ? 0xFF2D2D2D : 0xFFE5E5E5;
                int btnBgPressed = dark ? 0xFF333333 : 0xFFD6D6D6;
                int dotColor = dark ? 0xFFFFFFFF : 0xFF1F1F1F;
                box.setPadding(Ui.dp(a, 16), Ui.dp(a, 14), Ui.dp(a, 16), Ui.dp(a, 14));
                box.setBackground(makeRounded(modalBg, 10));

                FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(Ui.dp(a, 230), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
                overlay.addView(box, boxLp);

                LinearLayout row = new LinearLayout(a);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER);
                row.setPadding(0, 0, 0, Ui.dp(a, 12));

                View redDot = new View(a);
                redDot.setBackground(makeCircle(0xFFEF4444));
                LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(Ui.dp(a, 8), Ui.dp(a, 8));
                dotLp.rightMargin = Ui.dp(a, 6);
                row.addView(redDot, dotLp);

                TextView mic = Ui.tv(a, "\ud83c\udfa4", 18f, modalText, false);
                LinearLayout.LayoutParams micLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                micLp.rightMargin = Ui.dp(a, 6);
                row.addView(mic, micLp);

                TextView recText = Ui.tv(a, "Grabando", 13f, modalText, true);
                row.addView(recText);

                LinearLayout dots = new LinearLayout(a);
                dots.setOrientation(LinearLayout.HORIZONTAL);
                dots.setGravity(Gravity.CENTER_VERTICAL);
                for (int i = 0; i < 3; i++) {
                    View dd = new View(a);
                    dd.setBackground(makeCircle(dotColor));
                    LinearLayout.LayoutParams ddlp = new LinearLayout.LayoutParams(Ui.dp(a, 3), Ui.dp(a, 3));
                    ddlp.leftMargin = Ui.dp(a, 2);
                    dots.addView(dd, ddlp);
                }
                LinearLayout.LayoutParams dotsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                dotsLp.leftMargin = Ui.dp(a, 4);
                row.addView(dots, dotsLp);

                box.addView(row);

                TextView stopBtn = new TextView(a);
                stopBtn.setText("\u23f9  Detener y Guardar");
                stopBtn.setTextColor(modalText);
                stopBtn.setTextSize(12.5f);
                stopBtn.setGravity(Gravity.CENTER);
                stopBtn.setPadding(Ui.dp(a, 10), Ui.dp(a, 7), Ui.dp(a, 10), Ui.dp(a, 7));
                stopBtn.setBackground(makeRounded(btnBg, 6));
                LinearLayout.LayoutParams stopLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                box.addView(stopBtn, stopLp);
                box.addView(timeView, marginTop(a, 8));

                recDialog.setContentView(overlay);
                Window w = recDialog.getWindow();
                if (w != null) {
                    w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
                    w.setBackgroundDrawable(new ColorDrawable(0x00000000));
                }
                recDialog.show();

                redDot.animate().alpha(0.2f).setDuration(500).withEndAction(new Runnable() {
                    public void run() { redDot.animate().alpha(1f).setDuration(500).withEndAction(this).start(); }
                }).start();

                animateDots(dots);

                box.setScaleX(0.9f); box.setScaleY(0.9f); box.setAlpha(0f);
                box.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(200).start();

                overlay.setAlpha(0f);
                overlay.animate().alpha(1f).setDuration(150).start();

                stopBtn.setOnClickListener(v -> {
                    handler.removeCallbacks(tickHolder[0]);
                    try { recorder.stop(); } catch (Exception ignored) {}
                    recorder.release();
                    recorder = null;
                    recDialog.dismiss();
                    refreshEvidencias();
                    Toast.makeText(a, "Audio guardado", Toast.LENGTH_SHORT).show();
                });

                stopBtn.setOnTouchListener(new View.OnTouchListener() {
                    public boolean onTouch(View view, MotionEvent event) {
                        if (event.getAction() == MotionEvent.ACTION_DOWN) {
                            view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).start();
                            stopBtn.setBackgroundColor(btnBgPressed);
                        } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                            view.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                            stopBtn.setBackgroundColor(btnBg);
                        }
                        return false;
                    }
                });

            } catch (Exception e) {
                Toast.makeText(a, "No se pudo grabar audio", Toast.LENGTH_SHORT).show();
                recorder = null;
            }
        });
    }

    private void animateDots(LinearLayout dots) {
        for (int i = 0; i < dots.getChildCount(); i++) {
            final View dd = dots.getChildAt(i);
            final long delay = i * 200L;
            dd.setAlpha(0.35f);
            dd.animate().translationY(-Ui.dp(activity(), 4)).alpha(1f).setStartDelay(delay).setDuration(400)
                    .withEndAction(new Runnable() {
                        public void run() {
                            dd.animate().translationY(0).alpha(0.35f).setDuration(400).withEndAction(new Runnable() {
                                public void run() { animateDotsSingle(dd, dots); }
                            }).start();
                        }
                    }).start();
        }
    }

    private void animateDotsSingle(View dd, LinearLayout dots) {
        dd.animate().translationY(-Ui.dp(activity(), 4)).alpha(1f).setDuration(400)
                .withEndAction(new Runnable() {
                    public void run() {
                        dd.animate().translationY(0).alpha(0.35f).setDuration(400)
                                .withEndAction(new Runnable() {
                                    public void run() { animateDotsSingle(dd, dots); }
                                }).start();
                    }
                }).start();
    }

    private GradientDrawable makeRounded(int color, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(Ui.dp(activity(), radiusDp));
        gd.setStroke(Ui.dp(activity(), 1), Ui.HAIR);
        return gd;
    }

    private GradientDrawable makeCircle(int color) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setShape(GradientDrawable.OVAL);
        return gd;
    }


    private void takePhoto() {
        MainActivity a = activity();
        a.requestCamera(() -> {
            try {
                File photo = new File(evidenciasDir, "foto_" + System.currentTimeMillis() + ".jpg");
                photo.createNewFile();
                Uri uri = androidx.core.content.FileProvider.getUriForFile(a, a.getPackageName() + ".fileprovider", photo);
                Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                i.putExtra(MediaStore.EXTRA_OUTPUT, uri);
                i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                a.startActivity(i);
                Toast.makeText(a, "Abriendo camara...", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(a, "No se pudo abrir la camara", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDeleteAll() {
        MainActivity a = activity();
        boolean dark = Ui.isDark(a);
        int modalBg = dark ? 0xFF202020 : 0xFFF3F3F3;
        int modalText = dark ? Color.WHITE : 0xFF1F1F1F;
        int modalSub = dark ? 0xFFA0A0A0 : 0xFF595959;
        int btnBg = dark ? 0xFF2D2D2D : 0xFFE5E5E5;
        File[] files = evidenciasDir.listFiles();
        int count = (files == null) ? 0 : files.length;
        if (count == 0) {
            Toast.makeText(a, "No hay evidencias para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }
        Dialog dlg = new Dialog(a);
        dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dlg.setCancelable(false);

        FrameLayout overlay = new FrameLayout(a);
        overlay.setBackgroundColor(0x8C000000);
        overlay.setClickable(true);

        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(Ui.dp(a, 16), Ui.dp(a, 16), Ui.dp(a, 16), Ui.dp(a, 16));
        box.setBackground(makeRounded(modalBg, 10));

        FrameLayout.LayoutParams boxLp = new FrameLayout.LayoutParams(Ui.dp(a, 260), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        overlay.addView(box, boxLp);

        TextView warn = Ui.tv(a, "\u26a0\ufe0f", 26f, modalText, false);
        warn.setGravity(Gravity.CENTER);
        box.addView(warn);

        TextView title = Ui.tv(a, "\u00bfEliminar toda la evidencia?", 13.5f, modalText, true);
        title.setGravity(Gravity.CENTER);
        box.addView(title, marginTop(a, 10));

        TextView text = Ui.tv(a, "Se borrar\u00e1n permanentemente todos los audios y fotos guardados. Esta acci\u00f3n no se puede deshacer.", 12f, modalSub, false);
        text.setGravity(Gravity.CENTER);
        box.addView(text, marginTop(a, 6));

        LinearLayout btnRow = new LinearLayout(a);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER);
        btnRow.setPadding(0, Ui.dp(a, 14), 0, 0);

        TextView cancelBtn = new TextView(a);
        cancelBtn.setText("\u2715  Cancelar");
        cancelBtn.setTextColor(modalText);
        cancelBtn.setTextSize(12.5f);
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setPadding(Ui.dp(a, 10), Ui.dp(a, 7), Ui.dp(a, 10), Ui.dp(a, 7));
        cancelBtn.setBackground(makeRounded(btnBg, 6));
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cancelLp.rightMargin = Ui.dp(a, 8);
        btnRow.addView(cancelBtn, cancelLp);

        TextView deleteBtn = new TextView(a);
        deleteBtn.setText("\ud83d\uddd1  Eliminar");
        deleteBtn.setTextColor(Color.WHITE);
        deleteBtn.setTextSize(12.5f);
        deleteBtn.setGravity(Gravity.CENTER);
        deleteBtn.setPadding(Ui.dp(a, 10), Ui.dp(a, 7), Ui.dp(a, 10), Ui.dp(a, 7));
        deleteBtn.setBackground(makeRounded(0xFFEF4444, 6));
        LinearLayout.LayoutParams deleteLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btnRow.addView(deleteBtn, deleteLp);

        box.addView(btnRow);

        dlg.setContentView(overlay);
        Window w = dlg.getWindow();
        if (w != null) {
            w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
            w.setBackgroundDrawable(new ColorDrawable(0x00000000));
        }
        dlg.show();

        // popIn + fadeIn
        box.setScaleX(0.9f); box.setScaleY(0.9f); box.setAlpha(0f);
        box.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(200).start();
        overlay.setAlpha(0f);
        overlay.animate().alpha(1f).setDuration(150).start();

        cancelBtn.setOnClickListener(v -> dlg.dismiss());

        deleteBtn.setOnClickListener(v -> {
            File[] fs = evidenciasDir.listFiles();
            if (fs != null) for (File f : fs) f.delete();
            dlg.dismiss();
            refreshEvidencias();
            Toast.makeText(a, "Evidencias eliminadas", Toast.LENGTH_SHORT).show();
        });

        // button press effects
        View.OnTouchListener fx = new View.OnTouchListener() {
            public boolean onTouch(View view, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(80).start();
                } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    view.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                }
                return false;
            }
        };
        cancelBtn.setOnTouchListener(fx);
        deleteBtn.setOnTouchListener(fx);
    }


    private void refreshEvidencias() {
        if (evidenciasList == null) return;
        // Release any active player
        if (playingPlayer != null) {
            try { playingPlayer.stop(); } catch (Exception ignored) {}
            playingPlayer.release();
            playingPlayer = null;
            playingBtn = null;
        }
        evidenciasList.removeAllViews();
        MainActivity a = activity();
        File[] files = evidenciasDir.listFiles();
        // Delete empty files (cancelled captures)
        if (files != null) {
            for (File f : files) {
                if (f.isFile() && f.length() == 0) f.delete();
            }
            files = evidenciasDir.listFiles();
        }
        // Filter out empty files
        List<File> nonEmpty = new ArrayList<>();
        if (files != null) for (File f : files) if (f.isFile() && f.length() > 0) nonEmpty.add(f);
        if (nonEmpty.isEmpty()) {
            evidenciasList.addView(Ui.tv(a, "Sin evidencias guardadas.", 11f, Ui.DIM, false));
            return;
        }
        files = nonEmpty.toArray(new File[0]);
        // sort by last modified desc
        java.util.Arrays.sort(files, (x, y) -> Long.compare(y.lastModified(), x.lastModified()));
        for (File f : files) {
            LinearLayout card = Ui.card(a);
            card.setBackground(Ui.ripple(a, Ui.CARD, 18f, 587202559));
            LinearLayout r = Ui.row(a);
            String name = f.getName();
            boolean isAudio = name.endsWith(".m4a") || name.endsWith(".3gp") || name.endsWith(".mp3");
            r.addView(Ui.tv(a, isAudio ? "\ud83c\udfa4" : "\ud83d\udcf7", 20f, Ui.TEXT, false));
            LinearLayout col = Ui.column(a);
            col.addView(Ui.tv(a, name, 12f, Ui.TEXT, true));
            String sizeStr = (f.length() / 1024) + " KB";
            if (isAudio) {
                String dur = audioDuration(f);
                if (dur != null) sizeStr = sizeStr + "  --  " + dur;
            }
            col.addView(Ui.tv(a, sizeStr, 10f, Ui.DIM, false), marginTop(a, 2));
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy-hh:mm a", java.util.Locale.US);
            String dateStr = sdf.format(new java.util.Date(f.lastModified())).toLowerCase();
            // capitalize? keep am/pm lowercase as requested
            col.addView(Ui.tv(a, "--  " + dateStr, 10f, Ui.DIM, false), marginTop(a, 2));
            LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            colLp.leftMargin = Ui.dp(a, 10);
            r.addView(col, colLp);
            // Play/Pause button (for audio) or view (for photo)
            final TextView playBtn = Ui.tv(a, isAudio ? "\u25b6" : "\ud83d\udc41", 18f, Ui.ACCENT, true);
            playBtn.setPadding(Ui.dp(a, 6), 0, Ui.dp(a, 6), 0);
            playBtn.setOnClickListener(v -> {
                if (!isAudio) {
                    viewEvidence(f);
                    return;
                }
                // toggle play/pause
                if (playingPlayer != null && playingBtn == playBtn) {
                    if (playingPlayer.isPlaying()) {
                        playingPlayer.pause();
                        playBtn.setText("\u25b6");
                    } else {
                        playingPlayer.start();
                        playBtn.setText("\u23f8");
                    }
                    return;
                }
                // stop previous
                if (playingPlayer != null) {
                    try { playingPlayer.stop(); } catch (Exception ignored) {}
                    playingPlayer.release();
                    if (playingBtn != null) playingBtn.setText("\u25b6");
                }
                try {
                    MediaPlayer mp = new MediaPlayer();
                    mp.setDataSource(f.getAbsolutePath());
                    mp.prepare();
                    mp.start();
                    playingPlayer = mp;
                    playingBtn = playBtn;
                    playBtn.setText("\u23f8");
                    mp.setOnCompletionListener(m -> {
                        playBtn.setText("\u25b6");
                        m.release();
                        if (playingPlayer == m) { playingPlayer = null; playingBtn = null; }
                    });
                } catch (Exception e) {
                    Toast.makeText(a, "No se pudo reproducir", Toast.LENGTH_SHORT).show();
                }
            });
            r.addView(playBtn);
            // Delete button
            TextView delBtn = Ui.tv(a, "\ud83d\uddd1", 18f, Ui.RED, true);
            delBtn.setPadding(Ui.dp(a, 6), 0, Ui.dp(a, 4), 0);
            delBtn.setOnClickListener(v -> {
                if (f.delete()) {
                    refreshEvidencias();
                    Toast.makeText(a, "Eliminado", Toast.LENGTH_SHORT).show();
                }
            });
            r.addView(delBtn);
            card.addView(r);
            evidenciasList.addView(card, marginTop(a, 6));
        }
    }

    private void viewEvidence(File f) {
        MainActivity a = activity();
        String name = f.getName();
        boolean isAudio = name.endsWith(".m4a") || name.endsWith(".3gp") || name.endsWith(".mp3");
        if (isAudio) {
            try {
                MediaPlayer mp = new MediaPlayer();
                mp.setDataSource(f.getAbsolutePath());
                mp.prepare();
                mp.start();
                Toast.makeText(a, "Reproduciendo audio", Toast.LENGTH_SHORT).show();
                mp.setOnCompletionListener(m -> m.release());
            } catch (Exception e) {
                Toast.makeText(a, "No se pudo reproducir", Toast.LENGTH_SHORT).show();
            }
        } else {
            Dialog d = new Dialog(a);
            d.requestWindowFeature(Window.FEATURE_NO_TITLE);
            ImageView iv = new ImageView(a);
            iv.setImageURI(Uri.fromFile(f));
            iv.setAdjustViewBounds(true);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout box = new LinearLayout(a);
            box.setGravity(Gravity.CENTER);
            box.setBackgroundColor(Color.BLACK);
            box.addView(iv, new LinearLayout.LayoutParams(-1, -1));
            d.setContentView(box);
            Window w = d.getWindow();
            if (w != null) {
                w.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
                w.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            }
            d.show();
        }
    }

    private String audioDuration(File f) {
        MediaPlayer mp = null;
        try {
            mp = new MediaPlayer();
            mp.setDataSource(f.getAbsolutePath());
            mp.prepare();
            int d = mp.getDuration();
            int ms = (d % 1000) / 100;
            int sec = (d / 1000) % 60;
            int min = (d / 60000) % 60;
            int hr = d / 3600000;
            return String.format(java.util.Locale.getDefault(), "%02d:%02d:%02d.%d", hr, min, sec, ms);
        } catch (Exception e) {
            return null;
        } finally {
            if (mp != null) { try { mp.release(); } catch (Exception ignored) {} }
        }
    }

    private void addFab(FrameLayout host, final ScrollView sv, String glyph, int bottomMargin, final View.OnClickListener action) {
        MainActivity a = activity();
        TextView btn = Ui.faIcon(a, glyph, Ui.isDark(a) ? -1 : Ui.TEXT, 16f);
        btn.setGravity(Gravity.CENTER);
        int size = Ui.dp(a, 42f);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Ui.CARD2);
        gd.setCornerRadius(size / 2f);
        btn.setBackground(gd);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setOnClickListener(action);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
        lp.gravity = Gravity.BOTTOM | Gravity.END;
        lp.rightMargin = Ui.dp(a, 12f);
        lp.bottomMargin = bottomMargin;
        host.addView(btn, lp);
    }

    private void addFullScreenFabs(FrameLayout host, final ScrollView sv) {
        MainActivity a = activity();
        int size = Ui.dp(a, 42f);
        int margin = Ui.dp(a, 12f);
        TextView up = Ui.faIcon(a, "\uf077", Ui.TEXT, 16f);
        up.setGravity(Gravity.CENTER);
        styleFab(up, size);
        up.setOnClickListener(v -> sv.smoothScrollTo(0, 0));
        FrameLayout.LayoutParams lpUp = new FrameLayout.LayoutParams(size, size);
        lpUp.gravity = Gravity.BOTTOM | Gravity.END;
        lpUp.rightMargin = margin;
        lpUp.bottomMargin = Ui.dp(a, 74f);
        host.addView(up, lpUp);

        TextView down = Ui.faIcon(a, "\uf078", Ui.TEXT, 16f);
        down.setGravity(Gravity.CENTER);
        styleFab(down, size);
        down.setOnClickListener(v -> sv.post(() -> sv.fullScroll(View.FOCUS_DOWN)));
        FrameLayout.LayoutParams lpDown = new FrameLayout.LayoutParams(size, size);
        lpDown.gravity = Gravity.BOTTOM | Gravity.END;
        lpDown.rightMargin = margin;
        lpDown.bottomMargin = Ui.dp(a, 24f);
        host.addView(down, lpDown);
    }

    private void styleFab(TextView b, int size) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Ui.CARD2);
        gd.setCornerRadius(size / 2f);
        b.setBackground(gd);
        b.setClickable(true);
        b.setFocusable(true);
    }

    private LinearLayout.LayoutParams marginTop(Activity activity, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(activity, i);
        return layoutParams;
    }

    public void rebuild() {
        if (playingPlayer != null) {
            try { playingPlayer.stop(); } catch (Exception ignored) {}
            playingPlayer.release();
            playingPlayer = null;
            playingBtn = null;
        }
        setBackgroundColor(Ui.BG);
        build();
    }

    @Override
    public void refresh() {
        refreshEvidencias();
    }
}
