@echo off
cd /d "C:\Users\kakyc\Desktop\UnInventAPK\tools\DescomprimirSalvas"
"C:\Program Files (x86)\Microsoft Visual Studio\VB98\vb6.exe" /MAKE "DescomprimirSalvas.vbp" /OUT "build.log"
echo EXITCODE=%ERRORLEVEL%
