#ifndef NOMINMAX
#define NOMINMAX
#endif
#include <windows.h>
#include <windowsx.h>
#include <commdlg.h>
#include <shellapi.h>
#include <dwmapi.h>
#include <gdiplus.h>
#include <string>
#include <cstdio>
#include <cwchar>
#include "gzip.h"

#ifndef DWMWA_WINDOW_CORNER_PREFERENCE
#define DWMWA_WINDOW_CORNER_PREFERENCE 33
#endif
#ifndef DWMWA_USE_IMMERSIVE_DARK_MODE
#define DWMWA_USE_IMMERSIVE_DARK_MODE 20
#endif

#define IDC_INPUT 101
#define IDC_OUTPUT 102
#define IDI_APPICON 1
#define EM_CUEBANNER 0x1501
#define WM_APP_PROGRESS (WM_APP + 1)
#define WM_APP_DONE (WM_APP + 2)
#define WM_APP_ENTER (WM_APP + 3)

enum { ALERT_NONE = 0, ALERT_SUCCESS = 1, ALERT_DANGER = 2, ALERT_WARNING = 3 };
enum { ST_IDLE = 0, ST_WORK = 1, ST_DONE = 2, ST_ERROR = 3 };
enum Glyph { GL_DOWNLOAD, GL_FOLDER, GL_CLOSE, GL_CHECK, GL_WARN, GL_ERROR };

static HINSTANCE g_inst = nullptr;
static HWND g_hwnd = nullptr;
static HWND g_editIn = nullptr;
static HWND g_editOut = nullptr;
static WNDPROC g_oldEditProc = nullptr;
static HBRUSH g_brEdit = nullptr;
static HFONT g_hfEdit = nullptr;
static int g_dpi = 96;
static float S = 1.0f;
static bool g_useRegion = false;

static Gdiplus::Font* g_fTitle = nullptr;
static Gdiplus::Font* g_fHero = nullptr;
static Gdiplus::Font* g_fHeroSub = nullptr;
static Gdiplus::Font* g_fLabel = nullptr;
static Gdiplus::Font* g_fBtn = nullptr;
static Gdiplus::Font* g_fMain = nullptr;
static Gdiplus::Font* g_fStatus = nullptr;
static Gdiplus::Font* g_fPct = nullptr;
static Gdiplus::Font* g_fHint = nullptr;
static Gdiplus::Font* g_fAlert = nullptr;
static Gdiplus::Font* g_fAlertSub = nullptr;

static bool g_busy = false;
static volatile bool g_cancelRequested = false;
static int g_status = ST_IDLE;
static volatile LONG g_pct = 0;
static int g_hover = 0;
static int g_pressed = 0;
static bool g_trackingMouse = false;
static bool g_alertVisible = false;
static bool g_aboutVisible = false;
static int g_alertType = ALERT_NONE;
static std::wstring g_alertTitle;
static std::wstring g_alertDetail;
static std::wstring g_autoOut;
static std::wstring g_jobIn;
static std::wstring g_jobOut;
static std::wstring g_jobErr;
static std::wstring g_previewText;
static ULONGLONG g_compressedSize = 0;
static bool g_jobOk = false;
static HANDLE g_thread = nullptr;

static RECT g_rClose, g_rInfo, g_rHero, g_rTileHero, g_rForm;
static RECT g_rLblIn, g_rEditIn, g_rBtnIn;
static RECT g_rLblOut, g_rEditOut, g_rBtnOut;
static RECT g_rProgLabel, g_rProgPct, g_rProgTrack;
static RECT g_rAlert, g_rBtnMain, g_rHint;

static inline Gdiplus::Color Col(int r, int g, int b, int a = 255) {
    return Gdiplus::Color((BYTE)a, (BYTE)r, (BYTE)g, (BYTE)b);
}
static inline Gdiplus::RectF RF(const RECT& r) {
    return Gdiplus::RectF((Gdiplus::REAL)r.left, (Gdiplus::REAL)r.top,
                          (Gdiplus::REAL)(r.right - r.left), (Gdiplus::REAL)(r.bottom - r.top));
}

static void DelFont(Gdiplus::Font*& f) {
    if (f) { delete f; f = nullptr; }
}

static Gdiplus::Font* MkFont(const wchar_t* face, float px) {
    return new Gdiplus::Font(face, px * S, Gdiplus::FontStyleRegular, Gdiplus::UnitPixel);
}

static void RebuildFonts() {
    S = g_dpi / 96.0f;
    DelFont(g_fTitle); DelFont(g_fHero); DelFont(g_fHeroSub); DelFont(g_fLabel);
    DelFont(g_fBtn); DelFont(g_fMain); DelFont(g_fStatus); DelFont(g_fPct);
    DelFont(g_fHint); DelFont(g_fAlert); DelFont(g_fAlertSub);
    g_fTitle = MkFont(L"Segoe UI Semibold", 15);
    g_fHero = MkFont(L"Segoe UI Semibold", 19);
    g_fHeroSub = MkFont(L"Segoe UI", 12);
    g_fLabel = MkFont(L"Segoe UI Semibold", 12);
    g_fBtn = MkFont(L"Segoe UI Semibold", 13);
    g_fMain = MkFont(L"Segoe UI Semibold", 15);
    g_fStatus = MkFont(L"Segoe UI", 12);
    g_fPct = MkFont(L"Segoe UI Semibold", 12);
    g_fHint = MkFont(L"Segoe UI", 11);
    g_fAlert = MkFont(L"Segoe UI Semibold", 13);
    g_fAlertSub = MkFont(L"Segoe UI", 11.5f);
    if (g_hfEdit) DeleteObject(g_hfEdit);
    g_hfEdit = CreateFontW(-(int)(14 * S + 0.5f), 0, 0, 0, FW_NORMAL, FALSE, FALSE, FALSE,
                           DEFAULT_CHARSET, OUT_DEFAULT_PRECIS, CLIP_DEFAULT_PRECIS,
                           CLEARTYPE_QUALITY, DEFAULT_PITCH | FF_DONTCARE, L"Segoe UI");
    if (g_editIn) SendMessageW(g_editIn, WM_SETFONT, (WPARAM)g_hfEdit, TRUE);
    if (g_editOut) SendMessageW(g_editOut, WM_SETFONT, (WPARAM)g_hfEdit, TRUE);
}

static void AddRound(Gdiplus::GraphicsPath& p, const Gdiplus::RectF& r, float rad) {
    float mx = (r.Width < r.Height) ? r.Width / 2.0f : r.Height / 2.0f;
    if (rad > mx) rad = mx;
    if (rad <= 0.01f) { p.AddRectangle(r); return; }
    float d = rad * 2.0f;
    p.AddArc(r.X, r.Y, d, d, 180, 90);
    p.AddArc(r.X + r.Width - d, r.Y, d, d, 270, 90);
    p.AddArc(r.X + r.Width - d, r.Y + r.Height - d, d, d, 0, 90);
    p.AddArc(r.X, r.Y + r.Height - d, d, d, 90, 90);
    p.CloseFigure();
}

static void FillRound(Gdiplus::Graphics& g, const Gdiplus::RectF& r, float rad, const Gdiplus::Brush& b) {
    Gdiplus::GraphicsPath p;
    AddRound(p, r, rad);
    g.FillPath(&b, &p);
}

static void StrokeRound(Gdiplus::Graphics& g, const Gdiplus::RectF& r, float rad, const Gdiplus::Color& c, float width) {
    Gdiplus::GraphicsPath p;
    Gdiplus::RectF rr(r.X + 0.5f, r.Y + 0.5f, r.Width - 1.0f, r.Height - 1.0f);
    AddRound(p, rr, rad);
    Gdiplus::Pen pen(c, width);
    g.DrawPath(&pen, &p);
}

