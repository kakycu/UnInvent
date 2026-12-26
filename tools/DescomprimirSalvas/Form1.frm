VERSION 5.00
Begin VB.Form Form1 
   BackColor       =   &H001A1410&
   BorderStyle     =   0  'None
   Caption         =   "Descomprimir salvas UnInvent"
   ClientHeight    =   7860
   ClientLeft      =   0
   ClientTop       =   0
   ClientWidth     =   9600
   BeginProperty Font 
      Name            =   "Segoe UI"
      Size            =   9
      Charset         =   0
      Weight          =   400
      Underline       =   0   'False
      Italic          =   0   'False
      Strikethrough   =   0   'False
   EndProperty
   ForeColor       =   &H00F3EDE6&
   Icon            =   "Form1.frx":0000
   KeyPreview      =   -1  'True
   MaxButton       =   0   'False
   MinButton       =   0   'False
   ScaleHeight     =   7860
   ScaleWidth      =   9600
   StartUpPosition =   2  'CenterScreen
   Begin VB.TextBox txtInput 
      BackColor       =   &H00150F0B&
      BorderStyle     =   0  'None
      BeginProperty Font 
         Name            =   "Segoe UI"
         Size            =   10.5
         Charset         =   0
         Weight          =   400
         Underline       =   0   'False
         Italic          =   0   'False
         Strikethrough   =   0   'False
      EndProperty
      ForeColor       =   &H00F3EDE6&
      Height          =   330
      Left            =   780
      TabIndex        =   0
      Top             =   3450
      Width           =   6150
   End
   Begin VB.TextBox txtOutput 
      BackColor       =   &H00150F0B&
      BorderStyle     =   0  'None
      BeginProperty Font 
         Name            =   "Segoe UI"
         Size            =   10.5
         Charset         =   0
         Weight          =   400
         Underline       =   0   'False
         Italic          =   0   'False
         Strikethrough   =   0   'False
      EndProperty
      ForeColor       =   &H00F3EDE6&
      Height          =   330
      Left            =   780
      TabIndex        =   1
      Top             =   4680
      Width           =   6150
   End
End
Attribute VB_Name = "Form1"
Attribute VB_GlobalNameSpace = False
Attribute VB_Creatable = False
Attribute VB_PredeclaredId = True
Attribute VB_Exposed = False
Option Explicit

Private Type RECTI
    Left As Long
    Top As Long
    Right As Long
    Bottom As Long
End Type

Private Type OPENFILENAME
    lStructSize As Long
    hwndOwner As Long
    hInstance As Long
    lpstrFilter As String
    lpstrCustomFilter As String
    nMaxCustFilter As Long
    nFilterIndex As Long
    lpstrFile As String
    nMaxFile As Long
    lpstrFileTitle As String
    nMaxFileTitle As Long
    lpstrInitialDir As String
    lpstrTitle As String
    flags As Long
    nFileOffset As Integer
    nFileExtension As Integer
    lpstrDefExt As String
    lCustData As Long
    lpfnHook As Long
    lpTemplateName As String
End Type

Private Const ALERT_SUCCESS As Long = 1
Private Const ALERT_DANGER As Long = 2
Private Const ALERT_WARNING As Long = 3
Private Const ST_IDLE As Long = 0
Private Const ST_WORK As Long = 1
Private Const ST_DONE As Long = 2
Private Const ST_ERROR As Long = 3
Private Const GWL_STYLE As Long = -16
Private Const WS_CLIPCHILDREN As Long = &H2000000
Private Const SWP_NOSIZE As Long = &H1
Private Const SWP_NOMOVE As Long = &H2
Private Const SWP_NOZORDER As Long = &H4
Private Const SWP_NOACTIVATE As Long = &H10
Private Const SWP_FRAMECHANGED As Long = &H20
Private Const WM_NCLBUTTONDOWN As Long = &HA1
Private Const HTCAPTION As Long = 2
Private Const OFN_FILEMUSTEXIST As Long = &H1000
Private Const OFN_OVERWRITEPROMPT As Long = &H2
Private Const OFN_NOCHANGEDIR As Long = &H8
Private Const OFN_PATHMUSTEXIST As Long = &H800
Private Const EM_CUEBANNER As Long = &H1501
Private Const DWMWA_CORNER As Long = 33
Private Const DWMWA_DARK As Long = 20

Private Declare Function GetDC Lib "user32" (ByVal hwnd As Long) As Long
Private Declare Function ReleaseDC Lib "user32" (ByVal hwnd As Long, ByVal hdc As Long) As Long
Private Declare Function InvalidateRect Lib "user32" (ByVal hwnd As Long, ByVal lpRect As Long, ByVal bErase As Long) As Long
Private Declare Function SendMessageW Lib "user32" (ByVal hwnd As Long, ByVal wMsg As Long, ByVal wParam As Long, ByVal lParam As Long) As Long
Private Declare Function GetWindowLongA Lib "user32" (ByVal hwnd As Long, ByVal nIndex As Long) As Long
Private Declare Function SetWindowLongA Lib "user32" (ByVal hwnd As Long, ByVal nIndex As Long, ByVal dwNewLong As Long) As Long
Private Declare Function SetWindowPos Lib "user32" (ByVal hwnd As Long, ByVal hWndInsertAfter As Long, ByVal x As Long, ByVal y As Long, ByVal cx As Long, ByVal cy As Long, ByVal flags As Long) As Long
Private Declare Function ReleaseCapture Lib "user32" () As Long
Private Declare Function GetFocus Lib "user32" () As Long
Private Declare Function DwmSetWindowAttribute Lib "dwmapi" (ByVal hwnd As Long, ByVal attr As Long, ByRef val As Long, ByVal size As Long) As Long
Private Declare Function GetOpenFileNameA Lib "comdlg32" (pOpenfilename As OPENFILENAME) As Long
Private Declare Function GetSaveFileNameA Lib "comdlg32" (pOpenfilename As OPENFILENAME) As Long
Private Declare Sub DragAcceptFiles Lib "shell32" (ByVal hwnd As Long, ByVal fAccept As Long)
Private Declare Function DragQueryFileA Lib "shell32" (ByVal hDrop As Long, ByVal iFile As Long, ByVal lpszFile As String, ByVal cch As Long) As Long
Private Declare Sub DragFinish Lib "shell32" (ByVal hDrop As Long)
Private Declare Function CreateCompatibleDC Lib "gdi32" (ByVal hdc As Long) As Long
Private Declare Function CreateCompatibleBitmap Lib "gdi32" (ByVal hdc As Long, ByVal w As Long, ByVal h As Long) As Long
Private Declare Function SelectObject Lib "gdi32" (ByVal hdc As Long, ByVal hObj As Long) As Long
Private Declare Function DeleteObject Lib "gdi32" (ByVal hObj As Long) As Long
Private Declare Function DeleteDC Lib "gdi32" (ByVal hdc As Long) As Long
Private Declare Function BitBlt Lib "gdi32" (ByVal hDest As Long, ByVal x As Long, ByVal y As Long, ByVal w As Long, ByVal h As Long, ByVal hSrc As Long, ByVal sx As Long, ByVal sy As Long, ByVal rop As Long) As Long
Private Const SRCCOPY As Long = &HCC0020

