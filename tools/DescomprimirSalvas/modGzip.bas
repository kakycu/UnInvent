Attribute VB_Name = "modGzip"
Option Explicit

Private Type BitReader
    data() As Byte
    pos As Long
    bitsLeft As Long
    bitBuf As Long
End Type

Private mOut() As Byte
Private mOutLen As Long
Private mOutCap As Long
Public GzipErrMsg As String
Private mOutTotal As Double
Private mLastPct As Long
Private LBase() As Long
Private LExtra() As Long
Private DBase() As Long
Private DExtra() As Long

Private Sub OutByte(ByVal b As Long)
    If mOutLen >= mOutCap Then
        If mOutCap = 0 Then mOutCap = 4096 Else mOutCap = mOutCap * 2
        ReDim Preserve mOut(mOutCap - 1)
    End If
    mOut(mOutLen) = b And 255
    mOutLen = mOutLen + 1
    If (mOutLen And 16383) = 0 Then
        If mOutTotal > 0 Then
            Dim pct As Long
            pct = Int(mOutLen * 100# / mOutTotal)
            If pct > 99 Then pct = 99
            If pct <> mLastPct Then
                mLastPct = pct
                Form1.ProgressTick pct
            End If
        End If
        DoEvents
    End If
    If Form1.gCancelRequested Then
        GzipErrMsg = "Descompresion cancelada."
        Err.Raise 1, "modGzip", "cancelled"
    End If
End Sub

Private Function GetBit(br As BitReader) As Long
    If br.bitsLeft = 0 Then
        br.bitBuf = br.data(br.pos)
        br.pos = br.pos + 1
        br.bitsLeft = 8
    End If
    GetBit = br.bitBuf And 1
    br.bitBuf = br.bitBuf \ 2
    br.bitsLeft = br.bitsLeft - 1
End Function

Private Function GetBits(br As BitReader, ByVal n As Long) As Long
    Dim i As Long, v As Long
    For i = 0 To n - 1
        If GetBit(br) Then v = v Or (1& * (2& ^ i))
    Next
    GetBits = v
End Function

Private Function GetHuffCode(br As BitReader, ByVal maxLen As Long) As Long
    Dim i As Long, code As Long
    For i = 1 To maxLen
        code = code * 2 + GetBit(br)
    Next
    GetHuffCode = code
End Function

Private Sub InitTables()
    Dim i As Long
    ReDim LBase(28)
    ReDim LExtra(28)
    Dim lb As Variant, le As Variant
    lb = Array(3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 15, 17, 19, 23, 27, 31, 35, 43, 51, 59, 67, 83, 99, 115, 131, 163, 195, 227, 258)
    le = Array(0, 0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 4, 4, 4, 4, 5, 5, 5, 5, 0)
    For i = 0 To 28
        LBase(i) = lb(i)
        LExtra(i) = le(i)
    Next
    ReDim DBase(29)
    ReDim DExtra(29)
    Dim db As Variant, de As Variant
    db = Array(1, 2, 3, 4, 5, 7, 9, 13, 17, 25, 33, 49, 65, 97, 129, 193, 257, 385, 513, 769, 1025, 1537, 2049, 3073, 4097, 6145, 8193, 12289, 16385, 24577)
    de = Array(0, 0, 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10, 11, 11, 12, 12, 13, 13)
    For i = 0 To 29
        DBase(i) = db(i)
        DExtra(i) = de(i)
    Next
End Sub

Private Sub BuildTable(cl() As Byte, ByVal n As Long, ByVal maxLen As Long, sym() As Long, lng() As Long)
    Dim count() As Long, start() As Long, codes() As Long
    Dim i As Long, code As Long, size As Long, c As Long, step As Long, j As Long
    ReDim count(maxLen + 1)
    ReDim start(maxLen + 2)
    ReDim codes(n - 1)
    For i = 0 To n - 1
        If cl(i) > 0 Then count(cl(i)) = count(cl(i)) + 1
    Next
    code = 0
    For i = 1 To maxLen
        code = (code + count(i - 1)) * 2
        start(i) = code
    Next
    For i = 0 To n - 1
        If cl(i) > 0 Then
            codes(i) = start(cl(i))
            start(cl(i)) = start(cl(i)) + 1
        End If
    Next
    size = 1& * (2& ^ maxLen)
    ReDim sym(size - 1)
    ReDim lng(size - 1)
    For i = 0 To n - 1
        If cl(i) > 0 Then
            c = codes(i) * (2& ^ (maxLen - cl(i)))
            step = 1& * (2& ^ (maxLen - cl(i)))
            For j = c To c + step - 1
                sym(j) = i
                lng(j) = cl(i)
            Next
        End If
    Next
End Sub

Private Function MaxCodeLen(cl() As Byte, ByVal n As Long) As Long
    Dim i As Long, m As Long
    For i = 0 To n - 1
        If cl(i) > m Then m = cl(i)
    Next
    MaxCodeLen = m
End Function

Public Function DecompressGzip(ByVal inp As String, ByVal outp As String) As Boolean
    On Error GoTo Fail
    InitTables

    GzipErrMsg = ""
    mLastPct = -1
    mOutTotal = 0
    Dim fn As Integer
    fn = FreeFile
    Open inp For Binary As #fn
    Dim fsize As Long
    fsize = LOF(fn)
    Dim data() As Byte
    ReDim data(fsize - 1)
    Get #fn, , data
    Close #fn

    GzipErrMsg = "El archivo no es una salva .json.gz válida."
    If fsize < 18 Then GoTo Fail
    mOutTotal = CDbl(data(fsize - 4)) + CDbl(data(fsize - 3)) * 256# + CDbl(data(fsize - 2)) * 65536# + CDbl(data(fsize - 1)) * 16777216#
    If data(0) <> &H1F Or data(1) <> &H8B Then GoTo Fail
    If data(2) <> 8 Then GoTo Fail
    Dim flags As Long
    flags = data(3)
    Dim pos As Long
    pos = 10
    If (flags And 4) <> 0 Then
        Dim xlen As Long
        xlen = data(pos) + data(pos + 1) * 256&
        pos = pos + 2 + xlen
    End If
    If (flags And 8) <> 0 Then
        Do While data(pos) <> 0
            pos = pos + 1
        Loop
        pos = pos + 1
    End If
    If (flags And 16) <> 0 Then
        Do While data(pos) <> 0
            pos = pos + 1
        Loop
        pos = pos + 1
    End If
    If (flags And 2) <> 0 Then pos = pos + 2

    Dim br As BitReader
    br.data = data
    br.pos = pos
    br.bitsLeft = 0
    br.bitBuf = 0

    mOutCap = 0
    mOutLen = 0
    Erase mOut

    Dim bfinal As Long
    Dim btype As Long
    Dim i As Long
    Do
        bfinal = GetBit(br)
        btype = GetBits(br, 2)
        If btype = 0 Then
            br.bitsLeft = 0
            Dim ln As Long, nln As Long
            ln = br.data(br.pos) + br.data(br.pos + 1) * 256&
            br.pos = br.pos + 2
            nln = br.data(br.pos) + br.data(br.pos + 1) * 256&
            br.pos = br.pos + 2
            Dim k As Long
            For k = 0 To ln - 1
                OutByte br.data(br.pos)
                br.pos = br.pos + 1
            Next
        ElseIf btype = 1 Or btype = 2 Then
            Dim clLit() As Byte, clDist() As Byte
            Dim nLit As Long, nDist As Long
            If btype = 1 Then
                nLit = 288
                nDist = 32
                ReDim clLit(nLit - 1)
                ReDim clDist(nDist - 1)
                For i = 0 To 143
                    clLit(i) = 8
                Next
                For i = 144 To 255
                    clLit(i) = 9
                Next
                For i = 256 To 279
                    clLit(i) = 7
                Next
                For i = 280 To 287
                    clLit(i) = 8
                Next
                For i = 0 To 31
                    clDist(i) = 5
                Next
            Else
                Dim hlit As Long, hdist As Long, hclen As Long
                hlit = GetBits(br, 5) + 257
                hdist = GetBits(br, 5) + 1
                hclen = GetBits(br, 4) + 4
                nLit = hlit
                nDist = hdist
                Dim clOrder As Variant
                clOrder = Array(16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15)
                Dim cllens(18) As Byte
                Dim ci As Long
                For ci = 0 To 18
                    cllens(ci) = 0
                Next
                For ci = 0 To hclen - 1
                    cllens(clOrder(ci)) = GetBits(br, 3)
                Next
                Dim maxCl As Long
                maxCl = MaxCodeLen(cllens, 19)
                If maxCl = 0 Then GoTo Fail
                Dim clSym() As Long, clLng() As Long
                BuildTable cllens, 19, maxCl, clSym, clLng

                ReDim clLit(nLit - 1)
                ReDim clDist(nDist - 1)
                Dim idx As Long
                idx = 0
                Do While idx < nLit + nDist
                    Dim savedPos As Long, savedBits As Long, savedBuf As Long
                    savedPos = br.pos
                    savedBits = br.bitsLeft
                    savedBuf = br.bitBuf
                    Dim codev As Long
                    codev = GetHuffCode(br, maxCl)
                    br.pos = savedPos
                    br.bitsLeft = savedBits
                    br.bitBuf = savedBuf
                    Dim symv As Long, lenv As Long
                    symv = clSym(codev)
                    lenv = clLng(codev)
                    If lenv = 0 Then GoTo Fail
                    Dim t As Long
                    For t = 1 To lenv
                        GetBit br
                    Next
                    If symv < 16 Then
                        If idx < nLit Then
                            clLit(idx) = symv
                        Else
                            clDist(idx - nLit) = symv
                        End If
                        idx = idx + 1
                    ElseIf symv = 16 Then
                        Dim rep As Long
                        rep = GetBits(br, 2) + 3
                        Dim prev As Byte
                        If idx > 0 Then
                            If idx - 1 < nLit Then prev = clLit(idx - 1) Else prev = clDist(idx - 1 - nLit)
                        Else
                            prev = 0
                        End If
                        Dim ri As Long
                        For ri = 1 To rep
                            If idx < nLit Then
                                clLit(idx) = prev
                            Else
                                clDist(idx - nLit) = prev
                            End If
                            idx = idx + 1
                        Next
                    ElseIf symv = 17 Then
                        rep = GetBits(br, 3) + 3
                        For ri = 1 To rep
                            If idx < nLit Then
                                clLit(idx) = 0
                            Else
                                clDist(idx - nLit) = 0
                            End If
                            idx = idx + 1
                        Next
                    ElseIf symv = 18 Then
                        rep = GetBits(br, 7) + 11
                        For ri = 1 To rep
                            If idx < nLit Then
                                clLit(idx) = 0
                            Else
                                clDist(idx - nLit) = 0
                            End If
                            idx = idx + 1
                        Next
                    End If
                Loop
            End If

            Dim maxLit As Long, maxDist As Long
            maxLit = MaxCodeLen(clLit, nLit)
            maxDist = MaxCodeLen(clDist, nDist)
            If maxLit = 0 Then maxLit = 1
            If maxDist = 0 Then maxDist = 1
            Dim litSym() As Long, litLng() As Long
            Dim distSym() As Long, distLng() As Long
            BuildTable clLit, nLit, maxLit, litSym, litLng
            BuildTable clDist, nDist, maxDist, distSym, distLng

            Dim doneBlock As Boolean
            doneBlock = False
            Do While Not doneBlock
                savedPos = br.pos
                savedBits = br.bitsLeft
                savedBuf = br.bitBuf
                codev = GetHuffCode(br, maxLit)
                br.pos = savedPos
                br.bitsLeft = savedBits
                br.bitBuf = savedBuf
                symv = litSym(codev)
                lenv = litLng(codev)
                If lenv = 0 Then GoTo Fail
                For t = 1 To lenv
                    GetBit br
                Next
                If symv < 256 Then
                    OutByte symv
                ElseIf symv = 256 Then
                    doneBlock = True
                Else
                    If symv > 285 Then GoTo Fail
                    Dim lcode As Long
                    lcode = symv - 257
                    Dim length As Long
                    length = LBase(lcode) + GetBits(br, LExtra(lcode))
                    savedPos = br.pos
                    savedBits = br.bitsLeft
                    savedBuf = br.bitBuf
                    codev = GetHuffCode(br, maxDist)
                    br.pos = savedPos
                    br.bitsLeft = savedBits
                    br.bitBuf = savedBuf
                    symv = distSym(codev)
                    lenv = distLng(codev)
                    If lenv = 0 Then GoTo Fail
                    For t = 1 To lenv
                        GetBit br
                    Next
                    If symv > 29 Then GoTo Fail
                    Dim dcode As Long
                    dcode = symv
                    Dim distance As Long
                    distance = DBase(dcode) + GetBits(br, DExtra(dcode))
                    Dim i2 As Long
                    For i2 = 0 To length - 1
                        Dim srcIdx As Long
                        srcIdx = mOutLen - distance
                        OutByte mOut(srcIdx)
                    Next
                End If
            Loop
        Else
            GoTo Fail
        End If
    Loop While bfinal = 0

    GzipErrMsg = "No se pudo escribir el archivo de salida. Verifica la carpeta de destino."
    fn = FreeFile
    Open outp For Binary As #fn
    If mOutLen > 0 Then
        ReDim Preserve mOut(mOutLen - 1)
        Put #fn, , mOut
    End If
    Close #fn

    DecompressGzip = True
    Exit Function
Fail:
    If GzipErrMsg = "" Then GzipErrMsg = "No se pudo leer el archivo comprimido."
    On Error Resume Next
    Close
    DecompressGzip = False
End Function
