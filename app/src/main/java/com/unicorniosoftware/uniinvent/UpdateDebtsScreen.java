package com.unicorniosoftware.uniinvent;

import android.app.Activity;
import android.content.DialogInterface;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/** Deudas con filtro adicional para mostrar solo las deudas pagadas. */
public class UpdateDebtsScreen extends DebtsScreen {
    private static final int FILTER_PENDING = 0;
    private static final int FILTER_ALL = 1;
    private static final int FILTER_OVERDUE = 2;
    private static final int PAID_PAGE_SIZE = 10;
    private int paidPage = 0;
    private String paidKey = "";
    private boolean paidOnly = false;

    public UpdateDebtsScreen(Activity activity) {
        super(activity);
    }

    @Override
    public void refresh() {
        if (!this.paidOnly) {
            super.refresh();
            addPaidChip();
            return;
        }
        setBaseFilter(FILTER_PENDING);
        super.refresh();
        addPaidChip();
        final LinearLayout section = detachDebtSection();
        final EditText search = searchField();
        if (section != null) {
            renderPaid(section, search == null ? "" : search.getText().toString());
        }
        if (search != null) {
            search.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    renderPaid(section, s == null ? "" : s.toString());
                }
            });
        }
    }

    private void addPaidChip() {
        final Activity a = activity();
        LinearLayout chips = findChipsRow();
        if (chips == null) {
            return;
        }
        int existing = Math.min(chips.getChildCount(), 3);
        for (int i = 0; i < existing; i++) {
            View child = chips.getChildAt(i);
            if (!(child instanceof TextView)) {
                continue;
            }
            final int index = i;
            child.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    paidOnly = false;
                    if (index == 0) {
                        setBaseFilter(FILTER_PENDING);
                    } else if (index == 1) {
                        setBaseFilter(FILTER_OVERDUE);
                    } else {
                        setBaseFilter(FILTER_ALL);
                    }
                    refresh();
                }
            });
        }
        if (chips.getChildCount() < 4) {
            TextView paid = Ui.tv(a, "Pagadas", 12f, Ui.GREEN, true);
            Ui.iconText(paid, "\uf058", "Pagadas");
            paid.setPadding(Ui.dp(a, 16f), Ui.dp(a, 9f), Ui.dp(a, 16f), Ui.dp(a, 9f));
            paid.setBackground(Ui.ripple(a, Ui.CARD2, 20f, 587202559));
            paid.setClickable(true);
            paid.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    paidOnly = true;
                    refresh();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.leftMargin = Ui.dp(a, 8);
            chips.addView(paid, lp);
        }
        restyleChips();
    }

    private void restyleChips() {
        Activity a = activity();
        LinearLayout chips = findChipsRow();
        if (chips == null) {
            return;
        }
        int base = baseFilter();
        int count = Math.min(chips.getChildCount(), 4);
        for (int i = 0; i < count; i++) {
            View view = chips.getChildAt(i);
            if (!(view instanceof TextView)) {
                continue;
            }
            TextView chip = (TextView) view;
            boolean selected;
            int color;
            if (i == 0) {
                selected = !paidOnly && base == FILTER_PENDING;
                color = Ui.BLUE;
            } else if (i == 1) {
                selected = !paidOnly && base == FILTER_OVERDUE;
                color = Ui.RED;
            } else if (i == 2) {
                selected = !paidOnly && base == FILTER_ALL;
                color = Ui.BLUE;
            } else {
                selected = paidOnly;
                color = Ui.GREEN;
            }
            chip.setTextColor(selected ? -1 : color);
            chip.setBackground(selected
                    ? Ui.ripple(a, color, 20f, 0x33FFFFFF)
                    : Ui.ripple(a, Ui.CARD2, 20f, 587202559));
        }
    }

    private void renderPaid(LinearLayout section, String query) {
        if (section == null) {
            return;
        }
        section.removeAllViews();
        Activity a = activity();
        Db db = Db.get(a);
        List<Db.Debt> all = db.debts(false);
        String q = query == null ? "" : query.trim().toLowerCase();
        List<Db.Debt> filtered = new ArrayList<>();
        for (Db.Debt debt : all) {
            if (!debt.isPaid()) {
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
        LinearLayout row = Ui.row(a);
        row.addView(Ui.section(a, "Deudas pagadas"), new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(Ui.pill(a, String.valueOf(filtered.size()), Ui.DIM));
        section.addView(row, top(a, 16));
        if (filtered.isEmpty()) {
            LinearLayout card = Ui.card(a);
            card.addView(Ui.tv(a, "Sin deudas pagadas", 15f, Ui.DIM, true));
            card.addView(Ui.tv(a, "Ninguna deuda está pagada todavía.", 11f, Ui.DIM, false), top(a, 4));
            section.addView(card, top(a, 8));
            return;
        }
        String key = q;
        if (!key.equals(this.paidKey)) {
            this.paidKey = key;
            this.paidPage = 0;
        }
        int total = filtered.size();
        int totalPages = Math.max(1, (total + PAID_PAGE_SIZE - 1) / PAID_PAGE_SIZE);
        if (this.paidPage >= totalPages) {
            this.paidPage = totalPages - 1;
        }
        if (this.paidPage < 0) {
            this.paidPage = 0;
        }
        final LinearLayout paidSection = section;
        final String paidQuery = q;
        Ui.PageListener pageListener = new Ui.PageListener() {
            @Override
            public void onPageSelected(int newPage) {
                UpdateDebtsScreen.this.paidPage = newPage;
                UpdateDebtsScreen.this.renderPaid(paidSection, paidQuery);
            }
        };
        View topPager = Ui.pager(a, this.paidPage, total, PAID_PAGE_SIZE, pageListener);
        if (topPager != null) {
            section.addView(topPager, top(a, 8));
        }
        int start = this.paidPage * PAID_PAGE_SIZE;
        int end = Math.min(total, start + PAID_PAGE_SIZE);
        for (int i = start; i < end; i++) {
            section.addView(paidCard(filtered.get(i)), top(a, 8));
        }
        View bottomPager = Ui.pager(a, this.paidPage, total, PAID_PAGE_SIZE, pageListener);
        if (bottomPager != null) {
            section.addView(bottomPager, top(a, 10));
        }
    }

    private View paidCard(final Db.Debt debt) {
        Activity a = activity();
        LinearLayout col = Ui.column(a);
        col.setBackground(Ui.rippleOutline(a, Ui.CARD, Ui.HAIR, 14f, 352321535));
        col.setPadding(Ui.dp(a, 14f), Ui.dp(a, 12f), Ui.dp(a, 14f), Ui.dp(a, 12f));
        col.setClickable(true);
        LinearLayout row = Ui.row(a);
        LinearLayout left = Ui.column(a);
        left.addView(Ui.tv(a, debt.customerName, 15f, Ui.TEXT, true));
        String sub = "Registrada " + Ui.prettyShortDate(debt.date);
        if (debt.dueDate != null && debt.dueDate.length() > 0) {
            sub = sub + "  -  vence " + Ui.prettyShortDate(debt.dueDate);
        }
        left.addView(Ui.tv(a, sub, 10.5f, Ui.DIM, false), top(a, 3));
        row.addView(left, new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout right = Ui.column(a);
        right.setGravity(8388613);
        TextView amount = Ui.tv(a, Ui.money(a, debt.balance()), 18f, Ui.GREEN, true);
        amount.setGravity(8388613);
        right.addView(amount);
        right.addView(Ui.pill(a, "PAGADA", Ui.GREEN), top(a, 5));
        row.addView(right);
        col.addView(row);
        String total = "Total " + Ui.money(a, debt.amount) + "  -  abonado " + Ui.money(a, debt.paid);
        if (debt.groupId > 0) {
            total = total + "  -  venta fiada";
        }
        col.addView(Ui.tv(a, total, 10.5f, Ui.DIM, false), top(a, 7));
        if (debt.note != null && debt.note.trim().length() > 0) {
            TextView note = Ui.tv(a, debt.note, 11f, Ui.DIM, false);
            note.setSingleLine(true);
            note.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(note, top(a, 5));
        }
        col.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetail(debt.id);
            }
        });
        return col;
    }

    private void openDetail(long id) {
        try {
            Method method = DebtsScreen.class.getDeclaredMethod("debtDetail", long.class);
            method.setAccessible(true);
            method.invoke(this, id);
        } catch (Exception ignored) {
        }
    }

    private LinearLayout findChipsRow() {
        HorizontalScrollView scroll = findHorizontalScroll(this);
        if (scroll == null || scroll.getChildCount() == 0) {
            return null;
        }
        View child = scroll.getChildAt(0);
        return child instanceof LinearLayout ? (LinearLayout) child : null;
    }

    private HorizontalScrollView findHorizontalScroll(View view) {
        if (view instanceof HorizontalScrollView) {
            return (HorizontalScrollView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                HorizontalScrollView found = findHorizontalScroll(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private int baseFilter() {
        try {
            Field field = DebtsScreen.class.getDeclaredField("filter");
            field.setAccessible(true);
            return field.getInt(this);
        } catch (Exception e) {
            return FILTER_PENDING;
        }
    }

    private void setBaseFilter(int value) {
        try {
            Field field = DebtsScreen.class.getDeclaredField("filter");
            field.setAccessible(true);
            field.setInt(this, value);
        } catch (Exception ignored) {
        }
    }

    private EditText searchField() {
        try {
            Field field = DebtsScreen.class.getDeclaredField("debtSearch");
            field.setAccessible(true);
            return (EditText) field.get(this);
        } catch (Exception e) {
            return null;
        }
    }

    private LinearLayout detachDebtSection() {
        try {
            Field field = DebtsScreen.class.getDeclaredField("debtSection");
            field.setAccessible(true);
            LinearLayout section = (LinearLayout) field.get(this);
            field.set(this, null);
            return section;
        } catch (Exception e) {
            return null;
        }
    }

    private LinearLayout.LayoutParams top(Activity a, int dp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = Ui.dp(a, dp);
        return p;
    }
}