static void TextIn(Gdiplus::Graphics& g, const std::wstring& s, Gdiplus::Font& f, const Gdiplus::Color& c, const RECT& r, int align, bool vcenter) {
    if (s.empty()) return;
    Gdiplus::StringFormat sf(Gdiplus::StringFormat::GenericTypographic());
    sf.SetAlignment(align == 0 ? Gdiplus::StringAlignmentNear : (align == 1 ? Gdiplus::StringAlignmentCenter : Gdiplus::StringAlignmentFar));
    sf.SetLineAlignment(vcenter ? Gdiplus::StringAlignmentCenter : Gdiplus::StringAlignmentNear);
    sf.SetTrimming(Gdiplus::StringTrimmingEllipsisCharacter);
    Gdiplus::RectF rf((Gdiplus::REAL)r.left, (Gdiplus::REAL)r.top, (Gdiplus::REAL)(r.right - r.left), (Gdiplus::REAL)(r.bottom - r.top));
    Gdiplus::SolidBrush br(c);
    g.DrawString(s.c_str(), (INT)s.size(), &f, rf, &sf, &br);
}

static float TextW(Gdiplus::Graphics& g, const std::wstring& s, Gdiplus::Font& f) {
    Gdiplus::StringFormat sf(Gdiplus::StringFormat::GenericTypographic());
    Gdiplus::RectF rf(0, 0, 2000, 100);
    g.MeasureString(s.c_str(), (INT)s.size(), &f, Gdiplus::PointF(0, 0), &sf, &rf);
    return rf.Width;
}

static void DrawGlyph(Gdiplus::Graphics& g, Glyph gl, const Gdiplus::RectF& b, const Gdiplus::Color& c, float stroke) {
    Gdiplus::Pen pen(c, stroke);
    pen.SetStartCap(Gdiplus::LineCapRound);
    pen.SetEndCap(Gdiplus::LineCapRound);
    pen.SetLineJoin(Gdiplus::LineJoinRound);
    float x = b.X, y = b.Y, w = b.Width, h = b.Height;
    auto P = [&](float u, float v) { return Gdiplus::PointF(x + u * w, y + v * h); };
    switch (gl) {
    case GL_DOWNLOAD:
        g.DrawLine(&pen, P(0.50f, 0.12f), P(0.50f, 0.62f));
        g.DrawLine(&pen, P(0.30f, 0.44f), P(0.50f, 0.64f));
        g.DrawLine(&pen, P(0.70f, 0.44f), P(0.50f, 0.64f));
        g.DrawLine(&pen, P(0.16f, 0.68f), P(0.16f, 0.86f));
        g.DrawLine(&pen, P(0.16f, 0.86f), P(0.84f, 0.86f));
        g.DrawLine(&pen, P(0.84f, 0.86f), P(0.84f, 0.68f));
        break;
    case GL_FOLDER: {
        Gdiplus::GraphicsPath p;
        p.AddLine(P(0.12f, 0.82f), P(0.12f, 0.24f));
        p.AddLine(P(0.12f, 0.24f), P(0.40f, 0.24f));
        p.AddLine(P(0.40f, 0.24f), P(0.50f, 0.38f));
        p.AddLine(P(0.50f, 0.38f), P(0.88f, 0.38f));
        p.AddLine(P(0.88f, 0.38f), P(0.88f, 0.82f));
        p.AddLine(P(0.88f, 0.82f), P(0.12f, 0.82f));
        g.DrawPath(&pen, &p);
        break;
    }
    case GL_CLOSE:
        g.DrawLine(&pen, P(0.20f, 0.20f), P(0.80f, 0.80f));
        g.DrawLine(&pen, P(0.80f, 0.20f), P(0.20f, 0.80f));
        break;
    case GL_CHECK: {
        float r = w * 0.36f;
        Gdiplus::PointF ctr(x + w * 0.5f, y + h * 0.5f);
        g.DrawEllipse(&pen, ctr.X - r, ctr.Y - r, r * 2, r * 2);
        g.DrawLine(&pen, P(0.31f, 0.52f), P(0.44f, 0.65f));
        g.DrawLine(&pen, P(0.44f, 0.65f), P(0.70f, 0.36f));
        break;
    }
    case GL_WARN: {
        Gdiplus::GraphicsPath p;
        p.AddLine(P(0.50f, 0.10f), P(0.94f, 0.86f));
        p.AddLine(P(0.94f, 0.86f), P(0.06f, 0.86f));
        p.CloseFigure();
        g.DrawPath(&pen, &p);
        g.DrawLine(&pen, P(0.50f, 0.36f), P(0.50f, 0.60f));
        Gdiplus::SolidBrush br(c);
        g.FillEllipse(&br, x + 0.5f * w - stroke * 0.55f, y + 0.74f * h - stroke * 0.55f, stroke * 1.1f, stroke * 1.1f);
        break;
    }
    case GL_ERROR: {
        float r = w * 0.36f;
        Gdiplus::PointF ctr(x + w * 0.5f, y + h * 0.5f);
        g.DrawEllipse(&pen, ctr.X - r, ctr.Y - r, r * 2, r * 2);
        g.DrawLine(&pen, P(0.36f, 0.36f), P(0.64f, 0.64f));
        g.DrawLine(&pen, P(0.64f, 0.36f), P(0.36f, 0.64f));
        break;
    }
    }
}

