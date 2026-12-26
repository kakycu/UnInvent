VERSION 5.00
Begin VB.Form Form1
   BackColor       =   &H001E1E1E&
   Caption         =   "Descomprimir salvas UnInvent"
   MaxButton       =   0   'False
   ClientHeight    =   3120
   ClientLeft      =   120
   ClientTop       =   450
   ClientWidth     =   7200
   BeginProperty Font
      Name            =   "Segoe UI"
      Size            =   9
      Charset         =   0
      Weight          =   400
      Underline       =   0   'False
      Italic          =   0   'False
      Strikethrough   =   0   'False
   EndProperty
   ForeColor       =   &H00E0E0E0&
   StartUpPosition =   2
   Begin VB.PictureBox picProgress
      BackColor       =   &H002D2D2D&
      BorderStyle     =   0  'None
      Height          =   255
      Left            =   240
      ScaleHeight     =   255
      ScaleWidth      =   6735
      TabIndex        =   8
      Top             =   1440
      Visible         =   0   'False
      Width           =   6735
      Begin VB.PictureBox picBar
         BackColor       =   &H000D6EFD&
         BorderStyle     =   0  'None
         Height          =   255
         Left            =   0
         ScaleHeight     =   255
         ScaleWidth      =   100
         TabIndex        =   9
         Top             =   0
         Width           =   100
      End
   End
   Begin VB.PictureBox cmdDecompress
      BackColor       =   &H000D6EFD&
      BorderStyle     =   0  'None
      Height          =   495
      Left            =   2760
      ScaleHeight     =   495
      ScaleWidth      =   1695
      TabIndex        =   7
      Top             =   2400
      Width           =   1695
      Begin VB.Label lblDecompress
         Alignment       =   2  'Center
         BackStyle       =   0  'Transparent
         Caption         =   "v  Descomprimir"
         ForeColor       =   &H00FFFFFF&
         Height          =   255
         Left            =   0
         Top             =   120
         Width           =   1695
      End
   End
   Begin VB.TextBox txtStatus
      Appearance      =   0  'Flat
      BackColor       =   &H002D2D2D&
      BorderStyle     =   1  'Fixed Single
      ForeColor       =   &H00E0E0E0&
      Height          =   735
      Left            =   240
      MultiLine       =   -1  'True
      TabIndex        =   6
      Top             =   1560
      Width           =   6735
   End
   Begin VB.TextBox txtOutput
      Appearance      =   0  'Flat
      BackColor       =   &H002D2D2D&
      BorderStyle     =   1  'Fixed Single
      ForeColor       =   &H00E0E0E0&
      Height          =   375
      Left            =   240
      TabIndex        =   4
      Top             =   1080
      Width           =   5655
   End
   Begin VB.PictureBox cmdBrowseOut
      BackColor       =   &H002D2D2D&
      BorderStyle     =   0  'None
      Height          =   375
      Left            =   6000
      ScaleHeight     =   375
      ScaleWidth      =   495
      TabIndex        =   3
      Top             =   1080
      Width           =   495
      Begin VB.Label lblBrowseOut
         Alignment       =   2  'Center
         BackStyle       =   0  'Transparent
         Caption         =   "..."
         ForeColor       =   &H00E0E0E0&
         Height          =   255
         Left            =   0
         Top             =   60
         Width           =   495
      End
   End
   Begin VB.TextBox txtInput
      Appearance      =   0  'Flat
      BackColor       =   &H002D2D2D&
      BorderStyle     =   1  'Fixed Single
      ForeColor       =   &H00E0E0E0&
      Height          =   375
      Left            =   240
      TabIndex        =   1
      Top             =   480
      Width           =   5655
   End
   Begin VB.PictureBox cmdBrowse
      BackColor       =   &H002D2D2D&
      BorderStyle     =   0  'None
      Height          =   375
      Left            =   6000
      ScaleHeight     =   375
      ScaleWidth      =   495
      TabIndex        =   0
      Top             =   480
      Width           =   495
      Begin VB.Label lblBrowse
         Alignment       =   2  'Center
         BackStyle       =   0  'Transparent
         Caption         =   "..."
         ForeColor       =   &H00E0E0E0&
         Height          =   255
         Left            =   0
         Top             =   60
         Width           =   495
      End
   End
   Begin VB.Label lblOut
      BackColor       =   &H001E1E1E&
      Caption         =   "Salida (.json):"
      ForeColor       =   &H00E0E0E0&
      Height          =   255
      Left            =   240
      Top             =   840
      Width           =   2000
   End
   Begin VB.Label lblIn
      BackColor       =   &H001E1E1E&
      Caption         =   "Archivo comprimido:"
      ForeColor       =   &H00E0E0E0&
      Height          =   255
      Left            =   240
      Top             =   240
      Width           =   2000
   End
