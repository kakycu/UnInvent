import io
import sys

path = "app/src/main/java/com/unicorniosoftware/uniinvent/SalesScreen.java"
text = io.open(path, encoding="utf-8").read()
marker = '"email".equals(target) ? buildWhatsAppText(saleGroup)'
if marker in text:
    print("Parche ya aplicado")
    sys.exit(0)

lines = text.split("\n")
hits = 0
for i, line in enumerate(lines):
    if "String text = (customText != null" in line and "? customText :" in line:
        indent = line[:len(line) - len(line.lstrip())]
        lines[i] = (indent
            + 'String text = (customText != null && !customText.trim().isEmpty()) ? customText : ("email".equals(target) ? buildWhatsAppText(saleGroup) : (subject + "\\nTotal: " + Ui.money(a, saleGroup.total)));')
        hits += 1

if hits != 1:
    print("Lineas encontradas: " + str(hits))
    sys.exit(1)

io.open(path, "w", encoding="utf-8", newline="\n").write("\n".join(lines))
print("Parche aplicado")
