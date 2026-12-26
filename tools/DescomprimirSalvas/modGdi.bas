Attribute VB_Name = "modGdi"
Option Explicit

Public Type RectF
    X As Single
    Y As Single
    Width As Single
    Height As Single
End Type

Public Type PointF
    X As Single
    Y As Single
End Type

Private Type GdiplusStartupInput
    GdiplusVersion As Long
    DebugEventCallback As Long
    SuppressBackgroundThread As Long
    SuppressExternalCodecs As Long
End Type

Public Const GL_DOWNLOAD As Long = 0
Public Const GL_FOLDER As Long = 1
Public Const GL_CLOSE As Long = 2
Public Const GL_CHECK As Long = 3
Public Const GL_WARN As Long = 4
Public Const GL_ERROR As Long = 5

Private Declare Function GdiplusStartup Lib "gdiplus.dll" (ByRef token As Long, ByRef inputBuf As GdiplusStartupInput, ByVal outputBuf As Long) As Long
Private Declare Function GdiplusShutdown Lib "gdiplus.dll" (ByVal token As Long) As Long
Private Declare Function GdipCreateFromHDC Lib "gdiplus.dll" (ByVal hdc As Long, ByRef graphics As Long) As Long
Private Declare Function GdipDeleteGraphics Lib "gdiplus.dll" (ByVal graphics As Long) As Long
Private Declare Function GdipSetSmoothingMode Lib "gdiplus.dll" (ByVal graphics As Long, ByVal smoothingMode As Long) As Long
Private Declare Function GdipSetTextRenderingHint Lib "gdiplus.dll" (ByVal graphics As Long, ByVal hint As Long) As Long
Private Declare Function GdipSetPixelOffsetMode Lib "gdiplus.dll" (ByVal graphics As Long, ByVal mode As Long) As Long
Private Declare Function GdipCreateSolidFill Lib "gdiplus.dll" (ByVal color As Long, ByRef brush As Long) As Long
Private Declare Function GdipDeleteBrush Lib "gdiplus.dll" (ByVal brush As Long) As Long
Private Declare Function GdipCreateLineBrush Lib "gdiplus.dll" (ByRef pt1 As PointF, ByRef pt2 As PointF, ByVal color1 As Long, ByVal color2 As Long, ByVal wrapMode As Long, ByRef linegradient As Long) As Long
Private Declare Function GdipCreatePen1 Lib "gdiplus.dll" (ByVal color As Long, ByVal width As Single, ByVal unit As Long, ByRef pen As Long) As Long
Private Declare Function GdipDeletePen Lib "gdiplus.dll" (ByVal pen As Long) As Long
Private Declare Function GdipSetPenStartCap Lib "gdiplus.dll" (ByVal pen As Long, ByVal cap As Long) As Long
Private Declare Function GdipSetPenEndCap Lib "gdiplus.dll" (ByVal pen As Long, ByVal cap As Long) As Long
Private Declare Function GdipSetPenLineJoin Lib "gdiplus.dll" (ByVal pen As Long, ByVal join As Long) As Long
Private Declare Function GdipCreatePath Lib "gdiplus.dll" (ByVal fillMode As Long, ByRef path As Long) As Long
Private Declare Function GdipDeletePath Lib "gdiplus.dll" (ByVal path As Long) As Long
Private Declare Function GdipAddPathArc Lib "gdiplus.dll" (ByVal path As Long, ByVal x As Single, ByVal y As Single, ByVal width As Single, ByVal height As Single, ByVal startAngle As Single, ByVal sweepAngle As Single) As Long
Private Declare Function GdipAddPathLine Lib "gdiplus.dll" (ByVal path As Long, ByVal x1 As Single, ByVal y1 As Single, ByVal x2 As Single, ByVal y2 As Single) As Long
Private Declare Function GdipAddPathRectangle Lib "gdiplus.dll" (ByVal path As Long, ByVal x As Single, ByVal y As Single, ByVal width As Single, ByVal height As Single) As Long
Private Declare Function GdipClosePathFigure Lib "gdiplus.dll" (ByVal path As Long) As Long
Private Declare Function GdipFillPath Lib "gdiplus.dll" (ByVal graphics As Long, ByVal brush As Long, ByVal path As Long) As Long
Private Declare Function GdipDrawPath Lib "gdiplus.dll" (ByVal graphics As Long, ByVal pen As Long, ByVal path As Long) As Long
Private Declare Function GdipDrawLine Lib "gdiplus.dll" (ByVal graphics As Long, ByVal pen As Long, ByVal x1 As Single, ByVal y1 As Single, ByVal x2 As Single, ByVal y2 As Single) As Long
Private Declare Function GdipDrawEllipse Lib "gdiplus.dll" (ByVal graphics As Long, ByVal pen As Long, ByVal x As Single, ByVal y As Single, ByVal width As Single, ByVal height As Single) As Long
Private Declare Function GdipFillEllipse Lib "gdiplus.dll" (ByVal graphics As Long, ByVal brush As Long, ByVal x As Single, ByVal y As Single, ByVal width As Single, ByVal height As Single) As Long
Private Declare Function GdipFillRectangle Lib "gdiplus.dll" (ByVal graphics As Long, ByVal brush As Long, ByVal x As Single, ByVal y As Single, ByVal width As Single, ByVal height As Single) As Long
Private Declare Function GdipCreateFontFamilyFromName Lib "gdiplus.dll" (ByVal namePtr As Long, ByVal fontCollection As Long, ByRef family As Long) As Long
Private Declare Function GdipDeleteFontFamily Lib "gdiplus.dll" (ByVal family As Long) As Long
Private Declare Function GdipCreateFont Lib "gdiplus.dll" (ByVal family As Long, ByVal emSize As Single, ByVal style As Long, ByVal unit As Long, ByRef font As Long) As Long
Private Declare Function GdipDeleteFont Lib "gdiplus.dll" (ByVal font As Long) As Long
Private Declare Function GdipCreateStringFormat Lib "gdiplus.dll" (ByVal formatAttributes As Long, ByVal language As Long, ByRef sf As Long) As Long
Private Declare Function GdipDeleteStringFormat Lib "gdiplus.dll" (ByVal sf As Long) As Long
Private Declare Function GdipSetStringFormatAlign Lib "gdiplus.dll" (ByVal sf As Long, ByVal align As Long) As Long
Private Declare Function GdipSetStringFormatLineAlign Lib "gdiplus.dll" (ByVal sf As Long, ByVal align As Long) As Long
Private Declare Function GdipSetStringFormatTrimming Lib "gdiplus.dll" (ByVal sf As Long, ByVal trimming As Long) As Long
Private Declare Function GdipStringFormatGetGenericTypographic Lib "gdiplus.dll" (ByRef sf As Long) As Long
Private Declare Function GdipCloneStringFormat Lib "gdiplus.dll" (ByVal src As Long, ByRef dst As Long) As Long
Private Declare Function GdipDrawString Lib "gdiplus.dll" (ByVal graphics As Long, ByVal textPtr As Long, ByVal length As Long, ByVal font As Long, ByRef layoutRect As RectF, ByVal sf As Long, ByVal brush As Long) As Long
Private Declare Function GdipMeasureString Lib "gdiplus.dll" (ByVal graphics As Long, ByVal textPtr As Long, ByVal length As Long, ByVal font As Long, ByRef layoutRect As RectF, ByVal sf As Long, ByRef boundingBox As RectF, ByRef codepointsFitted As Long, ByRef linesFilled As Long) As Long