static void Layout(bool center) {
    S = g_dpi / 96.0f;
    int W = (int)(640 * S);
    int margin = (int)(22 * S);
    int cw = W - 2 * margin;
    int titleH = (int)(54 * S);
    g_rClose.left = W - margin - (int)(38 * S);
    g_rClose.top = (int)(8 * S);
    g_rClose.right = W - margin;
    g_rClose.bottom = g_rClose.top + (int)(38 * S);
    g_rInfo.left = g_rClose.left - (int)(38 * S);
    g_rInfo.top = (int)(8 * S);
    g_rInfo.right = g_rClose.left;
    g_rInfo.bottom = g_rInfo.top + (int)(38 * S);

    int y = titleH + (int)(16 * S);
    g_rHero.left = margin; g_rHero.top = y; g_rHero.right = margin + cw; g_rHero.bottom = y + (int)(92 * S);
    int tileSz = (int)(52 * S);
    g_rTileHero.left = g_rHero.left + (int)(18 * S);
    g_rTileHero.top = g_rHero.top + (g_rHero.bottom - g_rHero.top - tileSz) / 2;
    g_rTileHero.right = g_rTileHero.left + tileSz;
    g_rTileHero.bottom = g_rTileHero.top + tileSz;

    y = g_rHero.bottom + (int)(14 * S);
    int formTop = y;
    int pad = (int)(18 * S);
    int ix = margin + pad;
    int iw = cw - 2 * pad;
    int lblH = (int)(18 * S);
    int gapLbl = (int)(8 * S);
    int hIn = (int)(42 * S);
    int gapRow = (int)(8 * S);
    int btnW = (int)(118 * S);

    g_rLblIn.left = ix; g_rLblIn.top = formTop + pad; g_rLblIn.right = ix + iw; g_rLblIn.bottom = g_rLblIn.top + lblH;
    int row1 = g_rLblIn.bottom + gapLbl;
    g_rEditIn.left = ix; g_rEditIn.top = row1; g_rEditIn.right = ix + iw - btnW - gapRow; g_rEditIn.bottom = row1 + hIn;
    g_rBtnIn.left = g_rEditIn.right + gapRow; g_rBtnIn.top = row1; g_rBtnIn.right = ix + iw; g_rBtnIn.bottom = row1 + hIn;

    int y2 = g_rEditIn.bottom + (int)(14 * S);
    g_rLblOut.left = ix; g_rLblOut.top = y2; g_rLblOut.right = ix + iw; g_rLblOut.bottom = y2 + lblH;
    int row2 = g_rLblOut.bottom + gapLbl;
    g_rEditOut.left = ix; g_rEditOut.top = row2; g_rEditOut.right = ix + iw - btnW - gapRow; g_rEditOut.bottom = row2 + hIn;
    g_rBtnOut.left = g_rEditOut.right + gapRow; g_rBtnOut.top = row2; g_rBtnOut.right = ix + iw; g_rBtnOut.bottom = row2 + hIn;

    int sy = g_rEditOut.bottom + (int)(16 * S);
    g_rProgLabel.left = ix; g_rProgLabel.top = sy; g_rProgLabel.right = ix + iw - (int)(64 * S); g_rProgLabel.bottom = sy + lblH;
    g_rProgPct.left = ix + iw - (int)(64 * S); g_rProgPct.top = sy; g_rProgPct.right = ix + iw; g_rProgPct.bottom = sy + lblH;
    int ty = g_rProgLabel.bottom + gapLbl;
    g_rProgTrack.left = ix; g_rProgTrack.top = ty; g_rProgTrack.right = ix + iw; g_rProgTrack.bottom = ty + (int)(10 * S);

    g_rForm.left = margin; g_rForm.top = formTop; g_rForm.right = margin + cw; g_rForm.bottom = g_rProgTrack.bottom + pad;
    y = g_rForm.bottom;
    if (g_alertVisible) {
        y += (int)(14 * S);
        g_rAlert.left = margin; g_rAlert.top = y; g_rAlert.right = margin + cw; g_rAlert.bottom = y + (int)(58 * S);
        y = g_rAlert.bottom;
    }
    y += (int)(16 * S);
    g_rBtnMain.left = margin; g_rBtnMain.top = y; g_rBtnMain.right = margin + cw; g_rBtnMain.bottom = y + (int)(48 * S);
    y = g_rBtnMain.bottom + (int)(10 * S);
    g_rHint.left = margin; g_rHint.top = y; g_rHint.right = margin + cw; g_rHint.bottom = y + (int)(18 * S);
    int H = g_rHint.bottom + (int)(18 * S);
    if (g_status == ST_DONE && !g_previewText.empty()) H += (int)(130 * S);

    int ex = (int)(12 * S);
    int eh = (int)(22 * S);
    if (g_editIn) MoveWindow(g_editIn, g_rEditIn.left + ex, g_rEditIn.top + (hIn - eh) / 2, (g_rEditIn.right - g_rEditIn.left) - 2 * ex, eh, TRUE);
    if (g_editOut) MoveWindow(g_editOut, g_rEditOut.left + ex, g_rEditOut.top + (hIn - eh) / 2, (g_rEditOut.right - g_rEditOut.left) - 2 * ex, eh, TRUE);

    RECT wr; GetWindowRect(g_hwnd, &wr);
    int curW = wr.right - wr.left, curH = wr.bottom - wr.top;
    if (center || curW != W || curH != H) {
        int x, yy;
        if (center) {
            RECT wa; SystemParametersInfoW(SPI_GETWORKAREA, 0, &wa, 0);
            x = wa.left + ((wa.right - wa.left) - W) / 2;
            yy = wa.top + ((wa.bottom - wa.top) - H) / 2;
            if (yy < wa.top) yy = wa.top;
        } else { x = wr.left; yy = wr.top; }
        SetWindowPos(g_hwnd, nullptr, x, yy, W, H, SWP_NOZORDER | SWP_NOACTIVATE);
    }
    if (g_useRegion) {
        HRGN rgn = CreateRoundRectRgn(0, 0, W + 1, H + 1, (int)(32 * S), (int)(32 * S));
        SetWindowRgn(g_hwnd, rgn, TRUE);
    }
}

static std::wstring GetEditText(HWND h) {
    int len = GetWindowTextLengthW(h);
    if (len <= 0) return L"";
    std::wstring s((size_t)len + 1, L'\0');
    GetWindowTextW(h, &s[0], len + 1);
    s.resize((size_t)len);
    return s;
}

static std::wstring TrimWs(const std::wstring& s) {
    size_t a = 0, b = s.size();
    while (a < b && (s[a] == L' ' || s[a] == L'\t' || s[a] == L'\r' || s[a] == L'\n' || s[a] == L'"')) a++;
    while (b > a && (s[b - 1] == L' ' || s[b - 1] == L'\t' || s[b - 1] == L'\r' || s[b - 1] == L'\n' || s[b - 1] == L'"')) b--;
    return s.substr(a, b - a);
}

static std::wstring FileNameOf(const std::wstring& p) {
    size_t i = p.find_last_of(L"\\/");
    return (i == std::wstring::npos) ? p : p.substr(i + 1);
}

static std::wstring FormatSize(ULONGLONG b) {
    wchar_t buf[64];
    if (b >= 1024ULL * 1024ULL) {
        unsigned long long tenths = (unsigned long long)((b * 10ULL + 524288ULL) / 1048576ULL);
        swprintf_s(buf, L"%llu,%llu MB", tenths / 10ULL, tenths % 10ULL);
    } else if (b >= 1024ULL) {
        swprintf_s(buf, L"%llu KB", (unsigned long long)((b + 512ULL) / 1024ULL));
    } else {
        swprintf_s(buf, L"%llu bytes", (unsigned long long)b);
    }
    return buf;
}

static std::wstring SuggestOutput(const std::wstring& in) {
    std::wstring s = in;
    if (s.size() > 3 && _wcsicmp(s.c_str() + s.size() - 3, L".gz") == 0) s = s.substr(0, s.size() - 3);
    if (s.size() < 5 || _wcsicmp(s.c_str() + s.size() - 5, L".json") != 0) s += L".json";
    return s;
}

static void HideAlert() {
    if (!g_alertVisible) return;
    g_alertVisible = false;
    g_alertType = ALERT_NONE;
    g_alertTitle.clear();
    g_alertDetail.clear();
    Layout(false);
    InvalidateRect(g_hwnd, nullptr, FALSE);
}

static void ShowAlert(int type, const std::wstring& title, const std::wstring& detail) {
    g_alertType = type;
    g_alertVisible = true;
    g_alertTitle = title;
    g_alertDetail = detail;
    Layout(false);
    InvalidateRect(g_hwnd, nullptr, FALSE);
}

static int HitTestClient(int x, int y) {
    if (g_busy) return 0;
    if (g_aboutVisible) return 0;
    POINT pt = { x, y };
    if (PtInRect(&g_rClose, pt)) return 1;
    if (PtInRect(&g_rInfo, pt)) return 5;
    if (PtInRect(&g_rBtnIn, pt)) return 2;
    if (PtInRect(&g_rBtnOut, pt)) return 3;
    if (PtInRect(&g_rBtnMain, pt)) return 4;
    return 0;
}

static void SetInputFile(const std::wstring& path) {
    if (g_busy) return;
    SetWindowTextW(g_editIn, path.c_str());
    std::wstring sug = SuggestOutput(path);
    std::wstring cur = GetEditText(g_editOut);
    if (cur.empty() || g_autoOut == cur) {
        SetWindowTextW(g_editOut, sug.c_str());
        g_autoOut = sug;
    }
    g_status = ST_IDLE;
    g_pct = 0;
    HideAlert();
    InvalidateRect(g_hwnd, nullptr, FALSE);
}

