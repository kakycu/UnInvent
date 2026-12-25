package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.DialogInterface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.TextUtils;
import java.util.ArrayList;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class DebtsScreen extends MainActivity.BaseScreen {
    private static final int FILTER_ALL = 1;
    private static final int FILTER_OPEN = 0;
    private static final int FILTER_OVERDUE = 2;
    private static final int PAGE_SIZE = 10;
    private int filter;
    private int page = 0;
    private String pageKey = "";
    private String debtQuery = "";
    private LinearLayout debtSection;
    private EditText debtSearch;
    private ScrollView debtScrollView;

    public DebtsScreen(Activity activity) {
        super(activity);
        this.filter = FILTER_OPEN;
    }

    @Override // com.unicorniosoftware.uniinvent.MainActivity.BaseScreen
    public void refresh() {
        GradientDrawable gradientDrawableGradient;
        removeAllViews();
        MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        double d = db.totalReceivable();
        int iOpenDebtCount = db.openDebtCount();
        int iOverdueDebtCount = db.overdueDebtCount();
        List<Db.Debt> listDebts = db.debts(false);
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        this.debtScrollView = scrollView;
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 2.0f), Ui.dp(mainActivityActivity, 28.0f));
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
        TextView titleDebts = Ui.title(mainActivityActivity, "Deudas");
        Ui.iconText(titleDebts, "\uf4c0", "Deudas");
        linearLayoutColumn2.addView(titleDebts);
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, "Cuentas por cobrar y abonos", 12.0f, Ui.DIM, false));
        linearLayoutRow.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(FILTER_OPEN, -2, 1.0f));
        TextView deletePaidBtn = Ui.tv(mainActivityActivity, "Eliminar Pagadas", 12.0f, Ui.RED, true);
        Ui.iconText(deletePaidBtn, "\uf1f8", "Eliminar Pagadas");
        deletePaidBtn.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 9.0f));
        deletePaidBtn.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 12.0f, 0x33FF0000));
        deletePaidBtn.setClickable(true);
        deletePaidBtn.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.DeletePaid
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DebtsScreen.this.confirmDeletePaidDebts();
            }
        });
        linearLayoutRow.addView(deletePaidBtn);

        TextView textViewTv = Ui.tv(mainActivityActivity, "Clientes", 12.0f, Ui.ACCENT, true);
        Ui.iconText(textViewTv, "\uf0c0", "Clientes");
        textViewTv.setPadding(Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 9.0f));
        textViewTv.setBackground(Ui.ripple(mainActivityActivity, Ui.accentTint(0x1F), 12.0f, 587202559));
        textViewTv.setClickable(true);
        textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DebtsScreen.this.manageCustomers();
            }
        });
        linearLayoutRow.addView(textViewTv);
        linearLayoutColumn.addView(linearLayoutRow);
        boolean dark = Ui.isDark(mainActivityActivity);
        LinearLayout linearLayoutColumn3 = Ui.column(mainActivityActivity);
        if (d > 0.0d) {
            // Deuda pendiente: tonos ámbar/naranja adaptados a cada tema.
            gradientDrawableGradient = Ui.gradient(mainActivityActivity,
                    dark ? 0xFF3B1D0B : 0xFFD97706,
                    dark ? 0xFFB45309 : 0xFFB45309, 20.0f);
        } else {
            // Sin deuda por cobrar: verde adaptado a cada tema.
            gradientDrawableGradient = Ui.gradient(mainActivityActivity,
                    dark ? 0xFF14261C : 0xFF22C55E,
                    dark ? 0xFF15803D : 0xFF15803D, 20.0f);
        }
        linearLayoutColumn3.setBackground(gradientDrawableGradient);
        linearLayoutColumn3.setPadding(Ui.dp(mainActivityActivity, 18.0f), Ui.dp(mainActivityActivity, 16.0f), Ui.dp(mainActivityActivity, 18.0f), Ui.dp(mainActivityActivity, 16.0f));
        TextView textViewTv2 = Ui.tv(mainActivityActivity, "TOTAL POR COBRAR", 11.0f, -855638017, true);
        textViewTv2.setLetterSpacing(0.14f);
        linearLayoutColumn3.addView(textViewTv2);
        linearLayoutColumn3.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, d), 30.0f, Ui.ON_DARK, true), top(mainActivityActivity, 4));
        linearLayoutColumn3.addView(Ui.tv(mainActivityActivity, iOpenDebtCount == 0 ? "No tienes deudas pendientes" : iOpenDebtCount + (iOpenDebtCount == FILTER_ALL ? " deuda pendiente" : " deudas pendientes") + "  -  " + db.debtorCount() + (db.debtorCount() == FILTER_ALL ? " cliente" : " clientes"), 12.0f, -637534209, false), top(mainActivityActivity, 3));
        if (iOverdueDebtCount > 0) {
            TextView textViewTv3 = Ui.tv(mainActivityActivity, iOverdueDebtCount + (iOverdueDebtCount == FILTER_ALL ? " deuda vencida" : " deudas vencidas"), 11.0f, Ui.ON_DARK, true);
            textViewTv3.setBackground(Ui.bg(mainActivityActivity, 1156531268, 10.0f));
            textViewTv3.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 4.0f));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.topMargin = Ui.dp(mainActivityActivity, 10.0f);
            linearLayoutColumn3.addView(textViewTv3, layoutParams);
        }
        linearLayoutColumn.addView(linearLayoutColumn3, top(mainActivityActivity, 16));
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        TextView textViewButton = Ui.button(mainActivityActivity, "+ Nueva deuda", true, 48.0f);
        textViewButton.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DebtsScreen.this.debtForm(0L, 0L);
            }
        });
        TextView textViewButton2 = Ui.button(mainActivityActivity, "+ Cliente", false, 48.0f);
        textViewButton2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DebtsScreen.this.customerForm(0L);
            }
        });
        linearLayoutRow2.addView(textViewButton, weight(mainActivityActivity, 1.0f, FILTER_OPEN, 6));
        linearLayoutRow2.addView(textViewButton2, weight(mainActivityActivity, 1.0f, 6, FILTER_OPEN));
        linearLayoutColumn.addView(linearLayoutRow2, top(mainActivityActivity, 12));
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(mainActivityActivity);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout linearLayoutRow3 = Ui.row(mainActivityActivity);
        linearLayoutRow3.addView(filterChip("Pendientes", FILTER_OPEN, "\uf017"));
        linearLayoutRow3.addView(filterChip("Vencidas", FILTER_OVERDUE, "\uf071"), marginLeft(mainActivityActivity, 8));
        linearLayoutRow3.addView(filterChip("Todas", FILTER_ALL, "\uf03a"), marginLeft(mainActivityActivity, 8));
        horizontalScrollView.addView(linearLayoutRow3);
        linearLayoutColumn.addView(horizontalScrollView, top(mainActivityActivity, 18));
        LinearLayout searchRow = Ui.row(mainActivityActivity);
        this.debtSearch = Ui.input(mainActivityActivity, "Buscar cliente o nota", this.debtQuery);
        searchRow.addView(this.debtSearch, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView clearSearch = Ui.faIcon(mainActivityActivity, "\uf00d", Ui.DIM, 14.0f);
        clearSearch.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        clearSearch.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        clearSearch.setClickable(true);
        clearSearch.setVisibility(this.debtQuery.length() > 0 ? View.VISIBLE : View.GONE);
        clearSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                debtQuery = "";
                if (debtSearch != null) debtSearch.setText("");
            }
        });
        searchRow.addView(clearSearch, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 40.0f), Ui.dp(mainActivityActivity, 40.0f)));
        this.debtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                debtQuery = s.toString();
                clearSearch.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                renderDebtSection();
            }
        });
        linearLayoutColumn.addView(searchRow, top(mainActivityActivity, 12));
        this.debtSection = Ui.column(mainActivityActivity);
        linearLayoutColumn.addView(this.debtSection, top(mainActivityActivity, 0));
        renderDebtSection();
        scrollView.addView(linearLayoutColumn);
        addView(scrollView, new LinearLayout.LayoutParams(-1, -1));
    }

    private String emptyTitle() {
        int i = this.filter;
        if (i == FILTER_OVERDUE) {
            return "Sin deudas vencidas";
        }
        return i == 0 ? "Todo cobrado" : "Aún no hay deudas";
    }

    private String emptyText() {
        int i = this.filter;
        if (i == FILTER_OVERDUE) {
            return "Ninguna deuda ha pasado su fecha de vencimiento.";
        }
        return i == 0 ? "No tienes saldos pendientes por cobrar." : "Registra una deuda manual o marca una venta como fiada.";
    }

    private TextView filterChip(String str, final int i, String glyph) {
        MainActivity mainActivityActivity = activity();
        boolean z = this.filter == i;
        int color = i == FILTER_OVERDUE ? Ui.RED : i == FILTER_ALL ? Ui.GREEN : Ui.BLUE;
        TextView textViewTv = Ui.tv(mainActivityActivity, str, 12.0f, z ? -1 : color, true);
        Ui.iconText(textViewTv, glyph, str);
        textViewTv.setPadding(Ui.dp(mainActivityActivity, 16.0f), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, 16.0f), Ui.dp(mainActivityActivity, 9.0f));
        textViewTv.setBackground(z ? Ui.ripple(mainActivityActivity, color, 20.0f, 0x33FFFFFF) : Ui.ripple(mainActivityActivity, Ui.CARD2, 20.0f, 587202559));
        textViewTv.setClickable(true);
        textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DebtsScreen.this.filter = i;
                DebtsScreen.this.refresh();
            }
        });
        return textViewTv;
    }

    private void renderDebtSection() {
        if (this.debtSection == null) {
            return;
        }
        this.debtSection.removeAllViews();
        MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        List<Db.Debt> listDebts = db.debts(false);
        String q = this.debtQuery == null ? "" : this.debtQuery.trim().toLowerCase();
        List<Db.Debt> filtered = new ArrayList<>();
        for (Db.Debt debt : listDebts) {
            if (this.filter != 0 && debt.isPaid()) {
                continue;
            }
            if (this.filter == FILTER_OVERDUE && !debt.isOverdue()) {
                continue;
            }
            if (!q.isEmpty()) {
                boolean match = debt.customerName != null && debt.customerName.toLowerCase().contains(q);
                if (!match && debt.note != null) {
                    match = debt.note.toLowerCase().contains(q);
                }
                if (!match) {
                    continue;
                }
            }
            filtered.add(debt);
        }
        String key = this.filter + "|" + (this.debtQuery == null ? "" : this.debtQuery);
        if (!key.equals(this.pageKey)) {
            this.pageKey = key;
            this.page = 0;
        }
        int total = filtered.size();
        int totalPages = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        if (this.page >= totalPages) {
            this.page = totalPages - 1;
        }
        if (this.page < 0) {
            this.page = 0;
        }
        LinearLayout row = Ui.row(mainActivityActivity);
        row.addView(Ui.section(mainActivityActivity, "Deudas"), new LinearLayout.LayoutParams(FILTER_OPEN, -2, 1.0f));
        row.addView(Ui.pill(mainActivityActivity, String.valueOf(filtered.size()), Ui.DIM));
        this.debtSection.addView(row, top(mainActivityActivity, 16));
        if (filtered.isEmpty()) {
            LinearLayout card = Ui.card(mainActivityActivity);
            card.addView(Ui.tv(mainActivityActivity, emptyTitle(), 15.0f, Ui.DIM, true));
            card.addView(Ui.tv(mainActivityActivity, emptyText(), 11.0f, Ui.DIM, false), top(mainActivityActivity, 4));
            this.debtSection.addView(card, top(mainActivityActivity, 8));
            return;
        }
        Ui.PageListener pageListener = new Ui.PageListener() {
            @Override
            public void onPageSelected(int newPage) {
                DebtsScreen.this.page = newPage;
                DebtsScreen.this.renderDebtSection();
                final ScrollView sv = DebtsScreen.this.debtScrollView;
                final LinearLayout section = DebtsScreen.this.debtSection;
                if (sv != null && section != null) {
                    sv.post(new Runnable() {
                        @Override
                        public void run() {
                            sv.smoothScrollTo(0, section.getTop());
                        }
                    });
                }
            }
        };
        View topPager = Ui.pager(mainActivityActivity, this.page, total, PAGE_SIZE, pageListener);
        if (topPager != null) {
            this.debtSection.addView(topPager, top(mainActivityActivity, 8));
        }
        int start = this.page * PAGE_SIZE;
        int end = Math.min(total, start + PAGE_SIZE);
        for (int i = start; i < end; i++) {
            this.debtSection.addView(debtCard(filtered.get(i)), top(mainActivityActivity, 8));
        }
        View bottomPager = Ui.pager(mainActivityActivity, this.page, total, PAGE_SIZE, pageListener);
        if (bottomPager != null) {
            this.debtSection.addView(bottomPager, top(mainActivityActivity, 10));
        }
    }

    private View debtCard(final Db.Debt debt) {
        int i;
        String str;
        MainActivity mainActivityActivity = activity();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setBackground(Ui.rippleOutline(mainActivityActivity, Ui.CARD, Ui.HAIR, 14.0f, 352321535));
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 12.0f), Ui.dp(mainActivityActivity, 14.0f), Ui.dp(mainActivityActivity, 12.0f));
        linearLayoutColumn.setClickable(true);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, debt.customerName, 15.0f, Ui.TEXT, true));
        String str2 = "Registrada " + Ui.prettyShortDate(debt.date);
        if (debt.dueDate != null && debt.dueDate.length() > 0) {
            str2 = str2 + "  -  vence " + Ui.prettyShortDate(debt.dueDate);
        }
        linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, str2, 10.5f, Ui.DIM, false), top(mainActivityActivity, 3));
        linearLayoutRow.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(FILTER_OPEN, -2, 1.0f));
        LinearLayout linearLayoutColumn3 = Ui.column(mainActivityActivity);
        linearLayoutColumn3.setGravity(8388613);
        if (debt.isPaid()) {
            i = Ui.GREEN;
        } else {
            i = debt.isOverdue() ? Ui.RED : Ui.AMBER;
        }
        TextView textViewTv = Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, debt.balance()), 18.0f, i, true);
        textViewTv.setGravity(8388613);
        linearLayoutColumn3.addView(textViewTv);
        if (debt.isPaid()) {
            str = "PAGADA";
        } else {
            str = debt.isOverdue() ? "VENCIDA" : "PENDIENTE";
        }
        linearLayoutColumn3.addView(Ui.pill(mainActivityActivity, str, i), top(mainActivityActivity, 5));
        linearLayoutRow.addView(linearLayoutColumn3);
        linearLayoutColumn.addView(linearLayoutRow);
        String str3 = "Total " + Ui.money(mainActivityActivity, debt.amount) + "  -  abonado " + Ui.money(mainActivityActivity, debt.paid);
        if (debt.groupId > 0) {
            str3 = str3 + "  -  venta fiada";
        }
        linearLayoutColumn.addView(Ui.tv(mainActivityActivity, str3, 10.5f, Ui.DIM, false), top(mainActivityActivity, 7));
        if (debt.note != null && debt.note.trim().length() > 0) {
            TextView textViewTv2 = Ui.tv(mainActivityActivity, debt.note, 11.0f, Ui.DIM, false);
            textViewTv2.setSingleLine(true);
            textViewTv2.setEllipsize(TextUtils.TruncateAt.END);
            linearLayoutColumn.addView(textViewTv2, top(mainActivityActivity, 5));
        }
        linearLayoutColumn.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                DebtsScreen.this.debtDetail(debt.id);
            }
        });
        return linearLayoutColumn;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void debtDetail(final long j) {
        String str;
        final Modal[] alertDialogArr;
        MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        final Db.Debt debt = db.debt(j);
        if (debt == null) {
            refresh();
            return;
        }
        List<Db.Payment> listPaymentsForDebt = db.paymentsForDebt(j);
        Modal[] alertDialogArr2 = new Modal[FILTER_ALL];
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 20.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 20.0f), FILTER_OPEN);
        LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        linearLayoutRow.addView(Ui.tv(mainActivityActivity, debt.customerName, 18.0f, Ui.TEXT, true), new LinearLayout.LayoutParams(FILTER_OPEN, -2, 1.0f));
        if (debt.isPaid()) {
            str = "PAGADA";
        } else {
            str = debt.isOverdue() ? "VENCIDA" : "PENDIENTE";
        }
        linearLayoutRow.addView(Ui.pill(mainActivityActivity, str, debt.isPaid() ? Ui.GREEN : debt.isOverdue() ? Ui.RED : Ui.AMBER));
        linearLayoutCard.addView(linearLayoutRow);
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, "Saldo pendiente", 10.0f, Ui.DIM, true), top(mainActivityActivity, 14));
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, Ui.money(mainActivityActivity, debt.balance()), 26.0f, debt.isPaid() ? Ui.GREEN : Ui.AMBER, true), top(mainActivityActivity, FILTER_OVERDUE));
        LinearLayout linearLayoutRow2 = Ui.row(mainActivityActivity);
        linearLayoutRow2.addView(detailStat("Monto total", Ui.money(mainActivityActivity, debt.amount), -1), weight(mainActivityActivity, 1.0f, FILTER_OPEN, 5));
        linearLayoutRow2.addView(detailStat("Abonado", Ui.money(mainActivityActivity, debt.paid), Ui.GREEN), weight(mainActivityActivity, 1.0f, 5, FILTER_OPEN));
        linearLayoutCard.addView(linearLayoutRow2, top(mainActivityActivity, 12));
        String str2 = "Registrada: " + Ui.prettyShortDate(debt.date);
        if (debt.dueDate != null && debt.dueDate.length() > 0) {
            str2 = str2 + "\nVence: " + Ui.prettyShortDate(debt.dueDate);
        }
        if (debt.groupId > 0) {
            str2 = str2 + "\nOrigen: venta fiada";
        }
        if (debt.note != null && debt.note.trim().length() > 0) {
            str2 = str2 + "\nNota: " + debt.note;
        }
        float f = 11.0f;
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, str2, 11.0f, Ui.DIM, false), top(mainActivityActivity, 10));
        linearLayoutColumn.addView(linearLayoutCard);
        linearLayoutColumn.addView(Ui.section(mainActivityActivity, "Abonos"), top(mainActivityActivity, 16));
        float f2 = 12.0f;
        if (listPaymentsForDebt.isEmpty()) {
            linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "Todavía no hay abonos registrados.", 12.0f, Ui.DIM, false), top(mainActivityActivity, 5));
        } else {
            for (final Db.Payment payment : listPaymentsForDebt) {
                LinearLayout linearLayoutRow3 = Ui.row(mainActivityActivity);
                linearLayoutRow3.setBackground(Ui.rippleOutline(mainActivityActivity, Ui.CARD, Ui.HAIR, f2, 352321535));
                linearLayoutRow3.setPadding(Ui.dp(mainActivityActivity, f2), Ui.dp(mainActivityActivity, 9.0f), Ui.dp(mainActivityActivity, f2), Ui.dp(mainActivityActivity, 9.0f));
                LinearLayout linearLayoutColumn2 = Ui.column(mainActivityActivity);
                linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, Ui.prettyShortDate(payment.date), f, Ui.TEXT, true));
                if (payment.note == null || payment.note.trim().length() <= 0) {
                    linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, "Abono", 10.0f, Ui.DIM, false), top(mainActivityActivity, FILTER_OVERDUE));
                } else {
                    linearLayoutColumn2.addView(Ui.tv(mainActivityActivity, payment.note, 10.0f, Ui.DIM, false), top(mainActivityActivity, FILTER_OVERDUE));
                }
                linearLayoutRow3.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(FILTER_OPEN, -2, 1.0f));
                linearLayoutRow3.addView(Ui.tv(mainActivityActivity, "+" + Ui.money(mainActivityActivity, payment.amount), 13.0f, Ui.GREEN, true));
                linearLayoutRow3.setLongClickable(true);
                linearLayoutRow3.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.6
                    @Override // android.view.View.OnLongClickListener
                    public boolean onLongClick(View view) {
                        DebtsScreen.this.confirmDeletePayment(payment);
                        return true;
                    }
                });
                linearLayoutColumn.addView(linearLayoutRow3, top(mainActivityActivity, 6));
                f2 = 12.0f;
                f = 11.0f;
            }
            linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "Mantén pulsado un abono para eliminarlo.", 10.0f, Ui.DIM, false), top(mainActivityActivity, 6));
        }
        if (debt.isPaid()) {
            alertDialogArr = alertDialogArr2;
        } else {
            TextView textViewButton = Ui.button(mainActivityActivity, "Abonar", true, 48.0f);
            alertDialogArr = alertDialogArr2;
            textViewButton.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    alertDialogArr[DebtsScreen.FILTER_OPEN].dismiss();
                    DebtsScreen.this.paymentDialog(j, false);
                }
            });
            linearLayoutColumn.addView(textViewButton, top(mainActivityActivity, 16));
            TextView textViewButton2 = Ui.button(mainActivityActivity, "Cobrar todo (" + Ui.money(mainActivityActivity, debt.balance()) + ")", false, 46.0f);
            textViewButton2.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.8
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    alertDialogArr[DebtsScreen.FILTER_OPEN].dismiss();
                    DebtsScreen.this.paymentDialog(j, true);
                }
            });
            linearLayoutColumn.addView(textViewButton2, top(mainActivityActivity, 8));
        }
        TextView textViewButton3 = Ui.button(mainActivityActivity, "Editar deuda", false, 46.0f);
        textViewButton3.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                alertDialogArr[DebtsScreen.FILTER_OPEN].dismiss();
                DebtsScreen.this.debtForm(j, 0L);
            }
        });
        linearLayoutColumn.addView(textViewButton3, top(mainActivityActivity, 8));
        TextView textViewButton4 = Ui.button(mainActivityActivity, "Eliminar deuda", false, 46.0f);
        textViewButton4.setTextColor(Ui.RED);
        textViewButton4.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                alertDialogArr[DebtsScreen.FILTER_OPEN].dismiss();
                DebtsScreen.this.confirmDeleteDebt(debt);
            }
        });
        linearLayoutColumn.addView(textViewButton4, top(mainActivityActivity, 8));
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        scrollView.addView(linearLayoutColumn);
        Modal alertDialogCreate = Ui.builder(mainActivityActivity).setTitle("Detalle de deuda").setView(scrollView).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).create();
        alertDialogArr[FILTER_OPEN] = alertDialogCreate;
        alertDialogCreate.show();
        Ui.decorateDialog(alertDialogCreate);
    }

    private View detailStat(String str, String str2, int i) {
        MainActivity mainActivityActivity = activity();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        TextView textViewTv = Ui.tv(mainActivityActivity, str, 10.0f, Ui.DIM, false);
        TextView textViewTv2 = Ui.tv(mainActivityActivity, str2, 15.0f, i, true);
        linearLayoutColumn.addView(textViewTv);
        linearLayoutColumn.addView(textViewTv2, top(mainActivityActivity, FILTER_OVERDUE));
        return linearLayoutColumn;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDeletePayment(final Db.Payment payment) {
        final MainActivity mainActivityActivity = activity();
        Ui.builder(mainActivityActivity).setTitle("Eliminar abono").setMessage("Se quitará el abono de " + Ui.money(mainActivityActivity, payment.amount) + " del " + Ui.prettyShortDate(payment.date) + ".").setPositiveButton("Eliminar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.11
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                Db.get(mainActivityActivity).deletePayment(payment.id);
                Ui.toast(mainActivityActivity, "Abono eliminado");
                DebtsScreen.this.activity().refreshAll();
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDeleteDebt(final Db.Debt debt) {
        final MainActivity mainActivityActivity = activity();
        Ui.builder(mainActivityActivity).setTitle("Eliminar deuda").setMessage("Se borrará la deuda de " + debt.customerName + " por " + Ui.money(mainActivityActivity, debt.amount) + " y todos sus abonos. La venta original no se modifica.").setPositiveButton("Eliminar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.12
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                Db.get(mainActivityActivity).deleteDebt(debt.id);
                Ui.toast(mainActivityActivity, "Deuda eliminada");
                DebtsScreen.this.activity().refreshAll();
            }
        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void confirmDeletePaidDebts() {
        final MainActivity mainActivityActivity = activity();
        Ui.builder(mainActivityActivity).setTitle("Eliminar deudas pagadas").setMessage("¿Seguro que desea eliminar los Datos de las Deudas que ya están saldadas?").setPositiveButton("Sí", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.DeletePaidConfirm
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                int n = Db.get(mainActivityActivity).deletePaidDebts();
                Ui.toast(mainActivityActivity, n + " deuda(s) pagada(s) eliminada(s)");
                DebtsScreen.this.activity().refreshAll();
            }
        }).setNegativeButton("No", (DialogInterface.OnClickListener) null).setNeutralButton("Cancelar", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void paymentDialog(final long j, boolean z) {
        final MainActivity mainActivityActivity = activity();
        Db.Debt debt = Db.get(mainActivityActivity).debt(j);
        if (debt == null) {
            return;
        }
        double dBalance = debt.balance();
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 20.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 20.0f), FILTER_OPEN);
        LinearLayout linearLayoutCard = Ui.card(mainActivityActivity);
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, debt.customerName, 16.0f, Ui.TEXT, true));
        linearLayoutCard.addView(Ui.tv(mainActivityActivity, "Saldo pendiente: " + Ui.money(mainActivityActivity, dBalance), 12.0f, Ui.AMBER, true), top(mainActivityActivity, 3));
        linearLayoutColumn.addView(linearLayoutCard);
        final EditText editTextNumber = Ui.number(mainActivityActivity, "0.00", z ? Ui.num(dBalance) : "");
        final EditText editTextInput = Ui.input(mainActivityActivity, "AAAA-MM-DD", Db.today());
        LinearLayout dateRow = Ui.row(mainActivityActivity);
        dateRow.addView(editTextInput, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView calBtn = Ui.faIcon(mainActivityActivity, "\uf073", Ui.ACCENT, 16.0f);
        calBtn.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        calBtn.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        calBtn.setClickable(true);
        calBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.openDatePicker(mainActivityActivity, editTextInput);
            }
        });
        dateRow.addView(calBtn, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 40.0f), Ui.dp(mainActivityActivity, 40.0f)));
        final EditText editTextInput2 = Ui.input(mainActivityActivity, "Ej: efectivo, transferencia", "");
        editTextNumber.setContentDescription("campo_abono");
        field(linearLayoutColumn, "Monto del abono", editTextNumber);
        LinearLayout linearLayoutRow = Ui.row(mainActivityActivity);
        double[] dArr = {dBalance, Db.round2(dBalance / 2.0d)};
        String[] strArr = {"Todo", "Mitad"};
        int i = FILTER_OPEN;
        for (int i2 = FILTER_OVERDUE; i < i2; i2 = FILTER_OVERDUE) {
            final double d = dArr[i];
            String[] strArr2 = strArr;
            TextView textViewTv = Ui.tv(mainActivityActivity, strArr[i] + " (" + Ui.money(mainActivityActivity, d) + ")", 11.0f, Ui.ACCENT, true);
            Ui.iconText(textViewTv, i == 0 ? "\uf058" : "\uf529", strArr[i] + " (" + Ui.money(mainActivityActivity, d) + ")");
            textViewTv.setGravity(17);
            textViewTv.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
            double[] dArr2 = dArr;
            textViewTv.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
            textViewTv.setClickable(true);
            textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.13
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    editTextNumber.setText(Ui.num(d));
                    EditText editText = editTextNumber;
                    editText.setSelection(editText.getText().length());
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(FILTER_OPEN, -2, 1.0f);
            if (i > 0) {
                layoutParams.leftMargin = Ui.dp(mainActivityActivity, 8.0f);
            }
            linearLayoutRow.addView(textViewTv, layoutParams);
            i += FILTER_ALL;
            strArr = strArr2;
            dArr = dArr2;
        }
        linearLayoutColumn.addView(linearLayoutRow, top(mainActivityActivity, 8));
        field(linearLayoutColumn, "Fecha", dateRow);
        field(linearLayoutColumn, "Nota (opcional)", editTextInput2);
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        scrollView.addView(linearLayoutColumn);
        final Modal alertDialogCreate = Ui.builder(mainActivityActivity).setTitle("Registrar abono").setView(scrollView).setPositiveButton("Abonar", (DialogInterface.OnClickListener) null).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).create();
        alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.14
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface dialogInterface) {
                alertDialogCreate.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.14.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        double d2 = Ui.parse(editTextNumber.getText().toString());
                        String strTrim = editTextInput.getText().toString().trim();
                        if (d2 <= 0.0d) {
                            Ui.toast(mainActivityActivity, "Escribe un monto mayor que 0");
                            return;
                        }
                        if (!Ui.validDate(strTrim)) {
                            Ui.toast(mainActivityActivity, "Fecha inválida (AAAA-MM-DD)");
                            return;
                        }
                        String strAddPayment = Db.get(mainActivityActivity).addPayment(j, d2, strTrim, editTextInput2.getText().toString());
                        if (strAddPayment != null) {
                            Ui.toast(mainActivityActivity, strAddPayment);
                            return;
                        }
                        alertDialogCreate.dismiss();
                        Ui.toast(mainActivityActivity, "Abono registrado");
                        DebtsScreen.this.activity().refreshAll();
                    }
                });
            }
        });
        alertDialogCreate.show();
        Ui.decorateDialog(alertDialogCreate);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void debtForm(long j, long j2) {
        final MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        Db.Debt debt = j > 0 ? db.debt(j) : null;
        boolean z = debt == null;
        if (z) {
            debt = new Db.Debt();
        }
        final Db.Debt debt2 = debt;
        if (z) {
            debt2.date = Db.today();
            debt2.customerId = j2;
            Db.Customer customer = j2 > 0 ? db.customer(j2) : null;
            if (customer != null) {
                debt2.customerName = customer.name;
            }
        }
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 20.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 20.0f), FILTER_OPEN);
        final EditText editTextInput = Ui.input(mainActivityActivity, "Nombre del cliente", debt2.customerName);
        final EditText editTextNumber = Ui.number(mainActivityActivity, "0.00", z ? "" : Ui.num(debt2.amount));
        final EditText editTextInput2 = Ui.input(mainActivityActivity, "AAAA-MM-DD", debt2.date);
        LinearLayout dateRow2 = Ui.row(mainActivityActivity);
        dateRow2.addView(editTextInput2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView calBtn2 = Ui.faIcon(mainActivityActivity, "\uf073", Ui.ACCENT, 16.0f);
        calBtn2.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        calBtn2.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        calBtn2.setClickable(true);
        calBtn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.openDatePicker(mainActivityActivity, editTextInput2);
            }
        });
        dateRow2.addView(calBtn2, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 40.0f), Ui.dp(mainActivityActivity, 40.0f)));
        final EditText editTextInput3 = Ui.input(mainActivityActivity, "Opcional: AAAA-MM-DD", debt2.dueDate);
        LinearLayout dateRow3 = Ui.row(mainActivityActivity);
        dateRow3.addView(editTextInput3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView calBtn3 = Ui.faIcon(mainActivityActivity, "\uf073", Ui.ACCENT, 16.0f);
        calBtn3.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        calBtn3.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        calBtn3.setClickable(true);
        calBtn3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Ui.openDatePicker(mainActivityActivity, editTextInput3);
            }
        });
        dateRow3.addView(calBtn3, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 40.0f), Ui.dp(mainActivityActivity, 40.0f)));
        final EditText editTextInput4 = Ui.input(mainActivityActivity, "Ej: mercancía fiada", debt2.note);
        editTextInput.setContentDescription("campo_cliente");
        editTextNumber.setContentDescription("campo_monto_deuda");
        final long[] jArr = {debt2.customerId};
        LinearLayout customerRow = Ui.row(mainActivityActivity);
        customerRow.addView(editTextInput, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView customerArrow = Ui.faIcon(mainActivityActivity, "\uf078", Ui.DIM, 14.0f);
        customerArrow.setContentDescription("mostrar_clientes");
        customerArrow.setPadding(Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f), Ui.dp(mainActivityActivity, 10.0f), Ui.dp(mainActivityActivity, 8.0f));
        customerArrow.setBackground(Ui.ripple(mainActivityActivity, Ui.CARD2, 10.0f, 587202559));
        customerArrow.setClickable(true);
        customerArrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                editTextInput.requestFocus();
                editTextInput.performClick();
            }
        });
        customerRow.addView(customerArrow, new LinearLayout.LayoutParams(Ui.dp(mainActivityActivity, 38.0f), Ui.dp(mainActivityActivity, 38.0f)));
        attachCustomerDropdown(editTextInput, jArr);
        field(linearLayoutColumn, "Cliente", customerRow);
        field(linearLayoutColumn, "Monto de la deuda", editTextNumber);
        field(linearLayoutColumn, "Fecha", dateRow2);
        field(linearLayoutColumn, "Vence (opcional)", dateRow3);
        field(linearLayoutColumn, "Nota (opcional)", editTextInput4);
        if (!z) {
            linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "Abonado hasta ahora: " + Ui.money(mainActivityActivity, debt2.paid) + ". El monto no puede ser menor.", 10.0f, Ui.DIM, false), top(mainActivityActivity, 10));
        }
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        scrollView.addView(linearLayoutColumn);
        final Modal alertDialogCreate = Ui.builder(mainActivityActivity).setTitle(z ? "Nueva deuda" : "Editar deuda").setView(scrollView).setPositiveButton("Guardar", (DialogInterface.OnClickListener) null).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).create();
        if (alertDialogCreate.getWindow() != null) {
            alertDialogCreate.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        final boolean z2 = z;
        alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.15
            @Override // android.content.DialogInterface.OnShowListener
            public void onShow(DialogInterface dialogInterface) {
                alertDialogCreate.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.15.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        String strTrim = editTextInput.getText().toString().trim();
                        double d = Ui.parse(editTextNumber.getText().toString());
                        String strTrim2 = editTextInput2.getText().toString().trim();
                        String strTrim3 = editTextInput3.getText().toString().trim();
                        if (strTrim.isEmpty()) {
                            Ui.toast(mainActivityActivity, "Escribe el nombre del cliente");
                            return;
                        }
                        if (d <= 0.0d) {
                            Ui.toast(mainActivityActivity, "El monto debe ser mayor que 0");
                            return;
                        }
                        if (!Ui.validDate(strTrim2)) {
                            Ui.toast(mainActivityActivity, "Fecha inválida (AAAA-MM-DD)");
                            return;
                        }
                        if (!strTrim3.isEmpty() && !Ui.validDate(strTrim3)) {
                            Ui.toast(mainActivityActivity, "Vencimiento inválido (AAAA-MM-DD)");
                            return;
                        }
                        if (!strTrim3.isEmpty() && strTrim3.compareTo(strTrim2) < 0) {
                            Ui.toast(mainActivityActivity, "El vencimiento no puede ser anterior a la fecha");
                            return;
                        }
                        if (!z2 && d < debt2.paid - 0.005d) {
                            Ui.toast(mainActivityActivity, "El monto no puede ser menor que lo abonado");
                            return;
                        }
                        debt2.customerName = strTrim;
                        debt2.customerId = jArr[DebtsScreen.FILTER_OPEN];
                        Db.Customer customer2 = debt2.customerId > 0 ? Db.get(mainActivityActivity).customer(debt2.customerId) : null;
                        if (customer2 == null || !customer2.name.equalsIgnoreCase(strTrim)) {
                            debt2.customerId = 0L;
                        }
                        debt2.amount = d;
                        debt2.date = strTrim2;
                        debt2.dueDate = strTrim3;
                        debt2.note = editTextInput4.getText().toString();
                        if (z2) {
                            Db.get(mainActivityActivity).addDebt(debt2);
                        } else {
                            Db.get(mainActivityActivity).updateDebt(debt2);
                        }
                        alertDialogCreate.dismiss();
                        Ui.toast(mainActivityActivity, z2 ? "Deuda registrada" : "Deuda actualizada");
                        DebtsScreen.this.activity().refreshAll();
                    }
                });
            }
        });
        alertDialogCreate.show();
        Ui.decorateDialog(alertDialogCreate);
    }

    private void attachCustomerDropdown(final EditText input, final long[] selectedId) {
        final MainActivity a = activity();
        final LinearLayout content = Ui.column(a);
        content.setPadding(Ui.dp(a, 8.0f), Ui.dp(a, 8.0f), Ui.dp(a, 8.0f), Ui.dp(a, 8.0f));
        final ScrollView scroll = Ui.maxHeightScroll(a, Ui.dp(a, 240.0f));
        scroll.addView(content);
        GradientDrawable background = new GradientDrawable();
        background.setColor(Ui.CARD);
        background.setCornerRadius(Ui.dp(a, 12.0f));
        background.setStroke(Ui.dp(a, 1.0f), Ui.HAIR);
        final PopupWindow popup = new PopupWindow(scroll, Ui.dp(a, 240.0f), ViewGroup.LayoutParams.WRAP_CONTENT, false);
        popup.setBackgroundDrawable(background);
        popup.setOutsideTouchable(true);
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);
        popup.setElevation(Ui.dp(a, 8.0f));
        final boolean[] suppressAutoShow = {false};
        final Runnable rebuild = new Runnable() {
            @Override
            public void run() {
                content.removeAllViews();
                String query = input.getText() == null ? "" : input.getText().toString().trim().toLowerCase(java.util.Locale.US);
                List<Db.Customer> customers = Db.get(a).customers();
                int shown = 0;
                for (final Db.Customer customer : customers) {
                    String name = customer.name == null ? "" : customer.name;
                    String phone = customer.phone == null ? "" : customer.phone;
                    String note = customer.note == null ? "" : customer.note;
                    if (!query.isEmpty()
                            && !name.toLowerCase(java.util.Locale.US).contains(query)
                            && !phone.toLowerCase(java.util.Locale.US).contains(query)
                            && !note.toLowerCase(java.util.Locale.US).contains(query)) {
                        continue;
                    }
                    String label = name + (customer.balance > 0.0d ? "  ·  saldo " + Ui.money(a, customer.balance) : "");
                    TextView item = Ui.tv(a, label, 13.0f, Ui.TEXT, false);
                    Ui.iconText(item, "\uf007", label);
                    item.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, 10.0f), Ui.dp(a, 12.0f), Ui.dp(a, 10.0f));
                    item.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
                    item.setClickable(true);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                    lp.bottomMargin = Ui.dp(a, 4.0f);
                    item.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            suppressAutoShow[0] = true;
                            selectedId[0] = customer.id;
                            if (popup.isShowing()) {
                                popup.dismiss();
                            }
                            input.setText(customer.name);
                            input.setSelection(input.getText().length());
                            suppressAutoShow[0] = false;
                        }
                    });
                    content.addView(item, lp);
                    shown++;
                }
                if (shown == 0) {
                    String message = customers.isEmpty()
                            ? "Aún no hay clientes. Escribe el nombre para crearlo."
                            : "Sin coincidencias. Se guardará como cliente nuevo.";
                    TextView empty = Ui.tv(a, message, 12.0f, Ui.DIM, false);
                    empty.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 8.0f), Ui.dp(a, 10.0f), Ui.dp(a, 8.0f));
                    content.addView(empty);
                }
            }
        };
        input.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                rebuild.run();
                if (!popup.isShowing() && input.isShown()) {
                    popup.setWidth(Math.max(Ui.dp(a, 240.0f), input.getWidth()));
                    popup.showAsDropDown(input, 0, Ui.dp(a, 4.0f));
                }
            }
        });
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override
            public void afterTextChanged(Editable editable) {
                if (!suppressAutoShow[0] && selectedId[0] > 0) {
                    Db.Customer selected = Db.get(a).customer(selectedId[0]);
                    if (selected == null || selected.name == null || !selected.name.equalsIgnoreCase(editable.toString().trim())) {
                        selectedId[0] = 0;
                    }
                }
                if (suppressAutoShow[0]) {
                    return;
                }
                if (popup.isShowing()) {
                    rebuild.run();
                    popup.update(input, Math.max(Ui.dp(a, 240.0f), input.getWidth()), ViewGroup.LayoutParams.WRAP_CONTENT);
                } else if (editable.length() > 0 && input.hasFocus() && input.isShown()) {
                    rebuild.run();
                    popup.setWidth(Math.max(Ui.dp(a, 240.0f), input.getWidth()));
                    popup.showAsDropDown(input, 0, Ui.dp(a, 4.0f));
                }
            }
        });
        input.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {}
            @Override
            public void onViewDetachedFromWindow(View v) {
                if (popup.isShowing()) {
                    popup.dismiss();
                }
            }
        });
    }

    public void manageCustomers() {
        final MainActivity a = activity();
        final LinearLayout root = Ui.column(a);
        root.setPadding(Ui.dp(a, 20.0f), Ui.dp(a, 4.0f), Ui.dp(a, 20.0f), Ui.dp(a, 4.0f));

        final EditText search = Ui.input(a, "Buscar cliente", "");
        search.setContentDescription("buscar_cliente");
        LinearLayout searchRow = Ui.row(a);
        searchRow.addView(search, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final TextView clearSearch = Ui.faIcon(a, "\uf00d", Ui.DIM, 14.0f);
        clearSearch.setContentDescription("limpiar_filtro");
        clearSearch.setPadding(Ui.dp(a, 10.0f), Ui.dp(a, 8.0f), Ui.dp(a, 10.0f), Ui.dp(a, 8.0f));
        clearSearch.setBackground(Ui.ripple(a, Ui.CARD2, 10.0f, 587202559));
        clearSearch.setClickable(true);
        clearSearch.setVisibility(View.GONE);
        clearSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                search.setText("");
            }
        });
        searchRow.addView(clearSearch, new LinearLayout.LayoutParams(Ui.dp(a, 40.0f), Ui.dp(a, 40.0f)));
        root.addView(searchRow, top(a, 4));

        final LinearLayout listContainer = Ui.column(a);
        listContainer.setPadding(0, 0, 0, Ui.dp(a, 4.0f));

        final Runnable[] render = new Runnable[1];
        render[0] = new Runnable() {
            @Override
            public void run() {
                listContainer.removeAllViews();
                String q = (search.getText() == null) ? "" : search.getText().toString().trim().toLowerCase();
                clearSearch.setVisibility(q.length() > 0 ? View.VISIBLE : View.GONE);
                List<Db.Customer> customers = Db.get(a).customers();
                List<Db.Customer> filtered = new ArrayList<>();
                for (Db.Customer c : customers) {
                    if (q.isEmpty()) { filtered.add(c); continue; }
                    boolean match = c.name != null && c.name.toLowerCase().contains(q);
                    if (!match && c.phone != null) match = c.phone.toLowerCase().contains(q);
                    if (!match && c.note != null) match = c.note.toLowerCase().contains(q);
                    if (match) filtered.add(c);
                }
                float f = 11.0f;
                if (filtered.isEmpty()) {
                    listContainer.addView(Ui.tv(a, "Sin clientes que coincidan", 13.0f, Ui.DIM, false));
                }
                for (final Db.Customer customer : filtered) {
                    LinearLayout row = Ui.row(a);
                    row.setBackground(Ui.rippleOutline(a, Ui.CARD2, Ui.HAIR, 12.0f, 587202559));
                    row.setPadding(Ui.dp(a, 12.0f), Ui.dp(a, f), Ui.dp(a, 12.0f), Ui.dp(a, f));
                    LinearLayout col2 = Ui.column(a);
                    col2.addView(Ui.tv(a, customer.name, 14.0f, Ui.TEXT, true));
                    String str = (customer.phone == null || customer.phone.length() <= 0) ? "Sin teléfono" : customer.phone;
                    if (customer.note != null && customer.note.length() > 0) str = str + "  -  " + customer.note;
                    col2.addView(Ui.tv(a, str, 10.0f, Ui.DIM, false), top(a, 2));
                    row.addView(col2, new LinearLayout.LayoutParams(0, -2, 1.0f));
                    LinearLayout col3 = Ui.column(a);
                    col3.setGravity(8388613);
                    if (customer.balance > 0.0d) {
                        col3.addView(Ui.tv(a, Ui.money(a, customer.balance), 13.0f, Ui.AMBER, true));
                        col3.addView(Ui.tv(a, customer.openDebts + (customer.openDebts == 1 ? " deuda" : " deudas"), 10.0f, Ui.DIM, false), top(a, 2));
                    } else {
                        col3.addView(Ui.tv(a, "Al día", 11.0f, Ui.GREEN, true));
                    }
                    row.addView(col3);
                    row.setClickable(true);
                    row.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            DebtsScreen.this.customerForm(customer.id);
                        }
                    });
                    listContainer.addView(row, top(a, 7));
                    f = 11.0f;
                }
            }
        };

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                render[0].run();
            }
        });

        render[0].run();

        ScrollView scrollView = new ScrollView(a);
        scrollView.setFillViewport(false);
        scrollView.setClipToPadding(false);
        scrollView.addView(listContainer);
        int screenHeight = a.getResources().getDisplayMetrics().heightPixels;
        int listHeight = Math.max(Ui.dp(a, 150.0f), Math.min(Ui.dp(a, 360.0f), (int) (screenHeight * 0.42f)));
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(-1, listHeight);
        listLp.topMargin = Ui.dp(a, 8.0f);
        root.addView(scrollView, listLp);
        Modal m = Ui.builder(a).setTitle("Clientes").setView(root)
            .setPositiveButton("Nuevo", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    DebtsScreen.this.customerForm(0L);
                }
            }).setNegativeButton("Cerrar", (DialogInterface.OnClickListener) null).create();
        if (m.getWindow() != null) {
            m.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
        m.show();
        Ui.decorateDialog(m);
        search.requestFocus();
    }

    public void customerForm(long j) {
        MainActivity mainActivityActivity = activity();
        Db db = Db.get(mainActivityActivity);
        Db.Customer customer = j > 0 ? db.customer(j) : null;
        boolean z = customer == null;
        if (z) {
            customer = new Db.Customer();
        }
        LinearLayout linearLayoutColumn = Ui.column(mainActivityActivity);
        linearLayoutColumn.setPadding(Ui.dp(mainActivityActivity, 20.0f), Ui.dp(mainActivityActivity, 4.0f), Ui.dp(mainActivityActivity, 20.0f), FILTER_OPEN);
        EditText editTextInput = Ui.input(mainActivityActivity, "Ej: María Pérez", z ? "" : customer.name);
        EditText editTextInput2 = Ui.input(mainActivityActivity, "Opcional", z ? "" : customer.phone);
        EditText editTextInput4 = Ui.input(mainActivityActivity, "Opcional", z ? "" : customer.address);
        EditText editTextInput5 = Ui.input(mainActivityActivity, "Opcional", z ? "" : customer.whatsapp);
        EditText editTextInput3 = Ui.input(mainActivityActivity, "Ej: vecina de la cuadra", z ? "" : customer.note);
        field(linearLayoutColumn, "Nombre", editTextInput);
        field(linearLayoutColumn, "Teléfono (opcional)", editTextInput2);
        field(linearLayoutColumn, "Dirección (opcional)", editTextInput4);
        field(linearLayoutColumn, "WhatsApp (opcional)", editTextInput5);
        field(linearLayoutColumn, "Nota (opcional)", editTextInput3);
        if (!z) {
            List<Db.Debt> listDebtsForCustomer = db.debtsForCustomer(j);
            Iterator<Db.Debt> it = listDebtsForCustomer.iterator();
            double dBalance = 0.0d;
            while (it.hasNext()) {
                dBalance += it.next().balance();
            }
            linearLayoutColumn.addView(Ui.tv(mainActivityActivity, "Deudas registradas: " + listDebtsForCustomer.size() + "  -  saldo " + Ui.money(mainActivityActivity, dBalance), 10.0f, Ui.DIM, false), top(mainActivityActivity, 10));
        }
        ScrollView scrollView = new ScrollView(mainActivityActivity);
        scrollView.addView(linearLayoutColumn);
        Modal.Builder negativeButton = Ui.builder(mainActivityActivity).setTitle(z ? "Nuevo cliente" : "Editar cliente").setView(scrollView).setPositiveButton("Guardar", (DialogInterface.OnClickListener) null).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null);
        if (!z) {
            negativeButton.setNeutralButton("Eliminar", (DialogInterface.OnClickListener) null);
        }
        Modal alertDialogCreate = negativeButton.create();
        alertDialogCreate.setOnShowListener(new AnonymousClass19(alertDialogCreate, editTextInput, mainActivityActivity, customer, editTextInput2, editTextInput4, editTextInput5, editTextInput3, z));
        alertDialogCreate.show();
        Ui.decorateDialog(alertDialogCreate);
    }

    /* JADX INFO: renamed from: com.unicorniosoftware.uniinvent.DebtsScreen$19, reason: invalid class name */
    class AnonymousClass19 implements DialogInterface.OnShowListener {
        final /* synthetic */ Activity val$a;
        final /* synthetic */ Db.Customer val$cu;
        final /* synthetic */ Modal val$dialog;
        final /* synthetic */ EditText val$fAddress;
        final /* synthetic */ EditText val$fName;
        final /* synthetic */ EditText val$fNote;
        final /* synthetic */ EditText val$fPhone;
        final /* synthetic */ EditText val$fWhatsapp;
        final /* synthetic */ boolean val$isNew;

        AnonymousClass19(Modal alertDialog, EditText editText, Activity activity, Db.Customer customer, EditText editText2, EditText editText4, EditText editText5, EditText editText3, boolean z) {
            this.val$dialog = alertDialog;
            this.val$fName = editText;
            this.val$a = activity;
            this.val$cu = customer;
            this.val$fPhone = editText2;
            this.val$fAddress = editText4;
            this.val$fWhatsapp = editText5;
            this.val$fNote = editText3;
            this.val$isNew = z;
        }

        @Override // android.content.DialogInterface.OnShowListener
        public void onShow(DialogInterface dialogInterface) {
            this.val$dialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.19.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    String strTrim = AnonymousClass19.this.val$fName.getText().toString().trim();
                    if (strTrim.isEmpty()) {
                        Ui.toast(AnonymousClass19.this.val$a, "Escribe el nombre");
                        return;
                    }
                    AnonymousClass19.this.val$cu.name = strTrim;
                    AnonymousClass19.this.val$cu.phone = AnonymousClass19.this.val$fPhone.getText().toString().trim();
                    AnonymousClass19.this.val$cu.address = AnonymousClass19.this.val$fAddress.getText().toString().trim();
                    AnonymousClass19.this.val$cu.whatsapp = AnonymousClass19.this.val$fWhatsapp.getText().toString().trim();
                    AnonymousClass19.this.val$cu.note = AnonymousClass19.this.val$fNote.getText().toString().trim();
                    if (AnonymousClass19.this.val$isNew) {
                        Db.get(AnonymousClass19.this.val$a).insertCustomer(AnonymousClass19.this.val$cu);
                    } else if (!Db.get(AnonymousClass19.this.val$a).updateCustomer(AnonymousClass19.this.val$cu)) {
                        Ui.toast(AnonymousClass19.this.val$a, "Ya existe un cliente con ese nombre");
                        return;
                    }
                    AnonymousClass19.this.val$dialog.dismiss();
                    Ui.toast(AnonymousClass19.this.val$a, AnonymousClass19.this.val$isNew ? "Cliente creado" : "Cliente actualizado");
                    DebtsScreen.this.activity().refreshAll();
                }
            });
            Button button = this.val$dialog.getButton(-3);
            if (button != null) {
                button.setOnClickListener(new View.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.19.2
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        Ui.builder(AnonymousClass19.this.val$a).setTitle("Eliminar cliente").setMessage("Se eliminará \"" + AnonymousClass19.this.val$cu.name + "\". Solo es posible si no tiene deudas.").setPositiveButton("Eliminar", new DialogInterface.OnClickListener() { // from class: com.unicorniosoftware.uniinvent.DebtsScreen.19.2.1
                            @Override // android.content.DialogInterface.OnClickListener
                            public void onClick(DialogInterface dialogInterface2, int i) {
                                String strDeleteCustomer = Db.get(AnonymousClass19.this.val$a).deleteCustomer(AnonymousClass19.this.val$cu.id);
                                if (strDeleteCustomer != null) {
                                    Ui.toast(AnonymousClass19.this.val$a, "Error: el cliente tiene deudas, no se puede eliminar.");
                                    return;
                                }
                                AnonymousClass19.this.val$dialog.dismiss();
                                Ui.toast(AnonymousClass19.this.val$a, "Cliente eliminado");
                                DebtsScreen.this.activity().refreshAll();
                            }
                        }).setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null).show();
                    }
                });
            }
        }
    }

    private void field(LinearLayout linearLayout, String str, View view) {
        MainActivity mainActivityActivity = activity();
        View viewTv = Ui.tv(mainActivityActivity, str, 11.0f, Ui.DIM, false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(mainActivityActivity, 12.0f);
        linearLayout.addView(viewTv, layoutParams);
        linearLayout.addView(view, top(mainActivityActivity, 5));
    }

    private LinearLayout.LayoutParams weight(Activity activity, float f, int i, int i2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(FILTER_OPEN, -2, f);
        layoutParams.setMargins(Ui.dp(activity, i), FILTER_OPEN, Ui.dp(activity, i2), FILTER_OPEN);
        return layoutParams;
    }

    private LinearLayout.LayoutParams top(Activity activity, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = Ui.dp(activity, i);
        return layoutParams;
    }

    private LinearLayout.LayoutParams marginLeft(Activity activity, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = Ui.dp(activity, i);
        return layoutParams;
    }
}