Private gToken As Long
Private gBusy As Boolean
Public gCancelRequested As Boolean
Private gPreviewText As String
Private gCompressedSize As Double
Private gStatus As Long
Private gPct As Long
Private gHover As Long
Private gPressed As Long
Private gTrack As Boolean
Private gAlertVisible As Boolean
Private gAboutVisible As Boolean
Private gAlertType As Long
Private gAlertTitle As String
Private gAlertDetail As String
Private gAutoOut As String
Private gWinH As Long

Private gFTitle As Long
Private gFHero As Long
Private gFHeroSub As Long
Private gFLabel As Long
Private gFBtn As Long
Private gFMain As Long
Private gFStatus As Long
Private gFPct As Long
Private gFHint As Long
Private gFAlert As Long
Private gFAlertSub As Long
Private gFPlace As Long

Private gRClose As RECTI
Private gRInfo As RECTI
Private gRHero As RECTI
Private gRTileHero As RECTI
Private gRForm As RECTI
Private gRLblIn As RECTI
Private gREditIn As RECTI
Private gRBtnIn As RECTI
Private gRLblOut As RECTI
Private gREditOut As RECTI
Private gRBtnOut As RECTI
Private gRProgLabel As RECTI
Private gRProgPct As RECTI
Private gRProgTrack As RECTI
Private gRAlert As RECTI
Private gRBtnMain As RECTI
Private gRHint As RECTI

Private Function Col(ByVal r As Long, ByVal g As Long, ByVal b As Long) As Long
    Col = ARGB(r, g, b)
End Function

Private Sub SetRectI(ByRef r As RECTI, ByVal l As Long, ByVal t As Long, ByVal w As Long, ByVal h As Long)
    r.Left = l: r.Top = t: r.Right = l + w: r.Bottom = t + h
End Sub

Private Function InRect(ByRef r As RECTI, ByVal x As Single, ByVal y As Single) As Boolean
    InRect = (x >= r.Left And x < r.Right And y >= r.Top And y < r.Bottom)
End Function

Private Sub Repaint()
    InvalidateRect Me.hwnd, ByVal 0&, 0
End Sub

Private Sub LoadFonts()
    gFTitle = MakeFont("Segoe UI Semibold", 15)
    gFHero = MakeFont("Segoe UI Semibold", 19)
    gFHeroSub = MakeFont("Segoe UI", 12)
    gFLabel = MakeFont("Segoe UI Semibold", 12)
    gFBtn = MakeFont("Segoe UI Semibold", 13)
    gFMain = MakeFont("Segoe UI Semibold", 15)
    gFStatus = MakeFont("Segoe UI", 12)
    gFPct = MakeFont("Segoe UI Semibold", 12)
    gFHint = MakeFont("Segoe UI", 11)
    gFAlert = MakeFont("Segoe UI Semibold", 13)
    gFAlertSub = MakeFont("Segoe UI", 11.5)
    gFPlace = MakeFont("Segoe UI", 14)
End Sub

Private Sub FreeFonts()
    FreeFont gFTitle: gFTitle = 0
    FreeFont gFHero: gFHero = 0
    FreeFont gFHeroSub: gFHeroSub = 0
    FreeFont gFLabel: gFLabel = 0
    FreeFont gFBtn: gFBtn = 0
    FreeFont gFMain: gFMain = 0
    FreeFont gFStatus: gFStatus = 0
    FreeFont gFPct: gFPct = 0
    FreeFont gFHint: gFHint = 0
    FreeFont gFAlert: gFAlert = 0
    FreeFont gFAlertSub: gFAlertSub = 0
    FreeFont gFPlace: gFPlace = 0
End Sub