static void BrowseInput() {
    if (g_busy) return;
    wchar_t file[MAX_PATH * 4];
    file[0] = 0;
    OPENFILENAMEW ofn;
    ZeroMemory(&ofn, sizeof(ofn));
    ofn.lStructSize = sizeof(ofn);
    ofn.hwndOwner = g_hwnd;
    ofn.lpstrFilter = L"Salvas comprimidas (*.json.gz; *.gz)\0*.json.gz;*.gz\0Todos los archivos (*.*)\0*.*\0";
    ofn.lpstrFile = file;
    ofn.nMaxFile = MAX_PATH * 4;
    ofn.lpstrTitle = L"Seleccionar archivo comprimido";
    ofn.Flags = OFN_FILEMUSTEXIST | OFN_PATHMUSTEXIST | OFN_NOCHANGEDIR;
    if (GetOpenFileNameW(&ofn)) SetInputFile(file);
}

static void BrowseOutput() {
    if (g_busy) return;
    wchar_t file[MAX_PATH * 4];
    file[0] = 0;
    std::wstring cur = TrimWs(GetEditText(g_editOut));
    if (!cur.empty()) wcsncpy_s(file, cur.c_str(), _TRUNCATE);
    OPENFILENAMEW ofn;
    ZeroMemory(&ofn, sizeof(ofn));
    ofn.lStructSize = sizeof(ofn);
    ofn.hwndOwner = g_hwnd;
    ofn.lpstrFilter = L"JSON (*.json)\0*.json\0Todos los archivos (*.*)\0*.*\0";
    ofn.lpstrFile = file;
    ofn.nMaxFile = MAX_PATH * 4;
    ofn.lpstrTitle = L"Guardar descomprimido como";
    ofn.lpstrDefExt = L"json";
    ofn.Flags = OFN_OVERWRITEPROMPT | OFN_PATHMUSTEXIST | OFN_NOCHANGEDIR;
    if (GetSaveFileNameW(&ofn)) {
        SetWindowTextW(g_editOut, file);
        g_autoOut.clear();
        g_status = ST_IDLE;
        g_pct = 0;
        HideAlert();
        InvalidateRect(g_hwnd, nullptr, FALSE);
    }
}

static void ProgressCb(int pct, void*) {
    if (pct < 0) pct = 0;
    if (pct > 99) pct = 99;
    LONG old = InterlockedExchange(&g_pct, pct);
    if (old != pct) PostMessageW(g_hwnd, WM_APP_PROGRESS, 0, 0);
}

static DWORD WINAPI WorkerProc(LPVOID) {
    std::wstring err;
    bool ok = GzipDecompress(g_jobIn, g_jobOut, err, ProgressCb, nullptr, &g_cancelRequested);
    g_jobErr = err;
    g_jobOk = ok;
    if (ok) InterlockedExchange(&g_pct, 100);
    PostMessageW(g_hwnd, WM_APP_DONE, 0, 0);
    return 0;
}

static void StartDecompress() {
    if (g_busy) return;
    std::wstring in = TrimWs(GetEditText(g_editIn));
    std::wstring out = TrimWs(GetEditText(g_editOut));
    if (in.empty()) {
        ShowAlert(ALERT_WARNING, L"Selecciona el archivo comprimido.", L"Elige un archivo .json.gz o arrástralo a la ventana.");
        return;
    }
    if (GetFileAttributesW(in.c_str()) == INVALID_FILE_ATTRIBUTES) {
        ShowAlert(ALERT_DANGER, L"El archivo comprimido no existe.", L"Revisa la ruta e inténtalo de nuevo.");
        return;
    }
    if (out.empty()) {
        ShowAlert(ALERT_WARNING, L"Indica donde guardar el JSON.", L"Usa el botón Examinar para elegir la salida.");
        return;
    }
    if (_wcsicmp(in.c_str(), out.c_str()) == 0) {
        ShowAlert(ALERT_DANGER, L"La salida debe ser distinta del archivo comprimido.", L"");
        return;
    }
    g_busy = true;
    g_cancelRequested = false;
    g_status = ST_WORK;
    g_previewText.clear();
    g_pct = 0;
    g_alertVisible = false;
    g_alertType = ALERT_NONE;
    g_alertTitle.clear();
    g_alertDetail.clear();
    g_pressed = 0;
    g_hover = 0;
    g_jobIn = in;
    g_jobOut = out;
    WIN32_FILE_ATTRIBUTE_DATA fadIn;
    if (GetFileAttributesExW(in.c_str(), GetFileExInfoStandard, &fadIn)) {
        g_compressedSize = ((ULONGLONG)fadIn.nFileSizeHigh << 32) | fadIn.nFileSizeLow;
    }
    EnableWindow(g_editIn, FALSE);
    EnableWindow(g_editOut, FALSE);
    Layout(false);
    InvalidateRect(g_hwnd, nullptr, FALSE);
    if (g_thread) { CloseHandle(g_thread); g_thread = nullptr; }
    g_thread = CreateThread(nullptr, 0, WorkerProc, nullptr, 0, nullptr);
    if (!g_thread) {
        g_busy = false;
        g_status = ST_ERROR;
        EnableWindow(g_editIn, TRUE);
        EnableWindow(g_editOut, TRUE);
        ShowAlert(ALERT_DANGER, L"No se pudo iniciar la descompresion.", L"");
    }
}

static void DoClick(int id) {
    if (id == 1) PostMessageW(g_hwnd, WM_CLOSE, 0, 0);
    else if (id == 5) { g_aboutVisible = true; if (g_editIn) ShowWindow(g_editIn, SW_HIDE); if (g_editOut) ShowWindow(g_editOut, SW_HIDE); InvalidateRect(g_hwnd, nullptr, FALSE); }
    else if (id == 2) BrowseInput();
    else if (id == 3) BrowseOutput();
    else if (id == 4) { if (g_busy) { g_cancelRequested = true; } else { StartDecompress(); } }
}