Public Function ARGB(ByVal r As Long, ByVal g As Long, ByVal b As Long) As Long
    ARGB = &HFF000000 Or (r * &H10000) Or (g * &H100) Or b
End Function

Public Function GdiInit() As Long
    Dim inBuf As GdiplusStartupInput
    inBuf.GdiplusVersion = 1
    GdiInit = 0
    GdiplusStartup GdiInit, inBuf, 0
End Function

Public Sub GdiEnd(ByVal token As Long)
    If token <> 0 Then GdiplusShutdown token
End Sub

Public Function GdiFromDC(ByVal hdc As Long) As Long
    Dim g As Long
    If GdipCreateFromHDC(hdc, g) = 0 Then
        GdipSetSmoothingMode g, 4
        GdipSetTextRenderingHint g, 5
        GdipSetPixelOffsetMode g, 2
        GdiFromDC = g
    End If
End Function

Public Sub GdiFreeGraphics(ByVal g As Long)
    If g <> 0 Then GdipDeleteGraphics g
End Sub

Private Function RoundPath(ByVal x As Single, ByVal y As Single, ByVal w As Single, ByVal h As Single, ByVal rad As Single) As Long
    Dim p As Long, m As Single, d As Single
    GdipCreatePath 0, p
    m = w / 2
    If h / 2 < m Then m = h / 2
    If rad > m Then rad = m
    If rad <= 0.01 Then
        GdipAddPathRectangle p, x, y, w, h
    Else
        d = rad * 2
        GdipAddPathArc p, x, y, d, d, 180, 90
        GdipAddPathArc p, x + w - d, y, d, d, 270, 90
        GdipAddPathArc p, x + w - d, y + h - d, d, d, 0, 90
        GdipAddPathArc p, x, y + h - d, d, d, 90, 90
        GdipClosePathFigure p
    End If
    RoundPath = p
