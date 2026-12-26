@echo off
setlocal
set "VCVARS=C:\Program Files (x86)\Microsoft Visual Studio\2022\BuildTools\VC\Auxiliary\Build\vcvars64.bat"
if not exist "%VCVARS%" (
  echo No se encontro Visual Studio BuildTools.
  exit /b 1
)
call "%VCVARS%" >nul
cd /d "%~dp0"
rc /nologo /fo app.res app.rc
if errorlevel 1 exit /b 1
cl /nologo /utf-8 /O2 /MT /EHsc /DUNICODE /D_UNICODE /W3 main.cpp gzip.cpp app.res /link /SUBSYSTEM:WINDOWS /OUT:DescomprimirSalvas.exe user32.lib gdi32.lib gdiplus.lib shell32.lib comdlg32.lib dwmapi.lib
if errorlevel 1 exit /b 1
del /q main.obj gzip.obj app.res >nul 2>nul
echo Compilacion exitosa: DescomprimirSalvas.exe