Private Sub ApplyLayout()
    Dim y As Long, formTop As Long, pad As Long, ix As Long, iw As Long
    Dim lblH As Long, gapLbl As Long, hIn As Long, gapRow As Long, btnW As Long
    Dim row1 As Long, row2 As Long, sy As Long, ty As Long
    SetRectI gRClose, 580, 8, 38, 38
    SetRectI gRInfo, 542, 8, 38, 38
    y = 54 + 16
    SetRectI gRHero, 22, y, 596, 92
    SetRectI gRTileHero, 40, y + 20, 52, 52
    y = gRHero.Bottom + 14
    formTop = y
    pad = 18: ix = 40: iw = 560
    lblH = 18: gapLbl = 8: hIn = 42: gapRow = 8: btnW = 118
    SetRectI gRLblIn, ix, formTop + pad, iw, lblH
    row1 = gRLblIn.Bottom + gapLbl
    SetRectI gREditIn, ix, row1, iw - btnW - gapRow, hIn
    SetRectI gRBtnIn, gREditIn.Right + gapRow, row1, btnW, hIn
    SetRectI gRLblOut, ix, gREditIn.Bottom + 14, iw, lblH
    row2 = gRLblOut.Bottom + gapLbl
    SetRectI gREditOut, ix, row2, iw - btnW - gapRow, hIn
    SetRectI gRBtnOut, gREditOut.Right + gapRow, row2, btnW, hIn
    sy = gREditOut.Bottom + 16
    SetRectI gRProgLabel, ix, sy, iw - 64, lblH
    SetRectI gRProgPct, ix + iw - 64, sy, 64, lblH
    ty = gRProgLabel.Bottom + gapLbl
    SetRectI gRProgTrack, ix, ty, iw, 10
    SetRectI gRForm, 22, formTop, 596, (gRProgTrack.Bottom + pad) - formTop
    y = gRForm.Bottom
    If gAlertVisible Then
        y = y + 14
        SetRectI gRAlert, 22, y, 596, 58
        y = gRAlert.Bottom
    End If
    y = y + 16
    SetRectI gRBtnMain, 22, y, 596, 48
    y = gRBtnMain.Bottom + 10
    SetRectI gRHint, 22, y, 596, 18
    y = gRHint.Bottom + 18
    If gStatus = ST_DONE And Len(gPreviewText) > 0 Then y = y + 130
    gWinH = y
    Dim hTw As Long
    hTw = gWinH * Screen.TwipsPerPixelY
    If Me.height <> hTw Then Me.height = hTw
End Sub

Private Function HitTest(ByVal x As Single, ByVal y As Single) As Long
    If gBusy Then Exit Function
    If gAboutVisible Then Exit Function
    If InRect(gRClose, x, y) Then HitTest = 1: Exit Function
    If InRect(gRInfo, x, y) Then HitTest = 5: Exit Function
    If InRect(gRBtnIn, x, y) Then HitTest = 2: Exit Function
    If InRect(gRBtnOut, x, y) Then HitTest = 3: Exit Function
    If InRect(gRBtnMain, x, y) Then HitTest = 4: Exit Function
End Function

Private Sub CenterForm()
    Me.Move (Screen.width - Me.width) \ 2, (Screen.height - Me.height) \ 2
End Sub

Private Function TrimWs(ByVal s As String) As String
    Dim a As Long, b As Long, ch As String
    a = 1: b = Len(s)
    Do While a <= b
        ch = Mid$(s, a, 1)
        If ch = " " Or ch = vbTab Or ch = vbCr Or ch = vbLf Or ch = """" Then a = a + 1 Else Exit Do
    Loop
    Do While b >= a
        ch = Mid$(s, b, 1)
        If ch = " " Or ch = vbTab Or ch = vbCr Or ch = vbLf Or ch = """" Then b = b - 1 Else Exit Do
    Loop
    If b >= a Then TrimWs = Mid$(s, a, b - a + 1) Else TrimWs = ""
End Function

