Attribute VB_Name = "modMsg"
Option Explicit

Public Function ShowMsg(ByVal text As String, Optional ByVal buttons As VbMsgBoxStyle = vbOKOnly, Optional ByVal title As String = "Descomprimir salvas") As VbMsgBoxResult
    Load frmMsg
    frmMsg.Caption = title
    frmMsg.lblMsg.Caption = text
    If buttons = vbYesNo Then
        frmMsg.cmdOK.Visible = False
        frmMsg.cmdYes.Visible = True
        frmMsg.cmdNo.Visible = True
        frmMsg.cmdYes.Left = 2600
        frmMsg.cmdNo.Left = 3800
    Else
        frmMsg.cmdOK.Visible = True
        frmMsg.cmdYes.Visible = False
        frmMsg.cmdNo.Visible = False
        frmMsg.cmdOK.Left = 3800
    End If
    frmMsg.Show vbModal
    ShowMsg = frmMsg.MsgResult
    Unload frmMsg
End Function