End Function

Public Sub FillRectColor(ByVal g As Long, ByVal x As Single, ByVal y As Single, ByVal w As Single, ByVal h As Single, ByVal color As Long)
    Dim br As Long
    If GdipCreateSolidFill(color, br) = 0 Then
        GdipFillRectangle g, br, x, y, w, h
        GdipDeleteBrush br
    End If
End Sub

Public Sub FillRoundRect(ByVal g As Long, ByVal x As Single, ByVal y As Single, ByVal w As Single, ByVal h As Single, ByVal rad As Single, ByVal color As Long)
    Dim p As Long, br As Long
    p = RoundPath(x, y, w, h, rad)
    If GdipCreateSolidFill(color, br) = 0 Then
        GdipFillPath g, br, p
        GdipDeleteBrush br
    End If
    GdipDeletePath p
End Sub

Private Sub FillRoundRectGradXY(ByVal g As Long, ByVal x As Single, ByVal y As Single, ByVal w As Single, ByVal h As Single, ByVal rad As Single, ByVal c1 As Long, ByVal c2 As Long, ByVal x1 As Single, ByVal y1 As Single, ByVal x2 As Single, ByVal y2 As Single)
    Dim p As Long, br As Long
    Dim pt1 As PointF, pt2 As PointF
    p = RoundPath(x, y, w, h, rad)
    pt1.X = x1: pt1.Y = y1
    pt2.X = x2: pt2.Y = y2
    If GdipCreateLineBrush(pt1, pt2, c1, c2, 0, br) = 0 Then
        GdipFillPath g, br, p
        GdipDeleteBrush br
    End If
    GdipDeletePath p
End Sub

Public Sub FillRoundRectGrad(ByVal g As Long, ByVal x As Single, ByVal y As Single, ByVal w As Single, ByVal h As Single, ByVal rad As Single, ByVal c1 As Long, ByVal c2 As Long)
    FillRoundRectGradXY g, x, y, w, h, rad, c1, c2, x, y, x + w, y + h
End Sub

Public Sub FillRoundRectGradH(ByVal g As Long, ByVal x As Single, ByVal y As Single, ByVal w As Single, ByVal h As Single, ByVal rad As Single, ByVal c1 As Long, ByVal c2 As Long)
    FillRoundRectGradXY g, x, y, w, h, rad, c1, c2, x, y, x + w, y
End Sub