static void PaintAll(HWND hwnd) {
    PAINTSTRUCT ps;
    HDC hdc = BeginPaint(hwnd, &ps);
    RECT rc; GetClientRect(hwnd, &rc);
    int w = rc.right, h = rc.bottom;
    if (w <= 0 || h <= 0) { EndPaint(hwnd, &ps); return; }
    HDC mem = CreateCompatibleDC(hdc);
    HBITMAP bmp = CreateCompatibleBitmap(hdc, w, h);
    HGDIOBJ oldBmp = SelectObject(mem, bmp);
    {
        using namespace Gdiplus;
        Graphics g(mem);
        g.SetSmoothingMode(SmoothingModeAntiAlias);
        g.SetTextRenderingHint(TextRenderingHintClearTypeGridFit);
        g.SetPixelOffsetMode(PixelOffsetModeHighQuality);

        SolidBrush bg(Col(16, 20, 26));
        g.FillRectangle(&bg, 0, 0, w, h);

        // Title bar background (differentiated)
        SolidBrush tbBg(Col(22, 27, 34));
        g.FillRectangle(&tbBg, 0, 0, w, (int)(54 * S));

        const Color cText = Col(230, 237, 243);
        const Color cMuted = Col(139, 148, 158);
        const Color cBorder = Col(45, 51, 59);
        const Color cSurface = Col(22, 27, 34);
        const Color cInputBg = Col(11, 15, 21);

        {
            int ts = (int)(30 * S);
            RectF tile((REAL)(int)(22 * S), (REAL)(int)(12 * S), (REAL)ts, (REAL)ts);
            LinearGradientBrush lb(PointF(tile.X, tile.Y), PointF(tile.X + tile.Width, tile.Y + tile.Height), Col(59, 130, 246), Col(11, 94, 215));
            FillRound(g, tile, 8 * S, lb);
            float gs = 16 * S;
            DrawGlyph(g, GL_DOWNLOAD, RectF(tile.X + (ts - gs) / 2, tile.Y + (ts - gs) / 2, gs, gs), Col(255, 255, 255), 2.0f * S);
            RECT rt = { (int)(22 * S) + ts + (int)(12 * S), 0, w - (int)(90 * S), (int)(54 * S) };
            TextIn(g, L"Descomprimir salvas UnInvent", *g_fTitle, cText, rt, 0, true);
        }

        {
            bool hv = (g_hover == 1), pr = hv && (g_pressed == 1);
            if (hv || pr) FillRound(g, RF(g_rClose), 9 * S, SolidBrush(pr ? Col(165, 38, 50) : Col(220, 53, 69)));
            Color cc = (hv || pr) ? Col(255, 255, 255) : Col(160, 170, 182);
            float cs = 14 * S;
            float cx = (g_rClose.left + g_rClose.right) / 2.0f - cs / 2.0f;
            float cy = (g_rClose.top + g_rClose.bottom) / 2.0f - cs / 2.0f;
            DrawGlyph(g, GL_CLOSE, RectF(cx, cy, cs, cs), cc, 2.2f * S);
        }

        // Info button
        {
            bool hv = (g_hover == 5) && !g_busy;
            bool pr = hv && (g_pressed == 5);
            if (hv || pr) {
                Color fill = pr ? Col(48, 54, 61) : Col(58, 64, 72);
                FillRound(g, RF(g_rInfo), 9 * S, SolidBrush(fill));
            }
            Color ic = (hv || pr) ? Col(230, 237, 243) : Col(160, 170, 182);
            RECT ir = { g_rInfo.left, g_rInfo.top, g_rInfo.right, g_rInfo.bottom };
            TextIn(g, L"i", *g_fTitle, ic, ir, 1, true);
        }

        FillRound(g, RF(g_rHero), 14 * S, SolidBrush(cSurface));
        StrokeRound(g, RF(g_rHero), 14 * S, cBorder, 1.0f * S);
        {
            LinearGradientBrush lb(PointF((REAL)g_rTileHero.left, (REAL)g_rTileHero.top), PointF((REAL)g_rTileHero.right, (REAL)g_rTileHero.bottom), Col(13, 110, 253), Col(11, 94, 215));
            FillRound(g, RF(g_rTileHero), 14 * S, lb);
            float gs = 24 * S;
            float gx = (g_rTileHero.left + g_rTileHero.right) / 2.0f - gs / 2.0f;
            float gy = (g_rTileHero.top + g_rTileHero.bottom) / 2.0f - gs / 2.0f;
            DrawGlyph(g, GL_DOWNLOAD, RectF(gx, gy, gs, gs), Col(255, 255, 255), 2.4f * S);
            int tx = g_rTileHero.right + (int)(16 * S);
            RECT rt = { tx, g_rHero.top + (int)(17 * S), g_rHero.right - (int)(16 * S), g_rHero.top + (int)(46 * S) };
            RECT rs = { tx, g_rHero.top + (int)(46 * S), g_rHero.right - (int)(16 * S), g_rHero.top + (int)(72 * S) };
            TextIn(g, L"Descomprime tus respaldos", *g_fHero, cText, rt, 0, true);
            TextIn(g, L"Convierte un archivo .json.gz de UnInvent en un JSON legible.", *g_fHeroSub, cMuted, rs, 0, true);
        }

        FillRound(g, RF(g_rForm), 14 * S, SolidBrush(cSurface));
        StrokeRound(g, RF(g_rForm), 14 * S, cBorder, 1.0f * S);

        TextIn(g, L"Archivo comprimido", *g_fLabel, Col(173, 181, 189), g_rLblIn, 0, true);
        TextIn(g, L"Guardar como", *g_fLabel, Col(173, 181, 189), g_rLblOut, 0, true);

        {
            bool f1 = (GetFocus() == g_editIn) && !g_busy;
            Color bc1 = f1 ? Col(59, 130, 246) : (g_busy ? Col(34, 40, 48) : cBorder);
            FillRound(g, RF(g_rEditIn), 10 * S, SolidBrush(cInputBg));
            StrokeRound(g, RF(g_rEditIn), 10 * S, bc1, (f1 ? 1.6f : 1.0f) * S);
            bool f2 = (GetFocus() == g_editOut) && !g_busy;
            Color bc2 = f2 ? Col(59, 130, 246) : (g_busy ? Col(34, 40, 48) : cBorder);
            FillRound(g, RF(g_rEditOut), 10 * S, SolidBrush(cInputBg));
            StrokeRound(g, RF(g_rEditOut), 10 * S, bc2, (f2 ? 1.6f : 1.0f) * S);
        }

        auto OutlineBtn = [&](const RECT& r, int id, const wchar_t* text) {
            bool hover = (g_hover == id) && !g_busy;
            bool press = hover && (g_pressed == id);
            Color fill = press ? Col(27, 32, 39) : (hover ? Col(38, 45, 55) : Col(33, 38, 45));
            Color bord = hover ? Col(72, 80, 90) : Col(48, 54, 61);
            FillRound(g, RF(r), 10 * S, SolidBrush(fill));
            StrokeRound(g, RF(r), 10 * S, bord, 1.0f * S);
            Color tc = g_busy ? Col(110, 118, 129) : cText;
            Color ic = g_busy ? Col(90, 98, 108) : Col(158, 168, 179);
            float gs = 16 * S;
            std::wstring ts(text);
            float tw = TextW(g, ts, *g_fBtn);
            float total = gs + 8 * S + tw;
            float x0 = (r.left + r.right) / 2.0f - total / 2.0f;
            float cy = (r.top + r.bottom) / 2.0f;
            DrawGlyph(g, GL_FOLDER, RectF(x0, cy - gs / 2.0f, gs, gs), ic, 1.8f * S);
            RECT tr = { (int)(x0 + gs + 8 * S), r.top, r.right, r.bottom };
            TextIn(g, ts, *g_fBtn, tc, tr, 0, true);
        };
        OutlineBtn(g_rBtnIn, 2, L"Examinar");
        OutlineBtn(g_rBtnOut, 3, L"Examinar");

        {
            const wchar_t* stText;
            Color stCol;
            switch (g_status) {
            case ST_WORK: stText = L"Descomprimiendo…"; stCol = Col(110, 168, 254); break;
            case ST_DONE: stText = L"Completado"; stCol = Col(117, 183, 152); break;
            case ST_ERROR: stText = L"No se pudo descomprimir"; stCol = Col(234, 134, 143); break;
            default: stText = L"Listo para descomprimir"; stCol = cMuted; break;
            }
            TextIn(g, stText, *g_fStatus, stCol, g_rProgLabel, 0, true);
            int pct = (int)g_pct;
            wchar_t buf[32];
            swprintf_s(buf, L"%d %%", pct);
            Color pc = (g_status == ST_DONE) ? Col(117, 183, 152) : (g_status == ST_IDLE ? cMuted : cText);
            TextIn(g, buf, *g_fPct, pc, g_rProgPct, 2, true);
            FillRound(g, RF(g_rProgTrack), 5 * S, SolidBrush(Col(33, 38, 45)));
            if (pct > 0) {
                RECT tr = g_rProgTrack;
                int fullW = tr.right - tr.left;
                if (pct > 100) pct = 100;
                int fw = (int)(fullW * (pct / 100.0f));
                int minW = (int)(10 * S);
                if (fw < minW) fw = minW;
                if (fw > fullW) fw = fullW;
                RectF fr((REAL)tr.left, (REAL)tr.top, (REAL)fw, (REAL)(tr.bottom - tr.top));
                Color c1, c2;
                if (g_status == ST_DONE) { c1 = Col(25, 135, 84); c2 = Col(32, 201, 151); }
                else if (g_status == ST_ERROR) { c1 = Col(220, 53, 69); c2 = Col(253, 126, 20); }
                else { c1 = Col(13, 110, 253); c2 = Col(13, 202, 240); }
                LinearGradientBrush lb(PointF(fr.X, fr.Y), PointF(fr.X + fr.Width, fr.Y), c1, c2);
                FillRound(g, fr, (tr.bottom - tr.top) / 2.0f, lb);
            }
        }

        if (g_alertVisible) {
            Color bgc, bdc, txc, dtc, icc;
            Glyph gl = GL_WARN;
            if (g_alertType == ALERT_SUCCESS) {
                bgc = Col(14, 42, 31); bdc = Col(25, 135, 84); txc = Col(117, 183, 152); dtc = Col(150, 200, 170); icc = Col(63, 185, 125); gl = GL_CHECK;
            } else if (g_alertType == ALERT_DANGER) {
                bgc = Col(44, 11, 14); bdc = Col(132, 32, 41); txc = Col(234, 134, 143); dtc = Col(190, 120, 128); icc = Col(234, 134, 143); gl = GL_ERROR;
            } else {
                bgc = Col(51, 39, 1); bdc = Col(102, 77, 3); txc = Col(255, 218, 106); dtc = Col(215, 185, 110); icc = Col(255, 193, 7); gl = GL_WARN;
            }
            FillRound(g, RF(g_rAlert), 10 * S, SolidBrush(bgc));
            StrokeRound(g, RF(g_rAlert), 10 * S, bdc, 1.0f * S);
            float gs = 20 * S;
            float gx = g_rAlert.left + 16 * S;
            float gy = (g_rAlert.top + g_rAlert.bottom) / 2.0f - gs / 2.0f;
            DrawGlyph(g, gl, RectF(gx, gy, gs, gs), icc, 2.0f * S);
            int tx = (int)(gx + gs + 12 * S);
            if (g_alertDetail.empty()) {
                RECT r1 = { tx, g_rAlert.top, g_rAlert.right - (int)(14 * S), g_rAlert.bottom };
                TextIn(g, g_alertTitle, *g_fAlert, txc, r1, 0, true);
            } else {
                RECT r1 = { tx, g_rAlert.top + (int)(8 * S), g_rAlert.right - (int)(14 * S), g_rAlert.top + (int)(29 * S) };
                RECT r2 = { tx, g_rAlert.top + (int)(28 * S), g_rAlert.right - (int)(14 * S), g_rAlert.top + (int)(49 * S) };
                TextIn(g, g_alertTitle, *g_fAlert, txc, r1, 0, true);
                TextIn(g, g_alertDetail, *g_fAlertSub, dtc, r2, 0, true);
            }
        }

        {
            bool hv = (g_hover == 4) && !g_busy;
            bool pr = hv && (g_pressed == 4);
            Color c1, c2;
            if (g_busy) { c1 = Col(30, 58, 110); c2 = Col(24, 48, 92); }
            else if (pr) { c1 = Col(11, 86, 200); c2 = Col(9, 72, 165); }
            else if (hv) { c1 = Col(59, 130, 246); c2 = Col(37, 99, 235); }
            else { c1 = Col(13, 110, 253); c2 = Col(11, 94, 215); }
            LinearGradientBrush lb(PointF((REAL)g_rBtnMain.left, (REAL)g_rBtnMain.top), PointF((REAL)g_rBtnMain.right, (REAL)g_rBtnMain.bottom), c1, c2);
            FillRound(g, RF(g_rBtnMain), 10 * S, lb);
            std::wstring bt = g_cancelRequested ? L"Cancelando…" : (g_busy ? L"Cancelar" : L"Descomprimir");
            Color tc = g_busy ? Col(170, 190, 220) : Col(255, 255, 255);
            float gs = 18 * S;
            float tw = TextW(g, bt, *g_fMain);
            float total = gs + 10 * S + tw;
            float x0 = (g_rBtnMain.left + g_rBtnMain.right) / 2.0f - total / 2.0f;
            float cy = (g_rBtnMain.top + g_rBtnMain.bottom) / 2.0f - gs / 2.0f;
            DrawGlyph(g, GL_DOWNLOAD, RectF(x0, cy, gs, gs), tc, 2.2f * S);
            RECT tr = { (int)(x0 + gs + 10 * S), g_rBtnMain.top, g_rBtnMain.right, g_rBtnMain.bottom };
            TextIn(g, bt, *g_fMain, tc, tr, 0, true);
        }
        TextIn(g, L"Consejo: también puedes arrastrar y soltar el archivo .gz en esta ventana.", *g_fHint, Col(110, 118, 129), g_rHint, 1, true);

        // JSON preview
        if (g_status == ST_DONE && !g_previewText.empty()) {
            int mg = (int)(22 * S);
            int cw2 = w - 2 * mg;
            int py = g_rHint.bottom + (int)(10 * S);
            int ph = (int)(120 * S);
            RECT pr = { mg, py, mg + cw2, py + ph };
            FillRound(g, RF(pr), 8 * S, SolidBrush(Col(22, 27, 34)));
            StrokeRound(g, RF(pr), 8 * S, Col(45, 51, 59), 1.0f * S);
            RECT tr = { mg + (int)(10 * S), py + (int)(6 * S), mg + cw2 - (int)(10 * S), py + ph - (int)(6 * S) };
            std::wstring preview = g_previewText;
            if (preview.size() > 300) preview = preview.substr(0, 300) + L"…";
            TextIn(g, preview, *g_fHint, Col(139, 148, 158), tr, 0, false);
        }

    // About modal (exact replica of main window)
    if (g_aboutVisible) {
        // Full window background (same as main)
        SolidBrush bg(Col(16, 20, 26));
        g.FillRectangle(&bg, 0, 0, w, h);
        // Title bar background (differentiated)
        SolidBrush tb(Col(22, 27, 34));
        g.FillRectangle(&tb, 0, 0, w, (int)(54 * S));
        // Title bar tile (same as main)
        int ts = (int)(30 * S);
        LinearGradientBrush lb(PointF(22 * S, 12 * S), PointF(22 * S + ts, 12 * S + ts), Col(59, 130, 246), Col(11, 94, 215));
        FillRound(g, RectF(22 * S, 12 * S, (REAL)ts, (REAL)ts), 8 * S, lb);
        int gs = (int)(16 * S);
        DrawGlyph(g, GL_DOWNLOAD, RectF(22 * S + (ts - gs) / 2.0f, 12 * S + (ts - gs) / 2.0f, (REAL)gs, (REAL)gs), Col(255, 255, 255), 2.0f * S);
        // Title text
        RECT ttr = { (int)(22 * S + ts + 12 * S), 0, (int)(22 * S + ts + 12 * S + 470 * S), (int)(54 * S) };
        TextIn(g, L"Acerca de", *g_fTitle, Col(230, 237, 243), ttr, 0, true);
        // Close button (same style as main)
        int cx = (int)(580 * S), cy = (int)(8 * S);
        int cw = (int)(38 * S), ch = (int)(38 * S);
        FillRound(g, RectF((REAL)cx, (REAL)cy, (REAL)cw, (REAL)ch), 9 * S, SolidBrush(Col(33, 38, 45)));
        float cs = 14 * S;
        float ccx = cx + cw / 2.0f - cs / 2.0f;
        float ccy = cy + ch / 2.0f - cs / 2.0f;
        DrawGlyph(g, GL_CLOSE, RectF(ccx, ccy, cs, cs), Col(160, 170, 182), 2.2f * S);
        // Info button (same style as main)
        int ix = (int)(542 * S), iyb = (int)(8 * S);
        RECT ir = { ix, iyb, ix + (int)(38 * S), iyb + (int)(38 * S) };
        TextIn(g, L"i", *g_fTitle, Col(160, 170, 182), ir, 1, true);
        // Content area: About info
        int contentX = (int)(22 * S);
        int contentY = (int)(70 * S);
        int contentW = (int)(596 * S);
        int contentH = h - (int)(90 * S);
        FillRound(g, RectF((REAL)contentX, (REAL)contentY, (REAL)contentW, (REAL)contentH), 14 * S, SolidBrush(Col(22, 27, 34)));
        StrokeRound(g, RectF((REAL)contentX, (REAL)contentY, (REAL)contentW, (REAL)contentH), 14 * S, Col(45, 51, 59), 1.0f * S);
        int iy = (int)(100 * S);
        int lineH = (int)(34 * S);
        RECT r1 = { (int)(40 * S), iy, (int)(40 * S) + (int)(560 * S), iy + (int)(24 * S) };
        TextIn(g, L"Autor: Franklin Ramos Lamadrid - Kaky", *g_fStatus, Col(230, 237, 243), r1, 0, true);
        iy += lineH;
        RECT r2 = { (int)(40 * S), iy, (int)(40 * S) + (int)(560 * S), iy + (int)(24 * S) };
        TextIn(g, L"Versión 1.0.1", *g_fStatus, Col(230, 237, 243), r2, 0, true);
        iy += lineH;
        RECT r3 = { (int)(40 * S), iy, (int)(40 * S) + (int)(560 * S), iy + (int)(24 * S) };
        TextIn(g, L"Copyright © 2026 Unicornio Software®", *g_fStatus, Col(230, 237, 243), r3, 0, true);
        iy += lineH;
        RECT r4 = { (int)(40 * S), iy, (int)(40 * S) + (int)(560 * S), iy + (int)(24 * S) };
        TextIn(g, L"All Rights Reserved", *g_fStatus, Col(139, 148, 158), r4, 0, true);
        iy += (int)(44 * S);
        RECT r5 = { (int)(40 * S), iy, (int)(40 * S) + (int)(560 * S), iy + (int)(40 * S) };
        TextIn(g, L"Descomprime archivos .json.gz de UnInvent y los convierte en JSON legible.", *g_fHint, Col(139, 148, 158), r5, 0, true);
    }
    }  // close Gdiplus namespace block
    BitBlt(hdc, 0, 0, w, h, mem, 0, 0, SRCCOPY);
    SelectObject(mem, oldBmp);
    DeleteObject(bmp);
    DeleteDC(mem);
    EndPaint(hwnd, &ps);
}