Private Function FileNameOf(ByVal p As String) As String
    Dim i As Long
    i = InStrRev(p, "\")
    If InStrRev(p, "/") > i Then i = InStrRev(p, "/")
    FileNameOf = Mid$(p, i + 1)
End Function

Private Function FormatSize(ByVal b As Double) As String
    Dim tenths As Long
    If b >= 1048576# Then
        tenths = Int((b * 10# + 524288#) / 1048576#)
        FormatSize = CStr(tenths \ 10) & "," & CStr(tenths Mod 10) & " MB"
    ElseIf b >= 1024# Then
        FormatSize = CStr(Int((b + 512#) / 1024#)) & " KB"
    Else
        FormatSize = CStr(Int(b)) & " bytes"
    End If
End Function

Private Function SuggestOutput(ByVal s As String) As String
    If Len(s) > 3 Then
        If LCase$(Right$(s, 3)) = ".gz" Then s = Left$(s, Len(s) - 3)
    End If
    If Len(s) < 5 Then
        s = s & ".json"
    ElseIf LCase$(Right$(s, 5)) <> ".json" Then
        s = s & ".json"
    End If
    SuggestOutput = s
End Function

Private Sub HideAlert()
    If Not gAlertVisible Then Exit Sub
    gAlertVisible = False
    gAlertType = 0
    gAlertTitle = ""
    gAlertDetail = ""
    ApplyLayout
    Repaint
End Sub

Private Sub ShowAbout()
    gAboutVisible = True
    txtInput.Visible = False
    txtOutput.Visible = False
    Repaint
End Sub

Private Sub HideAbout()
    If Not gAboutVisible Then Exit Sub
    gAboutVisible = False
    txtInput.Visible = True
    txtOutput.Visible = True
    Repaint
End Sub

Private Sub ShowAlert(ByVal aType As Long, ByVal title As String, ByVal detail As String)
    gAlertType = aType
    gAlertVisible = True
    gAlertTitle = title
    gAlertDetail = detail
    ApplyLayout
    Repaint
End Sub

Private Sub SetInputFile(ByVal path As String)
    Dim sug As String, cur As String
    If gBusy Then Exit Sub
    txtInput.text = path
    sug = SuggestOutput(path)
    cur = txtOutput.text
    If Len(cur) = 0 Or cur = gAutoOut Then
        txtOutput.text = sug
        gAutoOut = sug
    End If
    gStatus = ST_IDLE
    gPct = 0
    HideAlert
    Repaint
End Sub

Private Function BrowseOpen(ByVal title As String, ByVal filter As String) As String
    Dim ofn As OPENFILENAME
    Dim buf As String
    buf = String$(1024, vbNullChar)
    ofn.lStructSize = Len(ofn)
    ofn.hwndOwner = Me.hwnd
    ofn.lpstrFilter = filter
    ofn.lpstrFile = buf
    ofn.nMaxFile = 1024
    ofn.lpstrTitle = title
    ofn.flags = OFN_FILEMUSTEXIST Or OFN_PATHMUSTEXIST Or OFN_NOCHANGEDIR
    If GetOpenFileNameA(ofn) <> 0 Then
        BrowseOpen = Left$(ofn.lpstrFile, InStr(ofn.lpstrFile, vbNullChar) - 1)
    End If
End Function

Private Function BrowseSave(ByVal title As String, ByVal filter As String, ByVal defExt As String) As String
    Dim ofn As OPENFILENAME
    Dim buf As String
    buf = String$(1024, vbNullChar)
    ofn.lStructSize = Len(ofn)
    ofn.hwndOwner = Me.hwnd
    ofn.lpstrFilter = filter
    ofn.lpstrFile = buf
    ofn.nMaxFile = 1024
    ofn.lpstrTitle = title
    ofn.lpstrDefExt = defExt
    ofn.flags = OFN_OVERWRITEPROMPT Or OFN_PATHMUSTEXIST Or OFN_NOCHANGEDIR
    If GetSaveFileNameA(ofn) <> 0 Then
        BrowseSave = Left$(ofn.lpstrFile, InStr(ofn.lpstrFile, vbNullChar) - 1)
    End If
End Function

Private Sub BrowseInput()
    Dim f As String
    If gBusy Then Exit Sub
    f = BrowseOpen("Seleccionar archivo comprimido", "Salvas comprimidas (*.json.gz; *.gz)" & vbNullChar & "*.json.gz;*.gz" & vbNullChar & "Todos los archivos (*.*)" & vbNullChar & "*.*" & vbNullChar)
    If Len(f) > 0 Then SetInputFile f
End Sub

Private Sub BrowseOutput()
    Dim f As String
    If gBusy Then Exit Sub
    f = BrowseSave("Guardar descomprimido como", "JSON (*.json)" & vbNullChar & "*.json" & vbNullChar & "Todos los archivos (*.*)" & vbNullChar & "*.*" & vbNullChar, "json")
    If Len(f) > 0 Then
        txtOutput.text = f
        gAutoOut = ""
        gStatus = ST_IDLE
        gPct = 0
        HideAlert
        Repaint
    End If
End Sub

Private Sub Form_Load()
    Dim pref As Long, dark As Long, st As Long, s As String
    gToken = GdiInit()
    Me.width = 640 * Screen.TwipsPerPixelX
    LoadFonts
    On Error Resume Next
    Me.Icon = LoadPicture(App.path & "\app.ico")
    On Error GoTo 0
    st = GetWindowLongA(Me.hwnd, GWL_STYLE)
    SetWindowLongA Me.hwnd, GWL_STYLE, st Or WS_CLIPCHILDREN
    SetWindowPos Me.hwnd, 0, 0, 0, 0, 0, SWP_NOMOVE Or SWP_NOSIZE Or SWP_NOZORDER Or SWP_NOACTIVATE Or SWP_FRAMECHANGED
    pref = 2
    DwmSetWindowAttribute Me.hwnd, DWMWA_CORNER, pref, 4
    dark = 1
    DwmSetWindowAttribute Me.hwnd, DWMWA_DARK, dark, 4
    txtInput.Move 52 * Screen.TwipsPerPixelX, 230 * Screen.TwipsPerPixelY, 410 * Screen.TwipsPerPixelX, 22 * Screen.TwipsPerPixelY
    txtOutput.Move 52 * Screen.TwipsPerPixelX, 312 * Screen.TwipsPerPixelY, 410 * Screen.TwipsPerPixelX, 22 * Screen.TwipsPerPixelY
    DragAcceptFiles Me.hwnd, 1
    HookEdit txtInput.hwnd, 1
    HookEdit txtOutput.hwnd, 2
    HookWindow Me.hwnd
    gStatus = ST_IDLE
    ApplyLayout
    CenterForm
    Repaint
End Sub

Private Sub Form_Unload(Cancel As Integer)
    UnhookEdits
    UnhookWindow Me.hwnd
    FreeFonts
    GdiEnd gToken
    gToken = 0
End Sub

Public Sub PaintToDC(ByVal hdc As Long)
    Dim g As Long, hMem As Long, hBmp As Long, hOld As Long
    Dim w As Long, h As Long
    w = 640
    h = gWinH
    If h <= 0 Then h = 524
    hMem = CreateCompatibleDC(hdc)
    If hMem <> 0 Then
        hBmp = CreateCompatibleBitmap(hdc, w, h)
        If hBmp <> 0 Then
            hOld = SelectObject(hMem, hBmp)
            g = GdiFromDC(hMem)
            If g <> 0 Then
                PaintAll g
                GdiFreeGraphics g
            End If
            BitBlt hdc, 0, 0, w, h, hMem, 0, 0, SRCCOPY
            SelectObject hMem, hOld
            DeleteObject hBmp
        End If
        DeleteDC hMem
    End If
End Sub

Private Sub Form_Paint()
    Dim hdc As Long
    hdc = GetDC(Me.hwnd)
    If hdc = 0 Then Exit Sub
    PaintToDC hdc
    ReleaseDC Me.hwnd, hdc
End Sub

Private Sub DrawOutlineBtn(ByVal g As Long, ByVal x As Single, ByVal y As Single, ByVal w As Single, ByVal h As Single, ByVal id As Long, ByVal text As String)
    Dim hover As Boolean, press As Boolean
    Dim fillC As Long, bordC As Long, tc As Long, ic As Long
    Dim gs As Single, tw As Single, total As Single, x0 As Single, cy As Single
    hover = (gHover = id) And (Not gBusy)
    press = hover And (gPressed = id)
    If press Then
        fillC = Col(27, 32, 39)
    ElseIf hover Then
        fillC = Col(38, 45, 55)
    Else
        fillC = Col(33, 38, 45)
    End If
    If hover Then bordC = Col(72, 80, 90) Else bordC = Col(48, 54, 61)
    FillRoundRect g, x, y, w, h, 10, fillC
    StrokeRoundRect g, x, y, w, h, 10, bordC, 1
    If gBusy Then
        tc = Col(110, 118, 129)
        ic = Col(90, 98, 108)
    Else
        tc = Col(230, 237, 243)
        ic = Col(158, 168, 179)
    End If
    gs = 16
    tw = GdiTextWidth(g, text, gFBtn)
    total = gs + 8 + tw
    x0 = (x + x + w) / 2 - total / 2
    cy = y + h / 2
    DrawGlyph g, GL_FOLDER, x0, cy - gs / 2, gs, gs, ic, 1.8
    DrawTextL g, text, gFBtn, tc, x0 + gs + 8, y, w, h, 0, True
End Sub

Private Sub PaintAll(ByVal g As Long)
    Dim cText As Long, cMuted As Long, cBorder As Long, cSurface As Long, cInputBg As Long
    Dim w As Long, h As Long
    Dim ts As Long
    Dim gs As Single, cx As Single, cy As Single
    Dim hv As Boolean, pr As Boolean
    Dim f1 As Boolean, bc As Long, sw As Single
    Dim stText As String, stCol As Long, pc As Long, pct As Long, buf As String
    Dim fullW As Long, fw As Long, c1 As Long, c2 As Long
    Dim bgc As Long, bdc As Long, txc As Long, dtc As Long, icc As Long
    Dim gl As Long, gx As Single, gy As Single, tx As Single
    Dim bt As String, tc As Long, tw As Single, total As Single, x0 As Single

    cText = Col(230, 237, 243)
    cMuted = Col(139, 148, 158)
    cBorder = Col(45, 51, 59)
    cSurface = Col(22, 27, 34)
    cInputBg = Col(11, 15, 21)
    w = 640
    h = gWinH
    FillRectColor g, 0, 0, w, h, Col(16, 20, 26)

    ' Title bar background (differentiated)
    FillRectColor g, 0, 0, w, 54, Col(22, 27, 34)

    ' Title bar
    ts = 30
    FillRoundRectGrad g, 22, 12, ts, ts, 8, Col(59, 130, 246), Col(11, 94, 215)
    gs = 16
    DrawGlyph g, GL_DOWNLOAD, 22 + (ts - gs) / 2, 12 + (ts - gs) / 2, gs, gs, Col(255, 255, 255), 2
    DrawTextL g, "Descomprimir salvas UnInvent", gFTitle, cText, 22 + ts + 12, 0, 470, 54, 0, True

    hv = (gHover = 1)
    pr = hv And (gPressed = 1)
    If hv Or pr Then
        If pr Then
            FillRoundRect g, gRClose.Left, gRClose.Top, 38, 38, 9, Col(165, 38, 50)
        Else
            FillRoundRect g, gRClose.Left, gRClose.Top, 38, 38, 9, Col(220, 53, 69)
        End If
        DrawGlyph g, GL_CLOSE, gRClose.Left + 12, gRClose.Top + 12, 14, 14, Col(255, 255, 255), 2.2
    Else
        DrawGlyph g, GL_CLOSE, gRClose.Left + 12, gRClose.Top + 12, 14, 14, Col(160, 170, 182), 2.2
    End If

    ' Info button
    hv = (gHover = 5) And (Not gBusy)
    pr = hv And (gPressed = 5)
    If hv Or pr Then
        If pr Then
            FillRoundRect g, gRInfo.Left, gRInfo.Top, 38, 38, 9, Col(48, 54, 61)
        Else
            FillRoundRect g, gRInfo.Left, gRInfo.Top, 38, 38, 9, Col(58, 64, 72)
        End If
    End If
    If hv Or pr Then
    DrawTextL g, "i", gFTitle, Col(230, 237, 243), gRInfo.Left, gRInfo.Top, 38, 38, 1, True
    Else
    DrawTextL g, "i", gFTitle, Col(160, 170, 182), gRInfo.Left, gRInfo.Top, 38, 38, 1, True
    End If

    ' Hero
    FillRoundRect g, 22, 70, 596, 92, 14, cSurface
    StrokeRoundRect g, 22, 70, 596, 92, 14, cBorder, 1
    FillRoundRectGrad g, 40, 90, 52, 52, 14, Col(13, 110, 253), Col(11, 94, 215)
    DrawGlyph g, GL_DOWNLOAD, 54, 104, 24, 24, Col(255, 255, 255), 2.4
    DrawTextL g, "Descomprime tus respaldos", gFHero, cText, 108, 87, 440, 29, 0, True
    DrawTextL g, "Convierte un archivo .json.gz de UnInvent en un JSON legible.", gFHeroSub, cMuted, 108, 116, 440, 26, 0, True

    ' Form card
    FillRoundRect g, 22, 176, 596, 238, 14, cSurface
    StrokeRoundRect g, 22, 176, 596, 238, 14, cBorder, 1
    DrawTextL g, "Archivo comprimido", gFLabel, Col(173, 181, 189), 40, 194, 560, 18, 0, True
    DrawTextL g, "Guardar como", gFLabel, Col(173, 181, 189), 40, 276, 560, 18, 0, True

    f1 = (GetFocus() = txtInput.hwnd) And (Not gBusy)
    If f1 Then
        bc = Col(59, 130, 246)
        sw = 1.6
    ElseIf gBusy Then
        bc = Col(34, 40, 48)
        sw = 1
    Else
        bc = cBorder
        sw = 1
    End If
    FillRoundRect g, 40, 220, 434, 42, 10, cInputBg
    StrokeRoundRect g, 40, 220, 434, 42, 10, bc, sw

    f1 = (GetFocus() = txtOutput.hwnd) And (Not gBusy)
    If f1 Then
        bc = Col(59, 130, 246)
        sw = 1.6
    ElseIf gBusy Then
        bc = Col(34, 40, 48)
        sw = 1
    Else
        bc = cBorder
        sw = 1
    End If
    FillRoundRect g, 40, 302, 434, 42, 10, cInputBg
    StrokeRoundRect g, 40, 302, 434, 42, 10, bc, sw

    DrawOutlineBtn g, 482, 220, 118, 42, 2, "Examinar"
    DrawOutlineBtn g, 482, 302, 118, 42, 3, "Examinar"

    ' Progress
    Select Case gStatus
    Case ST_WORK
        stText = "Descomprimiendo…": stCol = Col(110, 168, 254)
    Case ST_DONE
        stText = "Completado": stCol = Col(117, 183, 152)
    Case ST_ERROR
        stText = "No se pudo descomprimir": stCol = Col(234, 134, 143)
    Case Else
        stText = "Listo para descomprimir": stCol = cMuted
    End Select
    DrawTextL g, stText, gFStatus, stCol, 40, 360, 496, 18, 0, True
    pct = gPct
    buf = CStr(pct) & " %"
    If gStatus = ST_DONE Then
        pc = Col(117, 183, 152)
    ElseIf gStatus = ST_IDLE Then
        pc = cMuted
    Else
        pc = cText
    End If
    DrawTextL g, buf, gFPct, pc, 536, 360, 64, 18, 2, True
    FillRoundRect g, 40, 386, 560, 10, 5, Col(33, 38, 45)
    If pct > 0 Then
        If pct > 100 Then pct = 100
        fullW = 560
        fw = Int(fullW * (pct / 100#))
        If fw < 10 Then fw = 10
        If fw > fullW Then fw = fullW
        If gStatus = ST_DONE Then
            c1 = Col(25, 135, 84): c2 = Col(32, 201, 151)
        ElseIf gStatus = ST_ERROR Then
            c1 = Col(220, 53, 69): c2 = Col(253, 126, 20)
        Else
            c1 = Col(13, 110, 253): c2 = Col(13, 202, 240)
        End If
        FillRoundRectGradH g, 40, 386, fw, 10, 5, c1, c2
    End If

    ' Alert
    If gAlertVisible Then
        gl = GL_WARN
        If gAlertType = ALERT_SUCCESS Then
            bgc = Col(14, 42, 31): bdc = Col(25, 135, 84): txc = Col(117, 183, 152): dtc = Col(150, 200, 170): icc = Col(63, 185, 125): gl = GL_CHECK
        ElseIf gAlertType = ALERT_DANGER Then
            bgc = Col(44, 11, 14): bdc = Col(132, 32, 41): txc = Col(234, 134, 143): dtc = Col(190, 120, 128): icc = Col(234, 134, 143): gl = GL_ERROR
        Else
            bgc = Col(51, 39, 1): bdc = Col(102, 77, 3): txc = Col(255, 218, 106): dtc = Col(215, 185, 110): icc = Col(255, 193, 7): gl = GL_WARN
        End If
        FillRoundRect g, gRAlert.Left, gRAlert.Top, 596, 58, 10, bgc
        StrokeRoundRect g, gRAlert.Left, gRAlert.Top, 596, 58, 10, bdc, 1
        gs = 20
        gx = gRAlert.Left + 16
        gy = gRAlert.Top + (58 - gs) / 2
        DrawGlyph g, gl, gx, gy, gs, gs, icc, 2
        tx = gx + gs + 12
        If Len(gAlertDetail) = 0 Then
            DrawTextL g, gAlertTitle, gFAlert, txc, tx, gRAlert.Top, gRAlert.Right - 14 - tx, 58, 0, True
        Else
            DrawTextL g, gAlertTitle, gFAlert, txc, tx, gRAlert.Top + 8, gRAlert.Right - 14 - tx, 21, 0, True
            DrawTextL g, gAlertDetail, gFAlertSub, dtc, tx, gRAlert.Top + 28, gRAlert.Right - 14 - tx, 21, 0, True
        End If
    End If

    ' Main button
    hv = (gHover = 4) And (Not gBusy)
    pr = hv And (gPressed = 4)
    If gBusy Then
        c1 = Col(30, 58, 110): c2 = Col(24, 48, 92)
    ElseIf pr Then
        c1 = Col(11, 86, 200): c2 = Col(9, 72, 165)
    ElseIf hv Then
        c1 = Col(59, 130, 246): c2 = Col(37, 99, 235)
    Else
        c1 = Col(13, 110, 253): c2 = Col(11, 94, 215)
    End If
    FillRoundRectGrad g, 22, gRBtnMain.Top, 596, 48, 10, c1, c2
    If gCancelRequested Then
        bt = "Cancelando…"
        tc = Col(170, 190, 220)
    ElseIf gBusy Then
        bt = "Cancelar"
        tc = Col(255, 255, 255)
    Else
        bt = "Descomprimir"
        tc = Col(255, 255, 255)
    End If
    gs = 18
    tw = GdiTextWidth(g, bt, gFMain)
    total = gs + 10 + tw
    x0 = 22 + 596 / 2 - total / 2
    cy = gRBtnMain.Top + (48 - gs) / 2
    DrawGlyph g, GL_DOWNLOAD, x0, cy, gs, gs, tc, 2.2
    DrawTextL g, bt, gFMain, tc, x0 + gs + 10, gRBtnMain.Top, 596, gRBtnMain.Top + 48 - gRBtnMain.Top, 0, True

    DrawTextL g, "Consejo: también puedes arrastrar y soltar el archivo .gz en esta ventana.", gFHint, Col(110, 118, 129), 22, gRHint.Top, 596, 18, 1, True
    If gStatus = ST_DONE And Len(gPreviewText) > 0 Then
        Dim py As Long, ph As Long
        py = gRHint.Bottom + 10
        ph = 120
        FillRoundRect g, 22, py, 596, ph, 8, Col(22, 27, 34)
        StrokeRoundRect g, 22, py, 596, ph, 8, Col(45, 51, 59), 1
        Dim preview As String
        preview = gPreviewText
        If Len(preview) > 300 Then preview = Left & "…"
        DrawTextL g, preview, gFHint, Col(139, 148, 158), 32, py + 6, 576, ph - 12, 0, False
    End If

    ' About modal (exact replica of main window)
    If gAboutVisible Then
        ' Full window background (same as main)
        FillRectColor g, 0, 0, w, h, Col(16, 20, 26)
        ' Title bar background (same as main)
        FillRectColor g, 0, 0, w, 54, Col(22, 27, 34)
        ' Title bar tile (same as main)
        ts = 30
        FillRoundRectGrad g, 22, 12, ts, ts, 8, Col(59, 130, 246), Col(11, 94, 215)
        gs = 16
        DrawGlyph g, GL_DOWNLOAD, 22 + (ts - gs) / 2, 12 + (ts - gs) / 2, gs, gs, Col(255, 255, 255), 2
        ' Title text
        DrawTextL g, "Acerca de", gFTitle, Col(230, 237, 243), 22 + ts + 12, 0, 470, 54, 0, True
        ' Close button (same style as main)
        hv = (gHover = 1)
        pr = hv And (gPressed = 1)
        If hv Or pr Then
            If pr Then
                FillRoundRect g, gRClose.Left, gRClose.Top, 38, 38, 9, Col(165, 38, 50)
            Else
                FillRoundRect g, gRClose.Left, gRClose.Top, 38, 38, 9, Col(220, 53, 69)
            End If
            DrawGlyph g, GL_CLOSE, gRClose.Left + 12, gRClose.Top + 12, 14, 14, Col(255, 255, 255), 2.2
        Else
            DrawGlyph g, GL_CLOSE, gRClose.Left + 12, gRClose.Top + 12, 14, 14, Col(160, 170, 182), 2.2
        End If
        ' Info button (same style as main)
        DrawTextL g, "i", gFTitle, Col(160, 170, 182), gRInfo.Left, gRInfo.Top, 38, 38, 1, True
        ' Content area: About info
        Dim iy As Long
        iy = 100
        FillRoundRect g, 22, 70, 596, h - 90, 14, Col(22, 27, 34)
        StrokeRoundRect g, 22, 70, 596, h - 90, 14, Col(45, 51, 59), 1
        DrawTextL g, "Autor: Franklin Ramos Lamadrid - Kaky", gFStatus, Col(230, 237, 243), 40, iy, 560, 24, 0, True
        iy = iy + 34
        DrawTextL g, "Versión 1.0.1", gFStatus, Col(230, 237, 243), 40, iy, 560, 24, 0, True
        iy = iy + 34
        DrawTextL g, "Copyright © 2026 Unicornio Software®", gFStatus, Col(230, 237, 243), 40, iy, 560, 24, 0, True
        iy = iy + 34
        DrawTextL g, "All Rights Reserved", gFStatus, Col(139, 148, 158), 40, iy, 560, 24, 0, True
        iy = iy + 44
        DrawTextL g, "Descomprime archivos .json.gz de UnInvent y los convierte en JSON legible.", gFHint, Col(139, 148, 158), 40, iy, 560, 40, 0, True
    End If
End Sub

Private Sub DoClick(ByVal id As Long)
    Select Case id
    Case 1
        CloseApp
    Case 2
        BrowseInput
    Case 3
        BrowseOutput
    Case 4
        If gBusy Then
            gCancelRequested = True
        Else
            StartDecompress
        End If
    Case 5
        ShowAbout
    End Select
End Sub

Private Sub CloseApp()
    If gBusy Then Exit Sub
    Unload Me
End Sub

Public Sub ProgressTick(ByVal pct As Long)
    If pct < 0 Then pct = 0
    If pct > 99 Then pct = 99
    If pct <> gPct Then
        gPct = pct
        Repaint
    End If
End Sub

Public Sub EditPainted(ByVal hwnd As Long)
    Dim hdc As Long, g As Long, tx As String
    If hwnd = txtInput.hwnd Then
        If Len(txtInput.text) > 0 Then Exit Sub
        tx = "Selecciona o arrastra un archivo .gz"
    ElseIf hwnd = txtOutput.hwnd Then
        If Len(txtOutput.text) > 0 Then Exit Sub
        tx = "Se sugiere automáticamente"
    Else
        Exit Sub
    End If
    hdc = GetDC(hwnd)
    If hdc = 0 Then Exit Sub
    g = GdiFromDC(hdc)
    If g <> 0 Then
        DrawTextL g, tx, gFPlace, Col(87, 87, 87), 0, -1, 410, 22, 0, True
        GdiFreeGraphics g
    End If
    ReleaseDC hwnd, hdc
End Sub

Public Sub MouseLeft()
    gTrack = False
    If gHover <> 0 Then
        gHover = 0
        Repaint
    End If
End Sub

Public Sub HandleDrop(ByVal hDrop As Long)
    Dim buf As String * 1024
    Dim n As Long
    n = DragQueryFileA(hDrop, 0, buf, 1023)
    If n > 0 Then SetInputFile Left$(buf, n)
    DragFinish hDrop
End Sub

Private Sub StartDecompress()
    Dim inp As String, outp As String
    Dim ok As Boolean
    Dim detail As String
    If gBusy Then Exit Sub
    inp = TrimWs(txtInput.text)
    outp = TrimWs(txtOutput.text)
    If Len(inp) = 0 Then
        ShowAlert ALERT_WARNING, "Selecciona el archivo comprimido.", "Elige un archivo .json.gz o arrástralo a la ventana."
        Exit Sub
    End If
    If Len(Dir$(inp)) = 0 Then
        ShowAlert ALERT_DANGER, "El archivo comprimido no existe.", "Revisa la ruta e inténtalo de nuevo."
        Exit Sub
    End If
    If Len(outp) = 0 Then
        ShowAlert ALERT_WARNING, "Indica dónde guardar el JSON.", "Usa el botón Examinar para elegir la salida."
        Exit Sub
    End If
    If LCase$(inp) = LCase$(outp) Then
        ShowAlert ALERT_DANGER, "La salida debe ser distinta del archivo comprimido.", ""
        Exit Sub
    End If
    gBusy = True
    gCancelRequested = False
    gStatus = ST_WORK
    gPreviewText = ""
    gPct = 0
    gAlertVisible = False
    gAlertType = 0
    gAlertTitle = ""
    gAlertDetail = ""
    gPressed = 0
    gHover = 0
    txtInput.Enabled = False
    txtOutput.Enabled = False
    On Error Resume Next
    gCompressedSize = CDbl(FileLen(inp))
    On Error GoTo 0
    ApplyLayout
    Repaint
    DoEvents
    ok = DecompressGzip(inp, outp)
    gBusy = False
    txtInput.Enabled = True
    txtOutput.Enabled = True
    If gCancelRequested Then
        gStatus = ST_IDLE
        gCancelRequested = False
        ShowAlert ALERT_WARNING, "Descompresion cancelada.", "El proceso fue interrumpido por el usuario."
    ElseIf ok Then
        gStatus = ST_DONE
        gPct = 100
        detail = FileNameOf(outp)
        On Error Resume Next
        detail = detail & " · " & FormatSize(CDbl(FileLen(outp)))
        If gCompressedSize > 0 Then detail = detail & " (de " & FormatSize(gCompressedSize) & ")"
        On Error GoTo 0
        ShowAlert ALERT_SUCCESS, "Archivo descomprimido correctamente.", detail
        gPreviewText = ReadPreview(outp)
    Else
        gStatus = ST_ERROR
        ShowAlert ALERT_DANGER, "No se pudo descomprimir el archivo.", GzipErrMsg
    End If
    ApplyLayout
    Repaint
End Sub

Private Function ReadPreview(ByVal path As String) As String
    On Error Resume Next
    Dim fn As Integer
    fn = FreeFile
    Open path For Binary As #fn
    Dim sz As Long
    sz = LOF(fn)
    If sz > 500 Then sz = 500
    Dim buf() As Byte
    ReDim buf(sz - 1)
    If sz > 0 Then Get #fn, , buf
    Close #fn
    ReadPreview = StrConv(buf, vbUnicode)
    On Error GoTo 0
End Function

Private Sub Form_MouseMove(Button As Integer, Shift As Integer, x As Single, y As Single)
    Dim t As TrackMouseEvent
    Dim h As Long, px As Single, py As Single
    If Not gTrack Then
        t.cbSize = Len(t)
        t.dwFlags = 2
        t.hwndTrack = Me.hwnd
        t.dwHoverTime = 0
        TrackMouseEvent t
        gTrack = True
    End If
    If gPressed <> 0 And Button = 0 Then
        gPressed = 0
        Repaint
    End If
    px = x / Screen.TwipsPerPixelX
    py = y / Screen.TwipsPerPixelY
    h = HitTest(px, py)
    If h <> gHover Then
        gHover = h
        Repaint
    End If
End Sub

Private Sub Form_MouseDown(Button As Integer, Shift As Integer, x As Single, y As Single)
    Dim h As Long, px As Single, py As Single
    If Button <> 1 Then Exit Sub
    If gAboutVisible Then
        HideAbout
        Exit Sub
    End If
    px = x / Screen.TwipsPerPixelX
    py = y / Screen.TwipsPerPixelY
    h = HitTest(px, py)
    If h <> 0 Then
        gPressed = h
        Repaint
        Exit Sub
    End If
    If py >= 0 And py < 54 And Not InRect(gRClose, px, py) Then
        ReleaseCapture
        SendMessageW Me.hwnd, WM_NCLBUTTONDOWN, HTCAPTION, 0
        Exit Sub
    End If
    If InRect(gREditIn, px, py) Then txtInput.SetFocus
    If InRect(gREditOut, px, py) Then txtOutput.SetFocus
End Sub

Private Sub Form_MouseUp(Button As Integer, Shift As Integer, x As Single, y As Single)
    Dim was As Long, h As Long, px As Single, py As Single
    If Button <> 1 Then Exit Sub
    was = gPressed
    gPressed = 0
    If was <> 0 Then Repaint
    px = x / Screen.TwipsPerPixelX
    py = y / Screen.TwipsPerPixelY
    h = HitTest(px, py)
    If was <> 0 And h = was Then DoClick was
End Sub

Private Sub Form_KeyDown(KeyCode As Integer, Shift As Integer)
    If gAboutVisible Then
        If KeyCode = vbKeyEscape Then
            KeyCode = 0
            HideAbout
        End If
        Exit Sub
    End If
    If KeyCode = vbKeyReturn Then
        KeyCode = 0
        StartDecompress
    ElseIf KeyCode = vbKeyEscape Then
        KeyCode = 0
        CloseApp
    ElseIf KeyCode = vbKeyTab Then
        KeyCode = 0
        If GetFocus() = txtInput.hwnd Then txtOutput.SetFocus Else txtInput.SetFocus
    ElseIf KeyCode = vbKeyA And (Shift And vbCtrlMask) <> 0 Then
        If GetFocus() = txtInput.hwnd Then
            txtInput.SelStart = 0
            txtInput.SelLength = Len(txtInput.text)
            KeyCode = 0
        ElseIf GetFocus() = txtOutput.hwnd Then
            txtOutput.SelStart = 0
            txtOutput.SelLength = Len(txtOutput.text)
            KeyCode = 0
        End If
    End If
End Sub



