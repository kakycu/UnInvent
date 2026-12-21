import re
from pathlib import Path

APP = Path("app/src/main/java/com/unicorniosoftware/uniinvent/AppToast.java")
YML = Path(".github/workflows/android-build.yml")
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

y = YML.read_text(encoding="utf-8")
paso = r"""      - name: Crear seccion del control de cambios
        if: github.ref == 'refs/heads/main' && github.event_name == 'push'
        run: |
          set -e
          TAG="build-${{ github.run_number }}"
          git config user.name "github-actions[bot]"
          git config user.email "41898282+github-actions[bot]@users.noreply.github.com"
          git fetch origin main
          git fetch origin changelog:refs/remotes/origin/changelog || echo "La rama changelog no existe todavia."
          git show origin/main:CHANGELOG.md > "$RUNNER_TEMP/changelog_main.md"
          git log -1 --pretty=%s origin/main > "$RUNNER_TEMP/subject.txt"
          CL="$RUNNER_TEMP/changelog"
          rm -rf "$CL"
          if git rev-parse --verify --quiet refs/remotes/origin/changelog >/dev/null; then
            git worktree add --detach "$CL" origin/changelog
          else
            git worktree add --detach "$CL" origin/main
          fi
          cd "$CL"
          git checkout -B changelog
          LISTO=0
          for intento in 1 2 3; do
            python3 "$GITHUB_WORKSPACE/.github/scripts/changelog_section.py" \
              --tag "$TAG" \
              --subject-file "$RUNNER_TEMP/subject.txt" \
              --main-file "$RUNNER_TEMP/changelog_main.md" \
              --file CHANGELOG.md
            git add CHANGELOG.md
            if git diff --cached --quiet; then
              echo "La seccion $TAG ya existe."
              LISTO=1
              break
            fi
            git commit -q -m "docs: seccion $TAG en el control de cambios [skip ci]"
            if git push origin HEAD:changelog; then
              echo "Rama changelog actualizada con $TAG."
              LISTO=1
              break
            fi
            echo "Push rechazado, reintento $intento."
            git fetch origin changelog:refs/remotes/origin/changelog || true
            if ! git rebase origin/changelog; then
              git rebase --abort || true
              git reset --hard origin/changelog
            fi
            sleep 5
          done
          if [ "$LISTO" != "1" ]; then
            echo "ERROR: no se pudo publicar la seccion $TAG."
            exit 1
          fi
"""
pat = re.compile(r"      - name: Crear seccion del control de cambios\n.*?(?=      - name: Release on tag)", re.S)
if not pat.search(y):
    err.append("yml paso")
else:
    y = pat.sub(lambda m: paso, y, count=1)

if err:
    print("ERROR en: " + ", ".join(err))
    raise SystemExit(1)
APP.write_text(t, encoding="utf-8")
YML.write_text(y, encoding="utf-8")
print("Arreglos aplicados")
