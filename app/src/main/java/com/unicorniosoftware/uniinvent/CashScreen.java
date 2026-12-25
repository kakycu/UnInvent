package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.DialogInterface;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pestaña Caja: replica las opciones de la app de referencia.
 * Sub-pestañas «Caja» y «Gastos»; apertura con fondo inicial, ventas en efectivo del turno,
 * entradas y salidas de efectivo, arqueo y cierre, gastos del día, historial de cierres
 * y reporte de caja.
 */
public class CashScreen extends MainActivity.BaseScreen {
    private int subTab = 0; // 0 = Caja, 1 = Gastos
    private int pendingScrollY = -1;

    public CashScreen(Activity activity) {
        super(activity);
    }

    @Override
    public void refresh() {
        int restoreScroll = -1;
        if (isShown() && getChildCount() > 0 && getChildAt(0) instanceof ScrollView) {
            restoreScroll = ((ScrollView) getChildAt(0)).getScrollY();
        } else if (this.pendingScrollY >= 0) {
            restoreScroll = this.pendingScrollY;
        }
        this.pendingScrollY = -1;
        removeAllViews();
        final MainActivity a = activity();
        final Db db = Db.get(a);
        ScrollView scrollView = new ScrollView(a);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 2.0f), Ui.dp(a, 2.0f), Ui.dp(a, 2.0f), Ui.dp(a, 28.0f));

        TextView title = Ui.title(a, "Caja y contabilidad");
        Ui.iconText(title, "\uf788", "Caja y contabilidad");
        col.addView(title);
        col.addView(Ui.tv(a, "Abre la caja para vender, registra gastos y cierra el día con arqueo.", 12.0f, Ui.DIM, false), top(a, 2));

        LinearLayout tabsRow = Ui.row(a);
        TextView tabCaja = Ui.button(a, "Caja", subTab == 0, 44.0f);
        Ui.iconText(tabCaja, "\uf788", "Caja");
        tabCaja.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CashScreen.this.subTab = 0;
                CashScreen.this.pendingScrollY = 0;
                CashScreen.this.refresh();
            }
        });
        TextView tabGastos = Ui.button(a, "Gastos", subTab == 1, 44.0f);
        Ui.iconText(tabGastos, "\uf53d", "Gastos");
        tabGastos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CashScreen.this.subTab = 1;
                CashScreen.this.pendingScrollY = 0;
                CashScreen.this.refresh();
            }
        });
        LinearLayout.LayoutParams tabLp1 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        tabLp1.rightMargin = Ui.dp(a, 4.0f);
        LinearLayout.LayoutParams tabLp2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        tabLp2.leftMargin = Ui.dp(a, 4.0f);
        tabsRow.addView(tabCaja, tabLp1);
        tabsRow.addView(tabGastos, tabLp2);
        col.addView(tabsRow, top(a, 14));

        if (subTab == 0) {
            buildCajaPanel(a, db, col);
        } else {
            buildGastosPanel(a, db, col);
        }

        scrollView.addView(col);
        addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        final int target = restoreScroll;
        if (target > 0) {
            scrollView.post(new Runnable() {
                @Override
                public void run() {
                    scrollView.scrollTo(0, target);
                }
            });
        }
    }

    // ==================== PANEL CAJA ====================

    private void buildCajaPanel(final MainActivity a, final Db db, LinearLayout col) {
        final Db.CashSession open = db.openSession();
        LinearLayout estadoCard = Ui.card(a);
        if (open != null) {
            if (!Db.today().equals(open.date)) {
                TextView notice = Ui.tv(a, "Caja abierta de otro día (" + open.date + "). Ciérrala para abrir la caja de hoy.", 11.5f, Ui.AMBER, true);
                estadoCard.addView(notice);
                estadoCard.addView(Ui.tv(a, "", 2.0f, Ui.DIM, false));
            }
            String apertura = "Apertura: " + time12(open.openedAt) + "  ·  Fondo: " + ReportsCalc.money(db, open.openingAmount);
            estadoCard.addView(Ui.tv(a, apertura, 14.0f, Ui.TEXT, true));
            if (open.openedBy != null && !open.openedBy.trim().isEmpty()) {
                estadoCard.addView(Ui.tv(a, "Abierta por: " + open.openedBy.trim(), 11.5f, Ui.DIM, false), top(a, 3));
            }
            double cashSales = db.sessionCashSales(open.id);
            double movesIn = db.sessionMoves(open.id, "in");
            double movesOut = db.sessionMoves(open.id, "out");
            double cashExpenses = db.sessionCashExpenses(open.id, open.date);
            double expected = db.sessionExpected(open.id);
            estadoCard.addView(Ui.tv(a, "Ventas en efectivo del turno: " + ReportsCalc.money(db, cashSales), 12.5f, Ui.TEXT, false), top(a, 8));
            estadoCard.addView(Ui.tv(a, "Entradas/Salidas: +" + ReportsCalc.money(db, movesIn) + " / −" + ReportsCalc.money(db, movesOut), 12.5f, Ui.TEXT, false), top(a, 4));
            estadoCard.addView(Ui.tv(a, "Gastos del turno: " + ReportsCalc.money(db, cashExpenses), 12.5f, Ui.TEXT, false), top(a, 4));
            estadoCard.addView(Ui.tv(a, "Efectivo esperado en caja: " + ReportsCalc.money(db, expected), 17.0f, Ui.ACCENT, true), top(a, 8));

            estadoCard.addView(Ui.tv(a, "Efectivo contado", 11.0f, Ui.DIM, false), top(a, 12));
            final EditText contado = Ui.number(a, "0", "");
            contado.setContentDescription("campo_efectivo_contado");
            estadoCard.addView(contado, top(a, 5));

            final Db.CashSession sessionRef = open;
            final EditText contadoRef = contado;
            TextView closeBtn = Ui.button(a, "Arqueo y cierre", true, 48.0f);
            Ui.iconText(closeBtn, "\uf023", "Arqueo y cierre");
            closeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    confirmClose(a, db, sessionRef, contadoRef);
                }
            });
            estadoCard.addView(closeBtn, top(a, 10));

            TextView reportBtn = Ui.button(a, "Reporte de caja", false, 44.0f);
            Ui.iconText(reportBtn, "\uf201", "Reporte de caja");
            reportBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showSessionReport(a, db, sessionRef.id);
                }
            });
            estadoCard.addView(reportBtn, top(a, 8));

            // Cierre programado de caja.
            final android.content.SharedPreferences schedPrefs = a.getSharedPreferences("config", 0);
            estadoCard.addView(Ui.tv(a, "Cierre programado (HH:MM, vacío para desactivar)", 11.0f, Ui.DIM, false), top(a, 12));
            final EditText schedInput = Ui.input(a, "Ej: 20:00", schedPrefs.getString("cash_auto_close_time", ""));
            estadoCard.addView(schedInput, top(a, 5));
            TextView schedBtn = Ui.button(a, "Guardar horario", false, 40.0f);
            Ui.iconText(schedBtn, "\uf017", "Guardar horario");
            schedBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String t = schedInput.getText() == null ? "" : schedInput.getText().toString().trim();
                    if (!t.isEmpty() && !t.matches("\\d{1,2}:\\d{2}")) {
                        Ui.toast(a, "Horario inválido (HH:MM)");
                        return;
                    }
                    schedPrefs.edit().putString("cash_auto_close_time", t).apply();
                    Ui.toast(a, t.isEmpty() ? "Cierre programado desactivado" : "Cierre programado a las " + t);
                }
            });
            estadoCard.addView(schedBtn, top(a, 6));
        } else {
            estadoCard.addView(Ui.tv(a, "La caja está cerrada", 16.0f, Ui.TEXT, true));
            estadoCard.addView(Ui.tv(a, "Registra el fondo inicial para abrir la caja del día. Sin caja abierta no se pueden registrar ventas.", 11.5f, Ui.DIM, false), top(a, 4));
            // Resumen del último cierre del día, si existe.
            List<Db.CashSession> todayCloses = db.closedCashSessionsBetween(Db.today(), Db.today());
            if (todayCloses != null && !todayCloses.isEmpty()) {
                final Db.CashSession last = todayCloses.get(0);
                estadoCard.addView(Ui.tv(a, "Último cierre de hoy: " + time12(last.closedAt), 12.5f, Ui.TEXT, true), top(a, 10));
                estadoCard.addView(Ui.tv(a, "Esperado " + ReportsCalc.money(db, last.expectedAmount)
                        + " · Contado " + ReportsCalc.money(db, last.countedAmount)
                        + " · Dif. " + ReportsCalc.money(db, last.difference), 11.0f, Ui.DIM, false), top(a, 3));
                TextView viewBtn = Ui.button(a, "Ver reporte del cierre", false, 40.0f);
                Ui.iconText(viewBtn, "\uf201", "Ver reporte del cierre");
                viewBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showSessionReport(a, db, last.id);
                    }
                });
                estadoCard.addView(viewBtn, top(a, 8));
                TextView reopenBtn = Ui.button(a, "Reabrir caja", false, 40.0f);
                Ui.iconText(reopenBtn, "\uf09c", "Reabrir caja");
                reopenBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        UserStore.User user = UserStore.currentUser(a);
                        String userName = user != null && user.name != null ? user.name : "";
                        boolean ok = db.reopenCashSession(last.id, userName);
                        if (!ok) {
                            Ui.toast(a, "No se pudo reabrir la caja");
                            return;
                        }
                        Ui.toast(a, "Caja reabierta. Ya se puede vender.");
                        CashScreen.this.refresh();
                    }
                });
                estadoCard.addView(reopenBtn, top(a, 6));
            }
            estadoCard.addView(Ui.tv(a, "Fondo inicial", 11.0f, Ui.DIM, false), top(a, 12));
            final EditText fondo = Ui.number(a, "0", "0");
            fondo.setSelectAllOnFocus(true);
            fondo.setContentDescription("campo_fondo_inicial");
            estadoCard.addView(fondo, top(a, 5));
            TextView openBtn = Ui.button(a, "Abrir caja", true, 48.0f);
            Ui.iconText(openBtn, "\uf09c", "Abrir caja");
            openBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openCash(a, db, fondo);
                }
            });
            estadoCard.addView(openBtn, top(a, 10));
        }
        col.addView(estadoCard, top(a, 14));

        if (open != null) {
            LinearLayout movCard = Ui.card(a);
            movCard.addView(Ui.tv(a, "Movimientos del turno", 14.0f, Ui.TEXT, true));
            List<Db.CashMove> moves = db.cashMoves(open.id);
            if (moves.isEmpty()) {
                movCard.addView(Ui.tv(a, "Sin movimientos.", 12.0f, Ui.DIM, false), top(a, 6));
            } else {
                for (Db.CashMove m : moves) {
                    movCard.addView(moveRow(a, db, m), top(a, 6));
                }
            }
            LinearLayout movBtns = Ui.row(a);
            TextView inBtn = Ui.button(a, "+ Entrada", false, 42.0f);
            inBtn.setTextSize(2, 13.0f);
            inBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showMoveDialog(a, db, open, "in");
                }
            });
            TextView outBtn = Ui.button(a, "− Salida", false, 42.0f);
            Ui.iconText(outBtn, "\uf068", "Salida");
            outBtn.setTextSize(2, 13.0f);
            outBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showMoveDialog(a, db, open, "out");
                }
            });
            LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, -2, 1.0f);
            lp1.rightMargin = Ui.dp(a, 4.0f);
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
            lp2.leftMargin = Ui.dp(a, 4.0f);
            movBtns.addView(inBtn, lp1);
            movBtns.addView(outBtn, lp2);
            movCard.addView(movBtns, top(a, 10));
            col.addView(movCard, top(a, 10));
        }

        LinearLayout histCard = Ui.card(a);
        histCard.addView(Ui.tv(a, "Historial de cierres", 14.0f, Ui.TEXT, true));
        List<Db.CashSession> closes = db.closedCashSessions(10);
        if (closes.isEmpty()) {
            histCard.addView(Ui.tv(a, "Aún no hay cierres.", 12.0f, Ui.DIM, false), top(a, 6));
        } else {
            for (final Db.CashSession s : closes) {
                LinearLayout row = Ui.row(a);
                row.setBackground(Ui.ripple(a, 0, 10.0f, 587202559));
                row.setPadding(Ui.dp(a, 4.0f), Ui.dp(a, 8.0f), Ui.dp(a, 4.0f), Ui.dp(a, 8.0f));
                row.setClickable(true);
                LinearLayout info = Ui.column(a);
                info.addView(Ui.tv(a, dateTimePretty(s.closedAt), 13.0f, Ui.TEXT, true));
                String sub = "Esperado " + ReportsCalc.money(db, s.expectedAmount) + " · Contado " + ReportsCalc.money(db, s.countedAmount);
                if (s.closedBy != null && !s.closedBy.trim().isEmpty()) {
                    sub += " · " + s.closedBy.trim();
                }
                info.addView(Ui.tv(a, sub, 10.5f, Ui.DIM, false), top(a, 2));
                row.addView(info, new LinearLayout.LayoutParams(0, -2, 1.0f));
                int diffColor = Math.abs(s.difference) < 0.005d ? Ui.GREEN : Ui.RED;
                String diffText = (s.difference > 0 ? "+" : "") + ReportsCalc.money(db, s.difference);
                row.addView(Ui.tv(a, diffText, 13.0f, diffColor, true));
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showSessionReport(a, db, s.id);
                    }
                });
                histCard.addView(row, top(a, 4));
            }
        }
        col.addView(histCard, top(a, 10));
    }

    private View moveRow(MainActivity a, Db db, Db.CashMove m) {
        LinearLayout row = Ui.row(a);
        LinearLayout info = Ui.column(a);
        String concept = (m.concept == null || m.concept.trim().isEmpty())
                ? (m.isIn() ? "Entrada" : "Salida") : m.concept.trim();
        info.addView(Ui.tv(a, concept, 13.0f, Ui.TEXT, true));
        String sub = time12(m.createdAt);
        if (m.userName != null && !m.userName.trim().isEmpty()) {
            sub += " · " + m.userName.trim();
        }
        info.addView(Ui.tv(a, sub, 10.5f, Ui.DIM, false), top(a, 2));
        row.addView(info, new LinearLayout.LayoutParams(0, -2, 1.0f));
        String amount = (m.isIn() ? "+" : "−") + ReportsCalc.money(db, m.amount);
        row.addView(Ui.tv(a, amount, 13.0f, m.isIn() ? Ui.GREEN : Ui.RED, true));
        return row;
    }

    private void openCash(final MainActivity a, final Db db, EditText fondoInput) {
        String raw = fondoInput.getText() == null ? "" : fondoInput.getText().toString().trim();
        double amount = 0.0d;
        if (!raw.isEmpty()) {
            if (!raw.matches("-?\\d+([.,]\\d+)?")) {
                Ui.toast(a, "Fondo inicial inválido");
                return;
            }
            amount = Ui.parse(raw);
        }
        if (amount < 0.0d) {
            Ui.toast(a, "El fondo inicial no puede ser negativo");
            return;
        }
        UserStore.User user = UserStore.currentUser(a);
        String userName = user != null && user.name != null ? user.name : "";
        long id = db.openCashSession(amount, userName);
        if (id <= 0) {
            Db.CashSession existente = db.cashSessionForDateAny(Db.today());
            if (existente != null && !existente.isOpen()) {
                Ui.toast(a, "La caja de hoy ya fue cerrada. No se puede reabrir el mismo día.");
            } else {
                Ui.toast(a, "Ya hay una caja abierta. Ciérrala primero.");
            }
            refresh();
            return;
        }
        Ui.toast(a, "Caja abierta con fondo " + ReportsCalc.money(db, amount));
        refresh();
    }

    private void confirmClose(final MainActivity a, final Db db, final Db.CashSession session, EditText contadoInput) {
        String raw = contadoInput.getText() == null ? "" : contadoInput.getText().toString().trim();
        if (!raw.matches("-?\\d+([.,]\\d+)?")) {
            Ui.toast(a, "Escribe el efectivo contado");
            return;
        }
        final double counted = Ui.parse(raw);
        final double expected = db.sessionExpected(session.id);
        final double diff = Db.round2(counted - expected);
        String msg = "Cerrar caja.\nEsperado: " + ReportsCalc.money(db, expected)
                + "\nContado: " + ReportsCalc.money(db, counted)
                + "\nDiferencia: " + ReportsCalc.money(db, diff)
                + "\n\nAl cerrar la caja no se podrán registrar más ventas hasta abrirla de nuevo.\n¿Confirmar?";
        Ui.builder(a).setTitle("Cerrar caja").setMessage(msg)
                .setPositiveButton("Confirmar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        UserStore.User user = UserStore.currentUser(a);
                        String userName = user != null && user.name != null ? user.name : "";
                        boolean ok = db.closeCashSession(session.id, counted, userName, "");
                        if (!ok) {
                            Ui.toast(a, "No se pudo cerrar la caja");
                            return;
                        }
                        Ui.toast(a, "Caja cerrada. Diferencia: " + ReportsCalc.money(db, diff));
                        CashScreen.this.refresh();
                        showSessionReport(a, db, session.id);
                    }
                })
                .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null)
                .show();
    }

    private void showMoveDialog(final MainActivity a, final Db db, final Db.CashSession session, final String kind) {
        LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 18.0f), Ui.dp(a, 4.0f), Ui.dp(a, 18.0f), 0);
        final EditText concepto = Ui.input(a, "Ej: cambio, pago proveedor...", "");
        final EditText monto = Ui.number(a, "0", "");
        col.addView(Ui.tv(a, "Concepto", 11.0f, Ui.DIM, false));
        col.addView(concepto, top(a, 5));
        col.addView(Ui.tv(a, "Monto", 11.0f, Ui.DIM, false), top(a, 10));
        col.addView(monto, top(a, 5));
        final Modal dialog = Ui.builder(a)
                .setTitle("in".equals(kind) ? "Entrada de efectivo" : "Salida de efectivo")
                .setView(col)
                .setPositiveButton("Guardar", (DialogInterface.OnClickListener) null)
                .setNegativeButton("Cancelar", (DialogInterface.OnClickListener) null)
                .create();
        dialog.setOnShowListener(new DialogInterface.OnShowListener() {
            @Override
            public void onShow(DialogInterface d) {
                dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        double amount = Ui.parse(monto.getText().toString());
                        if (amount <= 0.0d) {
                            Ui.toast(a, "Monto inválido");
                            return;
                        }
                        String concept = concepto.getText().toString().trim();
                        if (concept.isEmpty()) {
                            concept = "in".equals(kind) ? "Entrada" : "Salida";
                        }
                        UserStore.User user = UserStore.currentUser(a);
                        String userName = user != null && user.name != null ? user.name : "";
                        db.addCashMove(session.id, kind, concept, amount, userName);
                        dialog.dismiss();
                        Ui.toast(a, "Movimiento guardado");
                        CashScreen.this.refresh();
                    }
                });
            }
        });
        dialog.show();
        Ui.decorateDialog(dialog);
    }

    // ==================== PANEL GASTOS ====================

    private void buildGastosPanel(final MainActivity a, final Db db, LinearLayout col) {
        LinearLayout formCard = Ui.card(a);
        formCard.addView(Ui.tv(a, "Registrar gasto", 15.0f, Ui.TEXT, true));
        final EditText concepto = Ui.input(a, "Ej: transporte, hielo, bolsas...", "");
        concepto.setContentDescription("campo_gasto_concepto");
        final EditText monto = Ui.number(a, "0", "");
        monto.setContentDescription("campo_gasto_monto");
        formCard.addView(Ui.tv(a, "Concepto", 11.0f, Ui.DIM, false), top(a, 10));
        formCard.addView(concepto, top(a, 5));
        formCard.addView(Ui.tv(a, "Monto", 11.0f, Ui.DIM, false), top(a, 10));
        formCard.addView(monto, top(a, 5));
        TextView saveBtn = Ui.button(a, "Guardar gasto", true, 48.0f);
        saveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = concepto.getText().toString().trim();
                double amount = Ui.parse(monto.getText().toString());
                if (text.isEmpty()) {
                    Ui.toast(a, "Escribe el concepto");
                    return;
                }
                if (amount <= 0.0d) {
                    Ui.toast(a, "Monto inválido");
                    return;
                }
                Db.CashSession open = db.openSessionForDate(Db.today());
                if (open == null) {
                    Ui.toast(a, "Abre la caja para registrar gastos");
                    return;
                }
                UserStore.User user = UserStore.currentUser(a);
                String userName = user != null && user.name != null ? user.name : "";
                long res = db.addExpense(open.id, text, amount, userName);
                if (res <= 0) {
                    Ui.toast(a, "No se pudo registrar el gasto");
                    return;
                }
                Ui.toast(a, "Gasto registrado");
                CashScreen.this.pendingScrollY = 0;
                CashScreen.this.refresh();
            }
        });
        formCard.addView(saveBtn, top(a, 12));
        col.addView(formCard, top(a, 14));

        LinearLayout listCard = Ui.card(a);
        listCard.addView(Ui.tv(a, "Gastos de hoy", 14.0f, Ui.TEXT, true));
        List<Db.CashExpense> expenses = db.expensesForDate(Db.today());
        if (expenses.isEmpty()) {
            listCard.addView(Ui.tv(a, "No hay gastos hoy.", 12.0f, Ui.DIM, false), top(a, 6));
        } else {
            double total = 0.0d;
            for (Db.CashExpense e : expenses) {
                total += e.amount;
            }
            listCard.addView(Ui.tv(a, "Total hoy: " + ReportsCalc.money(db, Db.round2(total)), 12.5f, Ui.TEXT, true), top(a, 6));
            for (Db.CashExpense e : expenses) {
                LinearLayout row = Ui.row(a);
                LinearLayout info = Ui.column(a);
                info.addView(Ui.tv(a, e.concept, 13.0f, Ui.TEXT, true));
                String sub = time12(e.createdAt);
                if (e.userName != null && !e.userName.trim().isEmpty()) {
                    sub += " · " + e.userName.trim();
                }
                info.addView(Ui.tv(a, sub, 10.5f, Ui.DIM, false), top(a, 2));
                row.addView(info, new LinearLayout.LayoutParams(0, -2, 1.0f));
                row.addView(Ui.tv(a, "−" + ReportsCalc.money(db, e.amount), 13.0f, Ui.RED, true));
                listCard.addView(row, top(a, 7));
            }
        }
        col.addView(listCard, top(a, 10));
    }

    // ==================== REPORTE DE CAJA ====================

    private void showSessionReport(final MainActivity a, final Db db, long sessionId) {
        Db.CashSession s = db.cashSession(sessionId);
        if (s == null) {
            return;
        }
        boolean open = s.isOpen();
        double cashSales = db.sessionCashSales(s.id);
        double movesIn = db.sessionMoves(s.id, "in");
        double movesOut = db.sessionMoves(s.id, "out");
        double expected = open ? db.sessionExpected(s.id) : s.expectedAmount;
        double cashExpenses = db.sessionCashExpenses(s.id, s.date);
        double[] totals = db.sessionSalesTotals(s.id);
        double salesAll = totals[1];
        double cost = totals[4];
        List<Db.CashExpense> allExpenses = db.expensesForDate(s.date);
        List<Db.CashExpense> sessionExpenses = new ArrayList<>();
        double expensesAll = 0.0d;
        for (Db.CashExpense e : allExpenses) {
            if (e.sessionId == s.id || (e.sessionId == 0L && s.date.equals(e.date))) {
                sessionExpenses.add(e);
                expensesAll += e.amount;
            }
        }
        expensesAll = Db.round2(expensesAll);
        double netSales = Db.round2(salesAll - s.openingAmount - expensesAll);

        LinearLayout col = Ui.column(a);
        col.setPadding(Ui.dp(a, 16.0f), Ui.dp(a, 6.0f), Ui.dp(a, 16.0f), Ui.dp(a, 6.0f));
        col.addView(Ui.tv(a, open ? "Caja abierta" : "Caja cerrada", 16.0f, open ? Ui.GREEN : Ui.TEXT, true));
        col.addView(Ui.tv(a, "Fecha: " + s.date, 12.5f, Ui.TEXT, false), top(a, 4));
        col.addView(Ui.tv(a, "Apertura: " + time12(s.openedAt), 12.5f, Ui.TEXT, false), top(a, 3));
        if (s.openedBy != null && !s.openedBy.trim().isEmpty()) {
            col.addView(Ui.tv(a, "Abierta por: " + s.openedBy.trim(), 12.5f, Ui.DIM, false), top(a, 3));
        }
        if (!open) {
            col.addView(Ui.tv(a, "Cierre: " + time12(s.closedAt), 12.5f, Ui.TEXT, false), top(a, 3));
            if (s.closedBy != null && !s.closedBy.trim().isEmpty()) {
                col.addView(Ui.tv(a, "Cerrada por: " + s.closedBy.trim(), 12.5f, Ui.DIM, false), top(a, 3));
            }
        }
        col.addView(Ui.section(a, "Resumen"), top(a, 14));
        col.addView(repLine(a, db, "Ventas del turno (" + (int) totals[0] + " ventas)", salesAll, false));
        col.addView(repLine(a, db, "Costo de lo vendido", cost, false));
        col.addView(repLine(a, db, "Ventas en efectivo", cashSales, false));
        Map<String, Double> pays = db.sessionPaymentStats(s.id);
        for (Map.Entry<String, Double> e : pays.entrySet()) {
            String key = e.getKey() == null ? "" : e.getKey().trim().toLowerCase(Locale.US);
            if (!key.equals("efectivo")) {
                col.addView(repLine(a, db, "  " + Db.paymentLabel(key), e.getValue() == null ? 0.0d : e.getValue().doubleValue(), false));
            }
        }
        col.addView(Ui.section(a, "Caja"), top(a, 12));
        col.addView(repLine(a, db, "Fondo inicial", s.openingAmount, false));
        col.addView(repLine(a, db, "Entradas de efectivo", movesIn, false));
        col.addView(repLine(a, db, "Salidas de efectivo", movesOut, false));
        col.addView(repLine(a, db, "Gastos (efectivo)", cashExpenses, false));
        col.addView(repLine(a, db, "Efectivo esperado en caja", expected, true));
        if (!open) {
            col.addView(repLine(a, db, "Efectivo contado", s.countedAmount, false));
            col.addView(repLine(a, db, "Diferencia", s.difference, Math.abs(s.difference) > 0.005d));
        }
        col.addView(repLine(a, db, "Ventas netas (ventas − fondo − gastos)", netSales, true));

        List<Db.CashMove> moves = db.cashMoves(s.id);
        if (!moves.isEmpty()) {
            col.addView(Ui.section(a, "Movimientos del turno"), top(a, 12));
            for (Db.CashMove m : moves) {
                String concept = (m.concept == null || m.concept.trim().isEmpty())
                        ? (m.isIn() ? "Entrada" : "Salida") : m.concept.trim();
                col.addView(repLine(a, db, (m.isIn() ? "+ " : "− ") + concept + " (" + time12(m.createdAt) + ")", m.amount, false));
            }
        }
        if (!sessionExpenses.isEmpty()) {
            col.addView(Ui.section(a, "Gastos del turno"), top(a, 12));
            for (Db.CashExpense e : sessionExpenses) {
                col.addView(repLine(a, db, e.concept + " (" + time12(e.createdAt) + ")", e.amount, false));
            }
        }
        if (s.notes != null && !s.notes.trim().isEmpty()) {
            col.addView(Ui.tv(a, "Notas: " + s.notes.trim(), 12.0f, Ui.DIM, false), top(a, 10));
        }
        ScrollView scroll = new ScrollView(a);
        scroll.addView(col);
        Ui.builder(a).setTitle("Reporte de caja").setView(scroll)
                .setPositiveButton("Cerrar", (DialogInterface.OnClickListener) null).show();
    }

    private View repLine(MainActivity a, Db db, String label, double value, boolean strong) {
        LinearLayout row = Ui.row(a);
        row.setPadding(0, Ui.dp(a, 3.0f), 0, Ui.dp(a, 3.0f));
        row.addView(Ui.tv(a, label, 12.5f, strong ? Ui.TEXT : Ui.DIM, strong), new LinearLayout.LayoutParams(0, -2, 1.0f));
        int color = Ui.TEXT;
        if (strong) {
            color = value < 0 ? Ui.RED : Ui.ACCENT;
        }
        row.addView(Ui.tv(a, ReportsCalc.money(db, value), 12.5f, color, true));
        return row;
    }

    // ==================== FECHAS ====================

    /** Convierte "yyyy-MM-dd HH:mm:ss" a "hh:mm a.m." (por ejemplo 08:25 a.m.). */
    public static String time12(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "—";
        }
        String text = value.trim();
        String[] patterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "HH:mm:ss", "HH:mm"};
        for (String p : patterns) {
            try {
                SimpleDateFormat in = new SimpleDateFormat(p, Locale.US);
                in.setLenient(false);
                Date d = in.parse(text);
                if (d != null) {
                    java.util.Calendar c = java.util.Calendar.getInstance();
                    c.setTime(d);
                    int hour = c.get(java.util.Calendar.HOUR_OF_DAY);
                    int min = c.get(java.util.Calendar.MINUTE);
                    int h12 = hour % 12;
                    if (h12 == 0) h12 = 12;
                    return String.format(Locale.US, "%02d:%02d %s", h12, min, hour < 12 ? "a.m." : "p.m.");
                }
            } catch (Exception ignored) {
            }
        }
        return text;
    }

    public static String dateTimePretty(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "—";
        }
        String text = value.trim();
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            in.setLenient(false);
            Date d = in.parse(text);
            if (d != null) {
                SimpleDateFormat out = new SimpleDateFormat("dd/MM/yyyy", Locale.US);
                return out.format(d) + " " + time12(text);
            }
        } catch (Exception ignored) {
        }
        return text;
    }

    private LinearLayout.LayoutParams top(Activity a, int dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Ui.dp(a, dp);
        return lp;
    }
}
