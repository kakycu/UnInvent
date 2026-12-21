from pathlib import Path

APP = Path("app/src/main/java/com/unicorniosoftware/uniinvent/AppToast.java")
err = []


def rep(t, a, b, n):
    if t.count(a) != 1:
        err.append(n)
        return t
    return t.replace(a, b, 1)


t = APP.read_text(encoding="utf-8")
t = rep(t, "lp.gravity = Gravity.TOP | Gravity.START;", "lp.gravity = Gravity.CENTER;", "gravedad")
t = rep(t, "lp.x = screenWidth - width - dp(activity, 12.0f);", "lp.x = 0;", "x")
t = rep(t, "lp.y = dp(activity, 12.0f);", "lp.y = 0;", "y")
t = rep(t, "Toast.makeText(context, text, Toast.LENGTH_LONG).show();",
        "Toast r = Toast.makeText(context, text, Toast.LENGTH_LONG);\n                            r.setGravity(Gravity.CENTER, 0, 0);\n                            r.show();", "respaldo")

i = t.find("    private static void relayout(Context context) {")
if i < 0:
    err.append("relayout inicio")
else:
    j = t.find("\n    }\n", i)
    if j < 0:
        err.append("relayout fin")
    else:
        rel = """    private static void relayout(Context context) {
        int gap = dp(context, 12.0f);
        int total = 0;
        for (Entry entry : ACTIVE) {
            total += (entry.height > 0 ? entry.height : dp(context, 112.0f)) + gap;
        }
        if (!ACTIVE.isEmpty()) {
            total -= gap;
        }
        int y = -total / 2;
        for (Entry entry : ACTIVE) {
            int h = entry.height > 0 ? entry.height : dp(context, 112.0f);
            try {
                Window window = entry.dialog.getWindow();
                if (window != null) {
                    WindowManager.LayoutParams lp = window.getAttributes();
                    lp.y = y + (h / 2);
                    window.setAttributes(lp);
                }
            } catch (Exception ignored) {
            }
            y += h + gap;
        }
    }"""
        t = t[:i] + rel + t[j + 6:]

if err:
    print("ERROR en: " + ", ".join(err))
    raise SystemExit(1)
APP.write_text(t, encoding="utf-8")
print("Toasts al centro aplicados")
