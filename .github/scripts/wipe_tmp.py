from pathlib import Path

IMG = Path("app/src/main/java/com/unicorniosoftware/uniinvent/ProductImages.java")
SET = Path("app/src/main/java/com/unicorniosoftware/uniinvent/SettingsScreen.java")
err = []


def rep(t, a, b, n):
    if t.count(a) != 1:
        err.append(n + " (" + str(t.count(a)) + ")")
        return t
    return t.replace(a, b, 1)


t = IMG.read_text(encoding="utf-8")
metodo = """    public static void clearAll(Context context) {
        File[] files = folder(context).listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isFile()) {
                file.delete();
            }
        }
    }

"""
ancla = "    public static File newCaptureFile(Context context) {"
if t.count(ancla) != 1:
    err.append("ancla newCaptureFile")
else:
    t = t.replace(ancla, metodo + ancla, 1)

s = SET.read_text(encoding="utf-8")
s = rep(s, "                Db.get(activity).clearAll();",
        "                Db.get(activity).clearAll();\n                ProductImages.clearAll(activity);", "clearAll")
s = rep(s, "Se eliminar\u00e1n todos los productos, ventas, clientes y deudas. Esta acci\u00f3n no se puede deshacer.",
        "Se eliminar\u00e1n todos los productos, ventas, clientes y deudas, y tambi\u00e9n las fotos de los productos. Esta acci\u00f3n no se puede deshacer.", "mensaje")

if err:
    print("ERROR en: " + ", ".join(err))
    raise SystemExit(1)
IMG.write_text(t, encoding="utf-8")
SET.write_text(s, encoding="utf-8")
print("Borrado de fotos agregado")