Public Sub StrokeRoundRect(ByVal g As Long, ByVal x As Single, ByVal y As Single, ByVal w As Single, ByVal h As Single, ByVal rad As Single, ByVal color As Long, ByVal width As Single)
    Dim p As Long, pen As Long
    p = RoundPath(x + 0.5, y + 0.5, w - 1, h - 1, rad)
    If GdipCreatePen1(color, width, 2, pen) = 0 Then
        GdipSetPenLineJoin pen, 2
        GdipDrawPath g, pen, p
        GdipDeletePen pen
    End If
    GdipDeletePath p
End Sub

Public Function MakeFont(ByVal family As String, ByVal px As Single) As Long
    Dim fam As Long, f As Long, nm As String
    nm = family
    If GdipCreateFontFamilyFromName(StrPtr(nm), 0, fam) <> 0 Or fam = 0 Then
        nm = "Segoe UI"
        If GdipCreateFontFamilyFromName(StrPtr(nm), 0, fam) <> 0 Then Exit Function
    End If
    If GdipCreateFont(fam, px, 0, 2, f) <> 0 Then f = 0
    GdipDeleteFontFamily fam
    MakeFont = f
End Function

Public Sub FreeFont(ByVal f As Long)
    If f <> 0 Then GdipDeleteFont f
End Sub

Private Function MakeTypoFormat(ByVal align As Long, ByVal lineAlign As Long) As Long
    Dim base As Long, sf As Long
    If GdipStringFormatGetGenericTypographic(base) <> 0 Or base = 0 Then Exit Function
    If GdipCloneStringFormat(base, sf) <> 0 Or sf = 0 Then Exit Function
    GdipSetStringFormatAlign sf, align
    GdipSetStringFormatLineAlign sf, lineAlign
    GdipSetStringFormatTrimming sf, 3
    MakeTypoFormat = sf
End Function

Public Sub DrawTextL(ByVal g As Long, ByVal s As String, ByVal f As Long, ByVal color As Long, ByVal x As Single, ByVal y As Single, ByVal w As Single, ByVal h As Single, ByVal align As Long, ByVal vcenter As Boolean)
    Dim sf As Long, br As Long, rc As RectF
    If f = 0 Or Len(s) = 0 Then Exit Sub
    sf = MakeTypoFormat(align, IIf(vcenter, 1, 0))
    If sf = 0 Then Exit Sub
    rc.X = x: rc.Y = y: rc.Width = w: rc.Height = h
    If GdipCreateSolidFill(color, br) = 0 Then
        GdipDrawString g, StrPtr(s), Len(s), f, rc, sf, br
        GdipDeleteBrush br
    End If
    GdipDeleteStringFormat sf
End Sub

Public Function GdiTextWidth(ByVal g As Long, ByVal s As String, ByVal f As Long) As Single
    Dim sf As Long, rc As RectF, bb As RectF
    Dim fitted As Long, lines As Long
    If f = 0 Or Len(s) = 0 Then Exit Function
    sf = MakeTypoFormat(0, 0)
    If sf = 0 Then Exit Function
    rc.X = 0: rc.Y = 0: rc.Width = 4000: rc.Height = 200
    GdipMeasureString g, StrPtr(s), Len(s), f, rc, sf, bb, fitted, lines
    GdiTextWidth = bb.Width
    GdipDeleteStringFormat sf
End Function

