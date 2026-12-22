from pathlib import Path
import re
import sys

p = Path("app/src/main/java/com/unicorniosoftware/uniinvent/SalesScreen.java")
s = p.read_text(encoding="utf-8")
changed = False

if "ReceiptPaper.isThermal(ctx)" not in s:
    pat = re.compile(r"(private String buildReceiptHtml\(android\.content\.Context ctx, Db\.SaleGroup saleGroup, String business, int layout\)\s*\{)")
    if not pat.search(s):
        print("ERROR: no se encontro buildReceiptHtml")
        sys.exit(1)
    repl = r"\1\n        if (ReceiptPaper.isThermal(ctx)) { return ReceiptPaper.buildThermalHtml(ctx, saleGroup, business, layout); }"
    s, n = pat.subn(repl, s, count=1)
    print("buildReceiptHtml parcheado:", n)
    changed = True

old = ".setMediaSize(android.print.PrintAttributes.MediaSize.ISO_A4)"
new = ".setMediaSize(ReceiptPaper.mediaSize(a, saleGroup))"
if old in s:
    count = s.count(old)
    s = s.replace(old, new)
    print("setMediaSize parcheado:", count)
    changed = True
elif new not in s:
    print("ERROR: no se encontro setMediaSize ISO_A4")
    sys.exit(1)

if changed:
    p.write_text(s, encoding="utf-8")
    print("SalesScreen.java actualizado")
else:
    print("Sin cambios: ya estaba parcheado")