static LRESULT CALLBACK EditProc(HWND h, UINT msg, WPARAM w, LPARAM l) {
    if (msg == WM_KEYDOWN) {
        if (w == VK_RETURN) { PostMessageW(g_hwnd, WM_APP_ENTER, 0, 0); return 0; }
        if (w == VK_ESCAPE) { PostMessageW(g_hwnd, WM_CLOSE, 0, 0); return 0; }
        if (w == VK_TAB) { HWND next = (h == g_editIn) ? g_editOut : g_editIn; SetFocus(next); return 0; }
        if (w == 'A' && (GetKeyState(VK_CONTROL) & 0x8000)) { SendMessageW(h, EM_SETSEL, 0, -1); return 0; }
    }
    return CallWindowProcW(g_oldEditProc, h, msg, w, l);
}

static LRESULT CALLBACK WndProc(HWND hwnd, UINT msg, WPARAM wParam, LPARAM lParam) {
    switch (msg) {
    case WM_CREATE: {
        g_hwnd = hwnd;
        g_dpi = GetDpiForSystem();
        g_brEdit = CreateSolidBrush(RGB(11, 15, 21));
        RebuildFonts();
        g_editIn = CreateWindowExW(0, L"EDIT", L"", WS_CHILD | WS_VISIBLE | WS_TABSTOP | ES_AUTOHSCROLL, 0, 0, 10, 10, hwnd, (HMENU)(INT_PTR)IDC_INPUT, g_inst, nullptr);
        g_editOut = CreateWindowExW(0, L"EDIT", L"", WS_CHILD | WS_VISIBLE | WS_TABSTOP | ES_AUTOHSCROLL, 0, 0, 10, 10, hwnd, (HMENU)(INT_PTR)IDC_OUTPUT, g_inst, nullptr);
        SendMessageW(g_editIn, WM_SETFONT, (WPARAM)g_hfEdit, TRUE);
        SendMessageW(g_editOut, WM_SETFONT, (WPARAM)g_hfEdit, TRUE);
        SendMessageW(g_editIn, EM_CUEBANNER, TRUE, (LPARAM)L"Selecciona o arrastra un archivo .gz");
        SendMessageW(g_editOut, EM_CUEBANNER, TRUE, (LPARAM)L"Se sugiere automáticamente");
        g_oldEditProc = (WNDPROC)SetWindowLongPtrW(g_editIn, GWLP_WNDPROC, (LONG_PTR)EditProc);
        SetWindowLongPtrW(g_editOut, GWLP_WNDPROC, (LONG_PTR)EditProc);
        {
            int pref = 2;
            if (FAILED(DwmSetWindowAttribute(hwnd, DWMWA_WINDOW_CORNER_PREFERENCE, &pref, sizeof(pref)))) g_useRegion = true;
            BOOL dark = TRUE;
            DwmSetWindowAttribute(hwnd, DWMWA_USE_IMMERSIVE_DARK_MODE, &dark, sizeof(dark));
        }
        DragAcceptFiles(hwnd, TRUE);
        Layout(true);
        return 0;
    }
    case WM_ERASEBKGND: return 1;
    case WM_PAINT: PaintAll(hwnd); return 0;
    case WM_SIZE: InvalidateRect(hwnd, nullptr, FALSE); return 0;
    case WM_CTLCOLOREDIT:
    case WM_CTLCOLORSTATIC: {
        HDC dc = (HDC)wParam;
        HWND ctl = (HWND)lParam;
        SetBkColor(dc, RGB(11, 15, 21));
        if (ctl && (GetWindowLongW(ctl, GWL_STYLE) & WS_DISABLED)) SetTextColor(dc, RGB(120, 130, 142));
        else SetTextColor(dc, RGB(230, 237, 243));
        return (LRESULT)g_brEdit;
    }
    case WM_NCHITTEST: {
        POINT pt = { GET_X_LPARAM(lParam), GET_Y_LPARAM(lParam) };
        ScreenToClient(hwnd, &pt);
        if (g_aboutVisible) return HTCLIENT;
        if (pt.y >= 0 && pt.y < (int)(54 * S) && !PtInRect(&g_rClose, pt) && !PtInRect(&g_rInfo, pt)) return HTCAPTION;
        return HTCLIENT;
    }
    case WM_MOUSEMOVE: {
        int x = GET_X_LPARAM(lParam), y = GET_Y_LPARAM(lParam);
        if (!g_trackingMouse) {
            TRACKMOUSEEVENT tme;
            tme.cbSize = sizeof(tme); tme.dwFlags = TME_LEAVE; tme.hwndTrack = hwnd; tme.dwHoverTime = 0;
            TrackMouseEvent(&tme);
            g_trackingMouse = true;
        }
        int h = HitTestClient(x, y);
        if (h != g_hover) { g_hover = h; InvalidateRect(hwnd, nullptr, FALSE); }
        return 0;
    }
    case WM_MOUSELEAVE:
        g_trackingMouse = false;
        g_hover = 0;
        InvalidateRect(hwnd, nullptr, FALSE);
        return 0;
    case WM_SETCURSOR:
        if (LOWORD(lParam) == HTCLIENT) {
            POINT pt; GetCursorPos(&pt); ScreenToClient(hwnd, &pt);
            if (HitTestClient(pt.x, pt.y) != 0) { SetCursor(LoadCursorW(nullptr, IDC_HAND)); return TRUE; }
        }
        break;
    case WM_LBUTTONDOWN: {
        if (g_aboutVisible) { g_aboutVisible = false; if (g_editIn) ShowWindow(g_editIn, SW_SHOW); if (g_editOut) ShowWindow(g_editOut, SW_SHOW); InvalidateRect(hwnd, nullptr, FALSE); return 0; }
        int x = GET_X_LPARAM(lParam), y = GET_Y_LPARAM(lParam);
        POINT pt = { x, y };
        int h = HitTestClient(x, y);
        if (h != 0) { g_pressed = h; SetCapture(hwnd); InvalidateRect(hwnd, nullptr, FALSE); }
        else if (PtInRect(&g_rEditIn, pt)) SetFocus(g_editIn);
        else if (PtInRect(&g_rEditOut, pt)) SetFocus(g_editOut);
        return 0;
    }
    case WM_LBUTTONUP: {
        int x = GET_X_LPARAM(lParam), y = GET_Y_LPARAM(lParam);
        int was = g_pressed;
        int h = HitTestClient(x, y);
        g_pressed = 0;
        if (was != 0) { ReleaseCapture(); InvalidateRect(hwnd, nullptr, FALSE); }
        if (was != 0 && h == was) DoClick(was);
        return 0;
    }
    case WM_COMMAND: {
        int code = HIWORD(wParam);
        if (code == EN_SETFOCUS || code == EN_KILLFOCUS) { InvalidateRect(hwnd, nullptr, FALSE); }
        return 0;
    }
    case WM_DROPFILES: {
        HDROP hd = (HDROP)wParam;
        wchar_t file[MAX_PATH * 4];
        if (DragQueryFileW(hd, 0, file, MAX_PATH * 4) > 0) SetInputFile(file);
        DragFinish(hd);
        return 0;
    }
    case WM_KEYDOWN:
        if (g_aboutVisible) { if (wParam == VK_ESCAPE) { g_aboutVisible = false; if (g_editIn) ShowWindow(g_editIn, SW_SHOW); if (g_editOut) ShowWindow(g_editOut, SW_SHOW); InvalidateRect(hwnd, nullptr, FALSE); } return 0; }
        if (wParam == VK_RETURN) { PostMessageW(hwnd, WM_APP_ENTER, 0, 0); return 0; }
        if (wParam == VK_ESCAPE) { PostMessageW(hwnd, WM_CLOSE, 0, 0); return 0; }
        break;
    case WM_APP_ENTER:
        StartDecompress();
        return 0;
    case WM_APP_PROGRESS:
        InvalidateRect(hwnd, nullptr, FALSE);
        return 0;
    case WM_APP_DONE: {
        if (g_thread) { WaitForSingleObject(g_thread, 2000); CloseHandle(g_thread); g_thread = nullptr; }
        g_busy = false;
        EnableWindow(g_editIn, TRUE);
        EnableWindow(g_editOut, TRUE);
        if (g_cancelRequested) {
            g_status = ST_IDLE;
            g_cancelRequested = false;
            ShowAlert(ALERT_WARNING, L"Descompresion cancelada.", L"El proceso fue interrumpido por el usuario.");
        } else if (g_jobOk) {
            g_status = ST_DONE;
            InterlockedExchange(&g_pct, 100);
            std::wstring detail = FileNameOf(g_jobOut);
            WIN32_FILE_ATTRIBUTE_DATA fad;
            if (GetFileAttributesExW(g_jobOut.c_str(), GetFileExInfoStandard, &fad)) {
                ULONGLONG sz = ((ULONGLONG)fad.nFileSizeHigh << 32) | fad.nFileSizeLow;
                detail += L" · ";
                detail += FormatSize(sz);
                if (g_compressedSize > 0) {
                    detail += L" (de ";
                    detail += FormatSize(g_compressedSize);
                    detail += L")";
                }
            }
            // Read JSON preview (first 500 chars)
            g_previewText.clear();
            FILE* pf = nullptr;
            if (_wfopen_s(&pf, g_jobOut.c_str(), L"rb") == 0 && pf) {
                char buf[501];
                size_t n = fread(buf, 1, 500, pf);
                buf[n] = 0;
                fclose(pf);
                // Convert to wide
                int wlen = MultiByteToWideChar(CP_UTF8, 0, buf, (int)n, nullptr, 0);
                if (wlen > 0) {
                    g_previewText.resize(wlen);
                    MultiByteToWideChar(CP_UTF8, 0, buf, (int)n, &g_previewText[0], wlen);
                }
            }
            ShowAlert(ALERT_SUCCESS, L"Archivo descomprimido correctamente.", detail);
        } else {
            g_status = ST_ERROR;
            ShowAlert(ALERT_DANGER, L"No se pudo descomprimir el archivo.", g_jobErr);
        }
        Layout(false);
        InvalidateRect(hwnd, nullptr, FALSE);
        return 0;
    }
    case WM_DPICHANGED: {
        g_dpi = HIWORD(wParam);
        RebuildFonts();
        RECT* prc = (RECT*)lParam;
        SetWindowPos(hwnd, nullptr, prc->left, prc->top, prc->right - prc->left, prc->bottom - prc->top, SWP_NOZORDER | SWP_NOACTIVATE);
        Layout(false);
        InvalidateRect(hwnd, nullptr, FALSE);
        return 0;
    }
    case WM_CLOSE:
        if (g_busy) return 0;
        DestroyWindow(hwnd);
        return 0;
    case WM_DESTROY:
        PostQuitMessage(0);
        return 0;
    }
    return DefWindowProcW(hwnd, msg, wParam, lParam);
}

