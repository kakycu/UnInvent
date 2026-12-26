VERSION 5.00
Begin VB.Form frmMsg
   BackColor       =   &H001E1E1E&
   BorderStyle     =   3  'Fixed Dialog
   Caption         =   "Descomprimir salvas"
   ClientHeight    =   2000
   ClientLeft      =   120
   ClientTop       =   450
   ClientWidth     =   5200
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
   MaxButton       =   0   'False
   MinButton       =   0   'False
   StartUpPosition =   2  'CenterScreen
   Begin VB.Label lblMsg
      BackColor       =   &H001E1E1E&
      ForeColor       =   &H00E0E0E0&
      Height          =   1000
      Left            =   240
      Top             =   240
      Width           =   4720
      WordWrap        =   -1  'True
   End
   Begin VB.PictureBox cmdOK
      BackColor       =   &H000D6EFD&
      BorderStyle     =   0  'None
      Height          =   375
      Left            =   3800
      ScaleHeight     =   375
      ScaleWidth      =   1100
      TabIndex        =   0
      Top             =   1440
      Width           =   1100
      Begin VB.Label lblOK
         Alignment       =   2  'Center
         BackStyle       =   0  'Transparent
         Caption         =   "OK"
         ForeColor       =   &H00FFFFFF&
         Height          =   255
         Left            =   0
         Top             =   60
         Width           =   1100
      End
   End
   Begin VB.PictureBox cmdYes
      BackColor       =   &H000D6EFD&
      BorderStyle     =   0  'None
      Height          =   375
      Left            =   2600
      ScaleHeight     =   375
      ScaleWidth      =   1100
      TabIndex        =   1
      Top             =   1440
      Visible         =   0   'False
      Width           =   1100
      Begin VB.Label lblYes
         Alignment       =   2  'Center
         BackStyle       =   0  'Transparent
         Caption         =   "Si"
         ForeColor       =   &H00FFFFFF&
         Height          =   255
         Left            =   0
         Top             =   60
         Width           =   1100
      End
   End
   Begin VB.PictureBox cmdNo
      BackColor       =   &H002D2D2D&
      BorderStyle     =   0  'None
      Height          =   375
      Left            =   3800
      ScaleHeight     =   375
      ScaleWidth      =   1100
      TabIndex        =   2
      Top             =   1440
      Visible         =   0   'False
      Width           =   1100
      Begin VB.Label lblNo
         Alignment       =   2  'Center
         BackStyle       =   0  'Transparent
         Caption         =   "No"
         ForeColor       =   &H00E0E0E0&
         Height          =   255
         Left            =   0
         Top             =   60
         Width           =   1100
      End
   End
End
Attribute VB_Name = "frmMsg"
Attribute VB_GlobalNameSpace = False
Attribute VB_Creatable = False
Attribute VB_PredeclaredId = True
Attribute VB_Exposed = False
Option Explicit

Public MsgResult As VbMsgBoxResult

Private Sub cmdOK_Click()
    MsgResult = vbOK
    Me.Hide
End Sub

Private Sub cmdYes_Click()
    MsgResult = vbYes
    Me.Hide
End Sub

Private Sub cmdNo_Click()
    MsgResult = vbNo
    Me.Hide
End Sub

Private Sub lblOK_Click()
    cmdOK_Click
End Sub

Private Sub lblYes_Click()
    cmdYes_Click
End Sub

Private Sub lblNo_Click()
    cmdNo_Click
End Sub
