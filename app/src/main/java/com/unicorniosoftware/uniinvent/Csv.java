package com.unicorniosoftware.uniinvent;

import java.io.IOException;
import java.io.PushbackReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public final class Csv {
    private Csv() {
    }

    public static List<String[]> parse(Reader reader) throws IOException {
        PushbackReader pushbackReader = new PushbackReader(reader, 2);
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        StringBuilder sb = new StringBuilder();
        boolean z = true;
        boolean z2 = false;
        while (true) {
            int i = pushbackReader.read();
            if (i == -1) {
                break;
            }
            char c = (char) i;
            if (z) {
                if (c == 65279) {
                    z = false;
                } else {
                    z = false;
                }
            }
            if (z2) {
                if (c == '\"') {
                    int i2 = pushbackReader.read();
                    if (i2 == 34) {
                        sb.append('\"');
                    } else {
                        if (i2 != -1) {
                            pushbackReader.unread(i2);
                        }
                        z2 = false;
                    }
                } else {
                    sb.append(c);
                }
            } else if (c == '\"') {
                z2 = true;
            } else if (c == ',') {
                arrayList2.add(sb.toString());
                sb.setLength(0);
            } else if (c == '\n') {
                arrayList2.add(sb.toString());
                sb.setLength(0);
                addRow(arrayList, arrayList2);
                arrayList2 = new ArrayList();
            } else if (c == '\r') {
                int i3 = pushbackReader.read();
                if (i3 != 10 && i3 != -1) {
                    pushbackReader.unread(i3);
                }
                arrayList2.add(sb.toString());
                sb.setLength(0);
                addRow(arrayList, arrayList2);
                arrayList2 = new ArrayList();
            } else {
                sb.append(c);
            }
        }
        if (sb.length() > 0 || !arrayList2.isEmpty()) {
            arrayList2.add(sb.toString());
            addRow(arrayList, arrayList2);
        }
        return arrayList;
    }

    /* JADX WARN: Multi-variable type inference failed */
    private static void addRow(List<String[]> list, List<String> list2) {
        if (list2.size() == 1 && list2.get(0).trim().isEmpty()) {
            return;
        }
        list.add(list2.toArray(new String[list2.size()]));
    }
}
