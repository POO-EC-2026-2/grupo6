@echo off
setlocal EnableExtensions DisableDelayedExpansion
rem Execute na raiz do repositorio. Compila fontes versionados em uma pasta nova.
if not exist "BibliotecaCultural\Main.java" (echo Execute na raiz do grupo6. & exit /b 2)
set "ROOT=%CD%"
set "JDK=C:\Program Files\BlueJ\jdk"
if not "%THEORIA_JDK%"=="" set "JDK=%THEORIA_JDK%"
if not exist "%JDK%\bin\javac.exe" (echo JDK nao encontrado. Defina THEORIA_JDK. & exit /b 2)
if "%~1"=="" (echo Informe uma pasta temporaria nova. & exit /b 2)
set "QA=%~f1"
if exist "%QA%" (echo A pasta de destino ja existe; escolha outra para nao misturar builds. & exit /b 2)
mkdir "%QA%\classes" || exit /b 2
set "LIBS=%ROOT%\BibliotecaCultural\+libs\*"
set "ARGFILE=%QA%\fontes.txt"
set "LOG=%QA%\compilacao.log"
git rev-parse HEAD > "%QA%\commit.txt" || exit /b 2
git status --short > "%QA%\status.txt"
rem Lista somente arquivos Java rastreados, inclusive alteracoes locais ainda nao commitadas.
for /f "delims=" %%F in ('git ls-files -- BibliotecaCultural') do if /i "%%~xF"==".java" >>"%ARGFILE%" echo "%%F"
if not exist "%ARGFILE%" (echo Nenhum fonte encontrado. & exit /b 2)
"%JDK%\bin\java.exe" --list-modules >"%QA%\modulos.txt" 2>&1
if errorlevel 1 (type "%QA%\modulos.txt" & exit /b 2)
findstr /b /c:"javafx.controls@" "%QA%\modulos.txt" >nul
if errorlevel 1 goto sdk
set "MODULES=javafx.controls"
findstr /b /c:"javafx.swing@" "%QA%\modulos.txt" >nul
if not errorlevel 1 set "MODULES=javafx.controls,javafx.swing"
"%JDK%\bin\javac.exe" -encoding UTF-8 -cp "%LIBS%" -d "%QA%\classes" --add-modules=%MODULES% @"%ARGFILE%" >"%LOG%" 2>&1
set "RC=%ERRORLEVEL%"
goto resultado
:sdk
set "FX=%PATH_TO_FX%"
if not "%FX%"=="" goto sdkvalidar
for /f "delims=" %%J in ('where /r "C:\Program Files\BlueJ" javafx-controls*.jar 2^>nul') do if not defined FX set "FX=%%~dpJ"
if defined FX goto sdkvalidar
for /f "delims=" %%J in ('where /r "C:\Program Files\BlueJ" javafx.controls*.jar 2^>nul') do if not defined FX set "FX=%%~dpJ"
:sdkvalidar
if not defined FX (echo JavaFX nao encontrado. Defina PATH_TO_FX para a pasta lib do SDK. & exit /b 2)
rem Remove a barra final para evitar ambiguidade de aspas na linha de comando Windows.
for %%D in ("%FX%\.") do set "FX=%%~fD"
set "MODULES=javafx.controls"
if exist "%FX%\javafx.swing*.jar" set "MODULES=javafx.controls,javafx.swing"
if exist "%FX%\javafx-swing*.jar" set "MODULES=javafx.controls,javafx.swing"
"%JDK%\bin\javac.exe" -encoding UTF-8 -cp "%LIBS%" -d "%QA%\classes" --module-path "%FX%" --add-modules=%MODULES% @"%ARGFILE%" >"%LOG%" 2>&1
set "RC=%ERRORLEVEL%"
:resultado
type "%LOG%"
echo Codigo de saida do javac: %RC%
echo Pasta de compilacao: %QA%
exit /b %RC%