End
Attribute VB_Name = "Form1"
Attribute VB_GlobalNameSpace = False
Attribute VB_Creatable = False
Attribute VB_PredeclaredId = True
Attribute VB_Exposed = False
Option Explicit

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

Private Const OFN_FILEMUSTEXIST As Long = &H1000
Private Const OFN_OVERWRITEPROMPT As Long = &H2

Private Declare Function GetOpenFileName Lib "comdlg32.dll" Alias "GetOpenFileNameA" (pOpenfilename As OPENFILENAME) As Long
Private Declare Function GetSaveFileName Lib "comdlg32.dll" Alias "GetSaveFileNameA" (pOpenfilename As OPENFILENAME) As Long

Private Function BrowseOpen(ByVal title As String, ByVal filter As String) As String
    Dim ofn As OPENFILENAME
    Dim buf As String
    buf = String$(260, vbNullChar)
    ofn.lStructSize = Len(ofn)
    ofn.hwndOwner = Me.hwnd
    ofn.lpstrFilter = filter
    ofn.lpstrFile = buf
    ofn.nMaxFile = 260
    ofn.lpstrTitle = title
    ofn.flags = OFN_FILEMUSTEXIST
    If GetOpenFileName(ofn) <> 0 Then
        BrowseOpen = Left$(ofn.lpstrFile, InStr(ofn.lpstrFile, vbNullChar) - 1)
    End If
End Function

Private Function BrowseSave(ByVal title As String, ByVal filter As String, ByVal defExt As String) As String
    Dim ofn As OPENFILENAME
    Dim buf As String
    buf = String$(260, vbNullChar)
    ofn.lStructSize = Len(ofn)
    ofn.hwndOwner = Me.hwnd
    ofn.lpstrFilter = filter
    ofn.lpstrFile = buf
    ofn.nMaxFile = 260
    ofn.lpstrTitle = title
    ofn.lpstrDefExt = defExt
    ofn.flags = OFN_OVERWRITEPROMPT
    If GetSaveFileName(ofn) <> 0 Then
        BrowseSave = Left$(ofn.lpstrFile, InStr(ofn.lpstrFile, vbNullChar) - 1)
    End If
End Function

Private Sub cmdBrowse_Click()
    Dim f As String
    f = BrowseOpen("Seleccionar archivo comprimido", "Todos los archivos (*.*)" & vbNullChar & "*.*" & vbNullChar)
    If f <> "" Then
        txtInput.Text = f
        If txtOutput.Text = "" Then
            txtOutput.Text = f & ".json"
        End If
    End If
End Sub

Private Sub cmdBrowseOut_Click()
    Dim f As String
    f = BrowseSave("Guardar descomprimido como", "JSON (*.json)" & vbNullChar & "*.json" & vbNullChar & "Todos (*.*)" & vbNullChar & "*.*" & vbNullChar, "json")
    If f <> "" Then txtOutput.Text = f
End Sub

Private Function PsQuote(ByVal s As String) As String
    PsQuote = Replace(s, "'", "''")
End Function

Private Sub cmdDecompress_MouseMove(Button As Integer, Shift As Integer, X As Single, Y As Single)
    cmdDecompress.BackColor = &H3B82F6&
End Sub

Private Sub Form_MouseMove(Button As Integer, Shift As Integer, X As Single, Y As Single)
    cmdDecompress.BackColor = &H000D6EFD&
    cmdBrowse.BackColor = &H002D2D2D&
    cmdBrowseOut.BackColor = &H002D2D2D&
End Sub

Private Sub cmdBrowse_MouseMove(Button As Integer, Shift As Integer, X As Single, Y As Single)
    cmdBrowse.BackColor = &H3B82F6&
End Sub