int WINAPI wWinMain(HINSTANCE hInst, HINSTANCE, PWSTR, int nCmdShow) {
    g_inst = hInst;
    int argc = 0;
    LPWSTR* argv = CommandLineToArgvW(GetCommandLineW(), &argc);
    if (argc >= 3) {
        std::wstring err;
        bool ok = GzipDecompress(argv[1], argv[2], err, nullptr, nullptr, nullptr);
        LocalFree(argv);
        return ok ? 0 : 1;
    }
    if (argv) LocalFree(argv);

    Gdiplus::GdiplusStartupInput gsi;
    ULONG_PTR gdipToken = 0;
    Gdiplus::GdiplusStartup(&gdipToken, &gsi, nullptr);

    WNDCLASSEXW wc;
    ZeroMemory(&wc, sizeof(wc));
    wc.cbSize = sizeof(wc);
    wc.style = CS_HREDRAW | CS_VREDRAW | CS_DROPSHADOW;
    wc.lpfnWndProc = WndProc;
    wc.hInstance = hInst;
    wc.hCursor = LoadCursorW(nullptr, IDC_ARROW);
    wc.hIcon = LoadIconW(hInst, MAKEINTRESOURCEW(IDI_APPICON));
    wc.hIconSm = wc.hIcon;
    wc.lpszClassName = L"UnInventDescSalvasWnd";
    RegisterClassExW(&wc);

    g_dpi = GetDpiForSystem();
    int W = (int)(640 * (g_dpi / 96.0f));
    int H = (int)(540 * (g_dpi / 96.0f));
    HWND hwnd = CreateWindowExW(WS_EX_APPWINDOW, wc.lpszClassName, L"Descomprimir salvas UnInvent", WS_POPUP | WS_CLIPCHILDREN, 0, 0, W, H, nullptr, nullptr, hInst, nullptr);
    if (!hwnd) { Gdiplus::GdiplusShutdown(gdipToken); return 1; }
    ShowWindow(hwnd, nCmdShow);
    UpdateWindow(hwnd);

    MSG m;
    while (GetMessageW(&m, nullptr, 0, 0) > 0) {
        TranslateMessage(&m);
        DispatchMessageW(&m);
    }
    Gdiplus::GdiplusShutdown(gdipToken);
    return 0;
}



