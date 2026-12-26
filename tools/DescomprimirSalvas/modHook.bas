Attribute VB_Name = "modHook"
Option Explicit

Public Type TRACKMOUSEEVENT
    cbSize As Long
    dwFlags As Long
    hwndTrack As Long
    dwHoverTime As Long
End Type

Public Declare Function SetWindowLongA Lib "user32" (ByVal hwnd As Long, ByVal nIndex As Long, ByVal dwNewLong As Long) As Long
Public Declare Function CallWindowProcA Lib "user32" (ByVal lpPrevWndFunc As Long, ByVal hwnd As Long, ByVal msg As Long, ByVal wParam As Long, ByVal lParam As Long) As Long
Public Declare Function TrackMouseEvent Lib "user32" (ByRef t As TRACKMOUSEEVENT) As Long
Public Declare Function BeginPaint Lib "user32" (ByVal hwnd As Long, lpPaint As Any) As Long
Public Declare Function EndPaint Lib "user32" (ByVal hwnd As Long, lpPaint As Any) As Long

Private Const GWL_WNDPROC As Long = -4
Private Const WM_DROPFILES As Long = &H233
Private Const WM_MOUSELEAVE As Long = &H2A3
Private Const WM_PAINT As Long = &HF
Private Const WM_ERASEBKGND As Long = &H14

Public Type PAINTSTRUCT
    hdc As Long
    fErase As Long
    rcPaintLeft As Long
    rcPaintTop As Long
    rcPaintRight As Long
    rcPaintBottom As Long
    fRestore As Long
    fIncUpdate As Long
    rgbReserved(31) As Byte
End Type

Public gOldProc As Long
Public gHookOn As Boolean

Private gEdit1Hwnd As Long
Private gEdit2Hwnd As Long
Private gEdit1Old As Long
Private gEdit2Old As Long

Public Sub HookWindow(ByVal hwnd As Long)
    If gHookOn Then Exit Sub
    gOldProc = SetWindowLongA(hwnd, GWL_WNDPROC, AddressOf HookProc)
    gHookOn = True
End Sub

Public Sub UnhookWindow(ByVal hwnd As Long)
    If Not gHookOn Then Exit Sub
    SetWindowLongA hwnd, GWL_WNDPROC, gOldProc
    gHookOn = False
End Sub

Public Function HookProc(ByVal hwnd As Long, ByVal msg As Long, ByVal wParam As Long, ByVal lParam As Long) As Long
    On Error Resume Next
    Select Case msg
    Case WM_DROPFILES
        Form1.HandleDrop wParam
        HookProc = 0
        Exit Function
    Case WM_MOUSELEAVE
        Form1.MouseLeft
        HookProc = 0
        Exit Function
    Case WM_ERASEBKGND
        HookProc = 1
        Exit Function
    Case WM_PAINT
        Dim ps As PAINTSTRUCT
        Dim hdc As Long
        hdc = BeginPaint(hwnd, ps)
        If hdc <> 0 Then
            Form1.PaintToDC hdc
            EndPaint hwnd, ps
        End If
        HookProc = 0
        Exit Function
    End Select
    HookProc = CallWindowProcA(gOldProc, hwnd, msg, wParam, lParam)
End Function

Public Sub HookEdit(ByVal hwnd As Long, ByVal which As Long)
    If which = 1 Then
        gEdit1Hwnd = hwnd
        gEdit1Old = SetWindowLongA(hwnd, GWL_WNDPROC, AddressOf EditProc)
    Else
        gEdit2Hwnd = hwnd
        gEdit2Old = SetWindowLongA(hwnd, GWL_WNDPROC, AddressOf EditProc)
    End If
End Sub

Public Sub UnhookEdits()
    If gEdit1Old <> 0 Then SetWindowLongA gEdit1Hwnd, GWL_WNDPROC, gEdit1Old
    If gEdit2Old <> 0 Then SetWindowLongA gEdit2Hwnd, GWL_WNDPROC, gEdit2Old
    gEdit1Hwnd = 0
    gEdit2Hwnd = 0
    gEdit1Old = 0
    gEdit2Old = 0
End Sub

Public Function EditProc(ByVal hwnd As Long, ByVal msg As Long, ByVal wParam As Long, ByVal lParam As Long) As Long
    Dim old As Long
    On Error Resume Next
    If hwnd = gEdit1Hwnd Then
        old = gEdit1Old
    ElseIf hwnd = gEdit2Hwnd Then
        old = gEdit2Old
    Else
        old = 0
    End If
    If old = 0 Then
        EditProc = 0
        Exit Function
    End If
    EditProc = CallWindowProcA(old, hwnd, msg, wParam, lParam)
    If msg = WM_PAINT Then Form1.EditPainted hwnd
End Function