Public Sub DrawGlyph(ByVal g As Long, ByVal glyph As Long, ByVal x As Single, ByVal y As Single, ByVal w As Single, ByVal h As Single, ByVal color As Long, ByVal stroke As Single)
    Dim pen As Long, br As Long, p As Long
    Dim cx As Single, cy As Single, r As Single, gs As Single
    If GdipCreatePen1(color, stroke, 2, pen) <> 0 Then Exit Sub
    GdipSetPenStartCap pen, 2
    GdipSetPenEndCap pen, 2
    GdipSetPenLineJoin pen, 2
    Select Case glyph
    Case GL_DOWNLOAD
        GdipDrawLine g, pen, x + 0.5 * w, y + 0.12 * h, x + 0.5 * w, y + 0.62 * h
        GdipDrawLine g, pen, x + 0.3 * w, y + 0.44 * h, x + 0.5 * w, y + 0.64 * h
        GdipDrawLine g, pen, x + 0.7 * w, y + 0.44 * h, x + 0.5 * w, y + 0.64 * h
        GdipDrawLine g, pen, x + 0.16 * w, y + 0.68 * h, x + 0.16 * w, y + 0.86 * h
        GdipDrawLine g, pen, x + 0.16 * w, y + 0.86 * h, x + 0.84 * w, y + 0.86 * h
        GdipDrawLine g, pen, x + 0.84 * w, y + 0.86 * h, x + 0.84 * w, y + 0.68 * h
    Case GL_FOLDER
        GdipCreatePath 0, p
        GdipAddPathLine p, x + 0.12 * w, y + 0.82 * h, x + 0.12 * w, y + 0.24 * h
        GdipAddPathLine p, x + 0.12 * w, y + 0.24 * h, x + 0.4 * w, y + 0.24 * h
        GdipAddPathLine p, x + 0.4 * w, y + 0.24 * h, x + 0.5 * w, y + 0.38 * h
        GdipAddPathLine p, x + 0.5 * w, y + 0.38 * h, x + 0.88 * w, y + 0.38 * h
        GdipAddPathLine p, x + 0.88 * w, y + 0.38 * h, x + 0.88 * w, y + 0.82 * h
        GdipAddPathLine p, x + 0.88 * w, y + 0.82 * h, x + 0.12 * w, y + 0.82 * h
        GdipDrawPath g, pen, p
        GdipDeletePath p
    Case GL_CLOSE
        GdipDrawLine g, pen, x + 0.2 * w, y + 0.2 * h, x + 0.8 * w, y + 0.8 * h
        GdipDrawLine g, pen, x + 0.8 * w, y + 0.2 * h, x + 0.2 * w, y + 0.8 * h
    Case GL_CHECK
        cx = x + 0.5 * w: cy = y + 0.5 * h: r = 0.36 * w
        GdipDrawEllipse g, pen, cx - r, cy - r, r * 2, r * 2
        GdipDrawLine g, pen, x + 0.31 * w, y + 0.52 * h, x + 0.44 * w, y + 0.65 * h
        GdipDrawLine g, pen, x + 0.44 * w, y + 0.65 * h, x + 0.7 * w, y + 0.36 * h
    Case GL_WARN
        GdipCreatePath 0, p
        GdipAddPathLine p, x + 0.5 * w, y + 0.1 * h, x + 0.94 * w, y + 0.86 * h
        GdipAddPathLine p, x + 0.94 * w, y + 0.86 * h, x + 0.06 * w, y + 0.86 * h
        GdipClosePathFigure p
        GdipDrawPath g, pen, p
        GdipDeletePath p
        GdipDrawLine g, pen, x + 0.5 * w, y + 0.36 * h, x + 0.5 * w, y + 0.6 * h
        If GdipCreateSolidFill(color, br) = 0 Then
            gs = stroke * 1.1
            GdipFillEllipse g, br, x + 0.5 * w - stroke * 0.55, y + 0.74 * h - stroke * 0.55, gs, gs
            GdipDeleteBrush br
        End If
    Case GL_ERROR
        cx = x + 0.5 * w: cy = y + 0.5 * h: r = 0.36 * w
        GdipDrawEllipse g, pen, cx - r, cy - r, r * 2, r * 2
        GdipDrawLine g, pen, x + 0.36 * w, y + 0.36 * h, x + 0.64 * w, y + 0.64 * h
        GdipDrawLine g, pen, x + 0.64 * w, y + 0.36 * h, x + 0.36 * w, y + 0.64 * h
    End Select
    GdipDeletePen pen
End Sub

