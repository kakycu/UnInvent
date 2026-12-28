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
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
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
        questionInput = Ui.input(a, "Escribe tu duda, por ejemplo: ¿puede el inspector confiscar mi mercancía?", "");
        questionInput.setSingleLine(false);
        questionInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        questionInput.setMaxLines(4);
        questionInput.setMinLines(2);
        searchCard.addView(questionInput, marginTop(a, 4));
        TextView askBtn = Ui.button(a, "\ud83d\udd0e Preguntar", true, 44f);
        askBtn.setOnClickListener(v -> doAsk());
        searchCard.addView(askBtn, marginTop(a, 8));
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
        addFab(host, sv, "\uf077", Ui.dp(a, 192f), v -> sv.smoothScrollTo(0, 0));
        addFab(host, sv, "\ud83c\udfa4", Ui.dp(a, 136f), v -> recordAudio());
        addFab(host, sv, "\ud83d\udcf7", Ui.dp(a, 80f), v -> takePhoto());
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
    private Dialog showFullScreen(String title, View content, boolean showDownload, final String downloadAsset, boolean whiteBg, boolean showFabs, final Runnable exportPdfAction) {
        return showFullScreen(title, content, showDownload, downloadAsset, whiteBg, showFabs, exportPdfAction, null);
    }

    private Dialog showFullScreen(String title, View content, boolean showDownload, final String downloadAsset, boolean whiteBg, boolean showFabs, final Runnable exportPdfAction, View header) {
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
        if (exportPdfAction != null) {
            TextView exp = Ui.tv(a, "\uf1c1", 20f, Ui.TEXT, true);
            exp.setTypeface(Ui.fa(a));
            exp.setClickable(true);
            exp.setFocusable(true);
            exp.setPadding(Ui.dp(a, 8), 0, Ui.dp(a, 8), 0);
            exp.setOnClickListener(v -> exportPdfAction.run());
            bar.addView(exp);
        }
        TextView close = Ui.tv(a, "\u2715", 20f, Ui.TEXT, true);
        close.setPadding(Ui.dp(a, 8), 0, Ui.dp(a, 4), 0);
        close.setOnClickListener(v -> d.dismiss());
        bar.addView(close);
        inner.addView(bar, new LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT));
        if (header != null) {
            inner.addView(header, new LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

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
            long assetSize = -1;
            try (InputStream probe = activity().getAssets().open(DB_NAME)) {
                java.io.File tmp = new java.io.File(dir, DB_NAME + ".new");
                try (OutputStream os = new FileOutputStream(tmp)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = probe.read(buf)) > 0) os.write(buf, 0, n);
                }
                assetSize = tmp.length();
                if (!dbFile.exists() || dbFile.length() != assetSize) {
                    if (dbFile.exists()) dbFile.delete();
                    tmp.renameTo(dbFile);
                } else {
                    tmp.delete();
                }
            }
            db = SQLiteDatabase.openDatabase(dbFile.getAbsolutePath(), null, SQLiteDatabase.OPEN_READONLY);
        } catch (Exception e) {
            Toast.makeText(activity(), "No se pudo abrir la guia legal", Toast.LENGTH_SHORT).show();
        }
    }

    private void doAsk() {
        String q = questionInput.getText().toString().trim();
        if (q.length() < 3) {
            Toast.makeText(activity(), "Escribe un poco más para poder buscar algo útil", Toast.LENGTH_SHORT).show();
            return;
        }
        showResultados(q);
    }

    private String limpiarTexto(String s) {
        if (s == null) return "";
        String t = s.toLowerCase(java.util.Locale.ROOT);
        t = java.text.Normalizer.normalize(t, java.text.Normalizer.Form.NFD);
        t = t.replaceAll("\\p{Mn}+", "");
        t = t.replaceAll("[^a-z0-9ñ\\s]", " ");
        return t;
    }

    private java.util.List<String> tokenizar(String s) {
        java.util.List<String> out = new ArrayList<>();
        String t = limpiarTexto(s);
        String[] parts = t.split("\\s+");
        java.util.Set<String> vacias = new java.util.HashSet<>(java.util.Arrays.asList(
            "el","la","los","las","de","del","un","una","y","o","que","en","por","para","con","se","es","mi","me","no","si","a","al","lo","su","sus","como","esta","este","esa","ese","pero","porque","mas","cual","tengo","tiene","puedo","quiero","hay","ya"));
        for (String p : parts) {
            if (p.length() < 3) continue;
            if (vacias.contains(p)) continue;
            out.add(p);
        }
        return out;
    }

    private boolean comparten(String a, String b) {
        int la = a.length();
        int lb = b.length();
        int v = Math.min(4, Math.min(la, lb));
        if (la < v || lb < v) return false;
        return a.substring(0, v).equals(b.substring(0, v));
    }

    private int puntuar(java.util.List<String> tokensUsuario, String palabrasClave) {
        if (palabrasClave == null || palabrasClave.trim().isEmpty()) return 0;
        String limpio = limpiarTexto(palabrasClave);
        String[] toks = limpio.split("\\s+");
        java.util.List<String> tk = new ArrayList<>();
        for (String t : toks) if (!t.isEmpty()) tk.add(t);
        int score = 0;
        for (String tu : tokensUsuario) {
            for (String tc : tk) {
                if (comparten(tu, tc)) { score++; break; }
            }
        }
        return score;
    }

    private void justify(TextView tv) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            tv.setJustificationMode(android.text.Layout.JUSTIFICATION_MODE_INTER_WORD);
        }
    }

    private void showResultados(String consulta) {
        ensureDb();
        if (db == null) return;
        MainActivity a = activity();
        java.util.List<String> tokens = tokenizar(consulta);
        java.util.List<String[]> rowsP = new ArrayList<>();
        java.util.List<Integer> scoresP = new ArrayList<>();
        Cursor c = db.rawQuery("SELECT pregunta, palabras_clave, respuesta, fuente_articulos FROM preguntas", null);
        while (c.moveToNext()) {
            String pregunta = c.getString(0);
            String pk = c.getString(1);
            String respuesta = c.getString(2);
            String fuente = c.getString(3);
            int sc = tokens.isEmpty() ? 1 : puntuar(tokens, pk);
            if (sc <= 0 && !tokens.isEmpty()) continue;
            rowsP.add(new String[]{pregunta, respuesta, fuente});
            scoresP.add(sc);
        }
        c.close();
        java.util.List<Integer> idxP = new ArrayList<>();
        for (int i = 0; i < rowsP.size(); i++) idxP.add(i);
        java.util.Collections.sort(idxP, new java.util.Comparator<Integer>() {
            public int compare(Integer o1, Integer o2) {
                return scoresP.get(o2) - scoresP.get(o1);
            }
        });
        java.util.List<String[]> topP = new ArrayList<>();
        int maxP = Math.min(3, idxP.size());
        for (int i = 0; i < maxP; i++) topP.add(rowsP.get(idxP.get(i)));

        java.util.List<String[]> rowsF = new ArrayList<>();
        java.util.List<Integer> scoresF = new ArrayList<>();
        Cursor c2 = db.rawQuery("SELECT titulo_norma, referencia, texto, palabras_clave FROM fragmentos", null);
        while (c2.moveToNext()) {
            String titulo = c2.getString(0);
            String ref = c2.getString(1);
            String texto = c2.getString(2);
            String pk = c2.getString(3);
            int sc = tokens.isEmpty() ? 1 : puntuar(tokens, pk);
            if (sc <= 0 && !tokens.isEmpty()) continue;
            rowsF.add(new String[]{titulo, ref, texto});
            scoresF.add(sc);
        }
        c2.close();
        java.util.List<Integer> idxF = new ArrayList<>();
        for (int i = 0; i < rowsF.size(); i++) idxF.add(i);
        java.util.Collections.sort(idxF, new java.util.Comparator<Integer>() {
            public int compare(Integer o1, Integer o2) {
                return scoresF.get(o2) - scoresF.get(o1);
            }
        });
        java.util.List<String[]> topF = new ArrayList<>();
        int maxF = Math.min(6, idxF.size());
        for (int i = 0; i < maxF; i++) topF.add(rowsF.get(idxF.get(i)));

        LinearLayout col = Ui.column(a);
        TextView consultaTv = Ui.tv(a, "Tu consulta: \u201c" + consulta + "\u201d", 13f, Ui.DIM, true);
        col.addView(consultaTv);
        if (topP.isEmpty() && topF.isEmpty()) {
            TextView sin = Ui.tv(a, "No encontré nada parecido en los documentos que tengo cargados. Prueba con otras palabras, o revisa el banco de preguntas y los documentos completos.", 13f, Ui.DIM, false);
            col.addView(sin, marginTop(a, 16));
        }
        for (String[] r : topP) {
            LinearLayout card = new LinearLayout(a);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(Ui.dp(a, 16), Ui.dp(a, 16), Ui.dp(a, 16), Ui.dp(a, 16));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFFE3F5EB);
            bg.setCornerRadius(Ui.dp(a, 16));
            card.setBackground(bg);
            TextView qtv = Ui.tv(a, r[0] == null ? "" : r[0], 15f, 0xFF166B45, true);
            justify(qtv);
            card.addView(qtv);
            TextView rtv = Ui.tv(a, r[1] == null ? "" : r[1], 14f, 0xFF1B2A3D, false);
            justify(rtv);
            card.addView(rtv, marginTop(a, 8));
            if (r[2] != null && !r[2].trim().isEmpty()) {
                TextView ftv = Ui.tv(a, r[2], 11f, 0xFF166B45, false);
                ftv.setPadding(Ui.dp(a, 10), Ui.dp(a, 4), Ui.dp(a, 10), Ui.dp(a, 4));
                GradientDrawable chip = new GradientDrawable();
                chip.setColor(0xFFE3F5EB);
                chip.setCornerRadius(Ui.dp(a, 12));
                ftv.setBackground(chip);
                card.addView(ftv, marginTop(a, 10));
            }
            col.addView(card, marginTop(a, 12));
        }
        for (String[] r : topF) {
            LinearLayout card = Ui.card(a);
            String ref = r[1];
            if (ref == null || ref.trim().isEmpty()) {
                String t = r[0];
                if (t != null && t.length() > 60) t = t.substring(0, 60);
                ref = (t == null || t.isEmpty()) ? "Documento oficial" : t;
            }
            TextView refTv = Ui.tv(a, ref, 11f, 0xFF166B45, true);
            refTv.setPadding(Ui.dp(a, 10), Ui.dp(a, 4), Ui.dp(a, 10), Ui.dp(a, 4));
            GradientDrawable chip = new GradientDrawable();
            chip.setColor(0xFFE3F5EB);
            chip.setCornerRadius(Ui.dp(a, 12));
            refTv.setBackground(chip);
            card.addView(refTv);
            TextView txt = Ui.tv(a, r[2] == null ? "" : r[2], 13f, Ui.TEXT, false);
            justify(txt);
            card.addView(txt, marginTop(a, 10));
            col.addView(card, marginTop(a, 12));
        }
        final StringBuilder exportText = new StringBuilder();
        exportText.append("Consulta: ").append(consulta).append("\n\n");
        for (String[] r : topP) {
            exportText.append("Pregunta: ").append(r[0] == null ? "" : r[0]).append("\n");
            exportText.append(r[1] == null ? "" : r[1]).append("\n");
            if (r[2] != null && !r[2].trim().isEmpty()) exportText.append("Fuente: ").append(r[2]).append("\n");
            exportText.append("\n");
        }
        for (String[] r : topF) {
            exportText.append(r[2] == null ? "" : r[2]).append("\n\n");
        }
        Runnable exportPdfAction = new Runnable() {
            public void run() {
                exportResultadosPdf(consulta, exportText.toString());
            }
        };
        showFullScreen("Resultado", col, false, null, false, true, exportPdfAction);
    }

    private void exportResultadosPdf(String consulta, String text) {
        MainActivity a = activity();
        try {
            android.graphics.pdf.PdfDocument doc = new android.graphics.pdf.PdfDocument();
            int pageWidth = 595;
            int pageHeight = 842;
            int margin = 40;
            int y = margin;
            android.graphics.pdf.PdfDocument.PageInfo pi = new android.graphics.pdf.PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
            android.graphics.pdf.PdfDocument.Page page = doc.startPage(pi);
            android.graphics.Canvas canvas = page.getCanvas();
            android.graphics.Paint paint = new android.graphics.Paint();
            paint.setTextSize(12f);
            paint.setColor(android.graphics.Color.BLACK);
            float maxWidth = pageWidth - (2 * margin);
            String[] paragraphs = text.split("\n");
            for (String para : paragraphs) {
                String remaining = para;
                if (remaining.isEmpty()) { y += 8; continue; }
                while (remaining.length() > 0) {
                    int count = paint.breakText(remaining, true, maxWidth, null);
                    if (count <= 0) count = 1;
                    String chunk = remaining.substring(0, count);
                    remaining = remaining.substring(count);
                    if (y > pageHeight - margin) {
                        doc.finishPage(page);
                        pi = new android.graphics.pdf.PdfDocument.PageInfo.Builder(pageWidth, pageHeight, doc.getPages().size() + 1).create();
                        page = doc.startPage(pi);
                        canvas = page.getCanvas();
                        y = margin;
                    }
                    canvas.drawText(chunk, margin, y, paint);
                    y += 16;
                }
                y += 4;
            }
            doc.finishPage(page);
            File cacheDir = new File(a.getCacheDir(), "receipts");
            if (!cacheDir.exists()) cacheDir.mkdirs();
            File out = new File(cacheDir, "ControlLegal_Resultados.pdf");
            FileOutputStream fos = new FileOutputStream(out);
            doc.writeTo(fos);
            fos.close();
            doc.close();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, "ControlLegal_Resultados.pdf");
                values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                values.put(MediaStore.Downloads.IS_PENDING, 1);
                Uri uri = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    OutputStream os = a.getContentResolver().openOutputStream(uri);
                    FileInputStream fis = new FileInputStream(out);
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
                File dest = new File(downloads, "ControlLegal_Resultados.pdf");
                FileInputStream fis = new FileInputStream(out);
                FileOutputStream fos2 = new FileOutputStream(dest);
                byte[] buf2 = new byte[8192];
                int n;
                while ((n = fis.read(buf2)) > 0) fos2.write(buf2, 0, n);
                fis.close(); fos2.close();
            }
            Toast.makeText(a, "PDF guardado en Descargas", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(a, "No se pudo exportar PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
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

        // Header fijo con buscador y boton X para limpiar el filtro
        LinearLayout header = Ui.row(a);
        header.setPadding(Ui.dp(a, 12), Ui.dp(a, 8), Ui.dp(a, 12), Ui.dp(a, 8));
        TextView lupa = Ui.faIcon(a, "\uf002", Ui.DIM, 15f);
        lupa.setPadding(0, 0, Ui.dp(a, 8), 0);
        header.addView(lupa);
        final EditText search = Ui.input(a, "Buscar por norma, organismo o palabra...", "");
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        header.addView(search, sLp);
        final TextView clearBtn = Ui.faIcon(a, "\uf00d", Ui.DIM, 14f);
        clearBtn.setPadding(Ui.dp(a, 12), Ui.dp(a, 12), Ui.dp(a, 12), Ui.dp(a, 12));
        clearBtn.setBackground(Ui.ripple(a, Ui.CARD2, 10f, 587202559));
        clearBtn.setClickable(true);
        clearBtn.setVisibility(View.GONE);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(Ui.dp(a, 40), Ui.dp(a, 40));
        cLp.leftMargin = Ui.dp(a, 8);
        header.addView(clearBtn, cLp);

        LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 12), 0, Ui.dp(a, 12), Ui.dp(a, 24));
        final TextView empty = Ui.tv(a, "No hay documentos que coincidan con la busqueda.", 13f, Ui.DIM, false);
        empty.setVisibility(View.GONE);
        col.addView(empty, marginTop(a, 12));
        final List<View> cards = new ArrayList<>();
        final List<String> keys = new ArrayList<>();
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
            cards.add(card);
            keys.add(limpiarTexto((d[0] == null ? "" : d[0]) + " " + (d[1] == null ? "" : d[1]) + " " + (d[2] == null ? "" : d[2]) + " " + (d[3] == null ? "" : d[3])));
        }

        final Runnable applyFilter = new Runnable() {
            public void run() {
                String q = search.getText() == null ? "" : search.getText().toString();
                List<String> toks = tokenizar(q);
                boolean any = false;
                for (int i = 0; i < cards.size(); i++) {
                    boolean ok = true;
                    for (String t : toks) {
                        if (!keys.get(i).contains(t)) { ok = false; break; }
                    }
                    cards.get(i).setVisibility(ok ? View.VISIBLE : View.GONE);
                    if (ok) any = true;
                }
                empty.setVisibility(any ? View.GONE : View.VISIBLE);
                clearBtn.setVisibility(q.trim().isEmpty() ? View.GONE : View.VISIBLE);
            }
        };
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            public void afterTextChanged(Editable s) { applyFilter.run(); }
        });
        clearBtn.setOnClickListener(v -> {
            search.setText("");
            applyFilter.run();
        });
        showFullScreen("\ud83d\udcc4 Documentos oficiales", col, false, null, false, true, null, header);
    }

    private void openPdf(final String assetName, final String title) {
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
            final ParcelFileDescriptor pfd = ParcelFileDescriptor.open(out, ParcelFileDescriptor.MODE_READ_ONLY);
            final PdfRenderer renderer = new PdfRenderer(pfd);
            final int pageCount = renderer.getPageCount();
            DisplayMetrics dm = a.getResources().getDisplayMetrics();
            final int baseWidth = Math.max(100, dm.widthPixels - Ui.dp(a, 32));
            final int[] pageW = new int[pageCount];
            final int[] pageH = new int[pageCount];
            for (int i = 0; i < pageCount; i++) {
                PdfRenderer.Page p = renderer.openPage(i);
                pageW[i] = p.getWidth();
                pageH[i] = p.getHeight();
                p.close();
            }
            final float[] levels = {1f, 1.25f, 1.5f, 2f, 2.5f, 3f};
            final int[] levelIdx = {0};

            final LinearLayout pages = Ui.column(a);
            pages.setBackgroundColor(Color.WHITE);
            final LinearLayout[] boxes = new LinearLayout[pageCount];
            final ImageView[] ivs = new ImageView[pageCount];
            final int[] renderedW = new int[pageCount];
            for (int i = 0; i < pageCount; i++) {
                LinearLayout box = Ui.column(a);
                ImageView iv = new ImageView(a);
                iv.setBackgroundColor(0xFFEEF2F7);
                iv.setScaleType(ImageView.ScaleType.FIT_XY);
                box.addView(iv, new LinearLayout.LayoutParams(baseWidth, Math.max(1, Math.round((float) pageH[i] / (float) pageW[i] * baseWidth))));
                TextView lbl = Ui.tv(a, "Pagina " + (i + 1) + " de " + pageCount, 10f, 0xFF5A748C, false);
                box.addView(lbl, marginTop(a, 2));
                pages.addView(box, marginTop(a, i == 0 ? 0 : 12));
                boxes[i] = box;
                ivs[i] = iv;
            }
            final HorizontalScrollView hsv = new HorizontalScrollView(a);
            hsv.setBackgroundColor(Color.WHITE);
            hsv.setFillViewport(true);
            hsv.addView(pages, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            final Runnable applyLayout = new Runnable() {
                public void run() {
                    int w = Math.round(baseWidth * levels[levelIdx[0]]);
                    for (int i = 0; i < pageCount; i++) {
                        int h = Math.max(1, Math.round((float) pageH[i] / (float) pageW[i] * w));
                        ivs[i].setLayoutParams(new LinearLayout.LayoutParams(w, h));
                    }
                }
            };
            final Runnable clearAll = new Runnable() {
                public void run() {
                    for (int i = 0; i < pageCount; i++) {
                        ivs[i].setImageDrawable(null);
                        renderedW[i] = 0;
                    }
                }
            };
            final Runnable refreshVisible = new Runnable() {
                public void run() {
                    ScrollView sv = findParentScroll(hsv);
                    if (sv == null || sv.getHeight() <= 0) return;
                    int w = Math.round(baseWidth * levels[levelIdx[0]]);
                    int rw = Math.min(w, 1600);
                    int top = sv.getScrollY();
                    int bottom = top + sv.getHeight();
                    int first = -1, last = -1;
                    for (int i = 0; i < pageCount; i++) {
                        if (boxes[i].getBottom() >= top && boxes[i].getTop() <= bottom) {
                            if (first < 0) first = i;
                            last = i;
                        }
                    }
                    if (first < 0) return;
                    int keepFrom = Math.max(0, first - 2);
                    int keepTo = Math.min(pageCount - 1, last + 2);
                    for (int i = 0; i < pageCount; i++) {
                        if ((i < keepFrom || i > keepTo) && renderedW[i] != 0) {
                            ivs[i].setImageDrawable(null);
                            renderedW[i] = 0;
                        }
                    }
                    int drawFrom = Math.max(0, first - 1);
                    int drawTo = Math.min(pageCount - 1, last + 1);
                    for (int i = drawFrom; i <= drawTo; i++) {
                        if (renderedW[i] == rw) continue;
                        try {
                            PdfRenderer.Page pg = renderer.openPage(i);
                            int rh = Math.max(1, Math.round((float) pageH[i] / (float) pageW[i] * rw));
                            Bitmap bmp = Bitmap.createBitmap(rw, rh, Bitmap.Config.ARGB_8888);
                            bmp.eraseColor(Color.WHITE);
                            Matrix matrix = new Matrix();
                            float s = (float) rw / (float) pageW[i];
                            matrix.setScale(s, s);
                            pg.render(bmp, null, matrix, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                            pg.close();
                            ivs[i].setImageBitmap(bmp);
                            renderedW[i] = rw;
                        } catch (Exception ex) {
                            renderedW[i] = 0;
                        }
                    }
                }
            };

            // Barra de zoom fija
            LinearLayout zoomBar = Ui.row(a);
            zoomBar.setBackgroundColor(Color.WHITE);
            zoomBar.setPadding(Ui.dp(a, 12), Ui.dp(a, 8), Ui.dp(a, 12), Ui.dp(a, 8));
            final TextView pct = Ui.tv(a, "100%", 12f, 0xFF1B2A3D, true);
            final TextView minus = Ui.tv(a, "\uf068", 14f, 0xFF1B2A3D, true);
            minus.setTypeface(Ui.fa(a));
            minus.setGravity(Gravity.CENTER);
            minus.setPadding(Ui.dp(a, 14), Ui.dp(a, 10), Ui.dp(a, 14), Ui.dp(a, 10));
            minus.setBackground(Ui.ripple(a, 0xFFE2E8F0, 10f, 0x33000000));
            minus.setClickable(true);
            final TextView plus = Ui.tv(a, "\uf067", 14f, 0xFF1B2A3D, true);
            plus.setTypeface(Ui.fa(a));
            plus.setGravity(Gravity.CENTER);
            plus.setPadding(Ui.dp(a, 14), Ui.dp(a, 10), Ui.dp(a, 14), Ui.dp(a, 10));
            plus.setBackground(Ui.ripple(a, 0xFFE2E8F0, 10f, 0x33000000));
            plus.setClickable(true);
            final TextView fit = Ui.tv(a, "Ajustar", 12f, 0xFF1B2A3D, true);
            fit.setGravity(Gravity.CENTER);
            fit.setPadding(Ui.dp(a, 12), Ui.dp(a, 10), Ui.dp(a, 12), Ui.dp(a, 10));
            fit.setBackground(Ui.ripple(a, 0xFFE2E8F0, 10f, 0x33000000));
            fit.setClickable(true);
            LinearLayout.LayoutParams minusLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            minusLp.rightMargin = Ui.dp(a, 8);
            zoomBar.addView(minus, minusLp);
            zoomBar.addView(plus);
            LinearLayout.LayoutParams pctLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            pctLp.leftMargin = Ui.dp(a, 10);
            pctLp.rightMargin = Ui.dp(a, 10);
            zoomBar.addView(pct, pctLp);
            zoomBar.addView(fit);

            final Runnable zoomChanged = new Runnable() {
                public void run() {
                    pct.setText(Math.round(levels[levelIdx[0]] * 100f) + "%");
                    applyLayout.run();
                    clearAll.run();
                    pages.post(refreshVisible);
                }
            };
            minus.setOnClickListener(v -> {
                if (levelIdx[0] > 0) { levelIdx[0]--; zoomChanged.run(); }
            });
            plus.setOnClickListener(v -> {
                if (levelIdx[0] < levels.length - 1) { levelIdx[0]++; zoomChanged.run(); }
            });
            fit.setOnClickListener(v -> {
                levelIdx[0] = 0;
                zoomChanged.run();
            });

            // Zoom con dos dedos
            final float[] pinchFactor = {1f};
            final android.view.ScaleGestureDetector sgd = new android.view.ScaleGestureDetector(a, new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
                public boolean onScaleBegin(android.view.ScaleGestureDetector d) {
                    pinchFactor[0] = 1f;
                    return true;
                }
                public boolean onScale(android.view.ScaleGestureDetector d) {
                    pinchFactor[0] *= d.getScaleFactor();
                    return true;
                }
                public void onScaleEnd(android.view.ScaleGestureDetector d) {
                    float f = pinchFactor[0];
                    if (f > 1.15f && levelIdx[0] < levels.length - 1) { levelIdx[0]++; zoomChanged.run(); }
                    else if (f < 0.87f && levelIdx[0] > 0) { levelIdx[0]--; zoomChanged.run(); }
                }
            });
            hsv.setOnTouchListener(new View.OnTouchListener() {
                public boolean onTouch(View v, MotionEvent ev) {
                    sgd.onTouchEvent(ev);
                    return false;
                }
            });

            pages.getViewTreeObserver().addOnScrollChangedListener(new android.view.ViewTreeObserver.OnScrollChangedListener() {
                public void onScrollChanged() {
                    refreshVisible.run();
                }
            });

            Dialog d = showFullScreen("\ud83d\udcc4 " + title, hsv, true, assetName, true, true, null, zoomBar);
            d.setOnDismissListener(new DialogInterface.OnDismissListener() {
                public void onDismiss(DialogInterface di) {
                    try { renderer.close(); } catch (Exception ignored) {}
                    try { pfd.close(); } catch (Exception ignored) {}
                }
            });
            pages.post(refreshVisible);
        } catch (Exception e) {
            Toast.makeText(a, "No se pudo abrir el PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private ScrollView findParentScroll(View v) {
        android.view.ViewParent p = v.getParent();
        while (p != null) {
            if (p instanceof ScrollView) return (ScrollView) p;
            p = p.getParent();
        }
        return null;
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
        showFullScreen("\ud83d\uddfa\ufe0f Directorio", col, false, null, false, "Todas".equals(provincia), null);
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
        btn.setBackground(Ui.ripple(activity(), Ui.CARD2, size / 2f, Ui.ACCENT));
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
        b.setBackground(Ui.ripple(activity(), Ui.CARD2, size / 2f, Ui.ACCENT));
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