Private Sub cmdBrowseOut_MouseMove(Button As Integer, Shift As Integer, X As Single, Y As Single)
    cmdBrowseOut.BackColor = &H3B82F6&
End Sub

Private Sub lblDecompress_Click()
    cmdDecompress_Click
End Sub

Private Sub lblBrowse_Click()
    cmdBrowse_Click
End Sub

Private Sub lblBrowseOut_Click()
    cmdBrowseOut_Click
End Sub

Private Sub lblDecompress_MouseMove(Button As Integer, Shift As Integer, X As Single, Y As Single)
    cmdDecompress.BackColor = &H3B82F6&
End Sub

Private Sub lblBrowse_MouseMove(Button As Integer, Shift As Integer, X As Single, Y As Single)
    cmdBrowse.BackColor = &H3B82F6&
End Sub

Private Sub lblBrowseOut_MouseMove(Button As Integer, Shift As Integer, X As Single, Y As Single)
    cmdBrowseOut.BackColor = &H3B82F6&
End Sub

Private Sub Form_Load()
    On Error Resume Next
    Me.Icon = LoadPicture(App.Path & "\app.ico")
    cmdDecompress.Picture = LoadPicture(App.Path & "\btn_decompress.bmp")
    lblDecompress.Caption = ""
End Sub

Private Sub cmdDecompress_Click()
    Dim inp As String
    Dim outp As String
    Dim wsh As Object
    Dim exec As Object
    Dim cmd As String
    Dim line As String
    Dim total As Double
    Dim pos As Double
    Dim maxW As Single

    inp = Trim$(txtInput.Text)
    outp = Trim$(txtOutput.Text)

    If inp = "" Or outp = "" Then
        ShowMsg "Indique la entrada y la salida."
        Exit Sub
    End If

    On Error Resume Next
    total = FileLen(inp)
    On Error GoTo 0
    If total <= 0 Then total = 1

    picProgress.Visible = True
    picProgress.Width = txtInput.Width
    maxW = picProgress.ScaleWidth
    picBar.Width = 0
    Me.Refresh

    Set wsh = CreateObject("WScript.Shell")
    cmd = "powershell.exe -NoProfile -ExecutionPolicy Bypass -Command ""& { " & _
          "$in='" & PsQuote(inp) & "'; " & _
          "$out='" & PsQuote(outp) & "'; " & _
          "try { " & _
          "$fs=[System.IO.File]::OpenRead($in); " & _
          "$gz=New-Object System.IO.Compression.GzipStream($fs,[System.IO.Compression.CompressionMode]::Decompress); " & _
          "$os=[System.IO.File]::Create($out); " & _
          "$buf=New-Object byte[] 65536; " & _
          "while (($r=$gz.Read($buf,0,$buf.Length)) -gt 0) { $os.Write($buf,0,$r); Write-Output ('PROGRESS:' + $fs.Position) }; " & _
          "$gz.Close(); $os.Close(); $fs.Close(); " & _
          "Write-Output 'DONE' } " & _
          "catch { Write-Error $_.Exception.Message; exit 1 } }"""

    Set exec = wsh.Exec(cmd)
    Do While exec.Status = 0
        Do While Not exec.StdOut.AtEndOfStream
            line = exec.StdOut.ReadLine()
            If Left$(line, 9) = "PROGRESS:" Then
                pos = Val(Mid$(line, 10))
                If pos > 0 And total > 0 Then
                    picBar.Width = (pos / total) * maxW
                    If picBar.Width > maxW Then picBar.Width = maxW
                    Me.Refresh
                End If
            End If
        Loop
        DoEvents
    Loop
    Do While Not exec.StdOut.AtEndOfStream
        line = exec.StdOut.ReadLine()
        If Left$(line, 9) = "PROGRESS:" Then
            pos = Val(Mid$(line, 10))
            If pos > 0 And total > 0 Then
                picBar.Width = (pos / total) * maxW
                If picBar.Width > maxW Then picBar.Width = maxW
            End If
        End If
    Loop

    picBar.Width = maxW
    Me.Refresh
    picProgress.Visible = False

    If exec.ExitCode = 0 Then
        ShowMsg "Descomprimido correctamente:" & vbCrLf & outp
    Else
        ShowMsg "Error al descomprimir. Revise la ruta y el archivo."
    End If
End Sub
