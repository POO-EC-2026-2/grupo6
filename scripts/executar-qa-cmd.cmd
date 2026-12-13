@echo off
setlocal EnableExtensions DisableDelayedExpansion
rem Execute from the repository root with the QA build directory as argument.
set "ROOT=%CD%"
set "JAVA=C:\Program Files\BlueJ\jdk\bin\java.exe"
if not exist "%JAVA%" (echo Java do BlueJ nao encontrado. & exit /b 2)
if not exist "%ROOT%\BibliotecaCultural\+libs\gson-2.13.2.jar" (echo Execute na raiz do grupo6. & exit /b 2)
if "%~1"=="" (echo Informe a pasta temporaria que contem classes. & exit /b 2)
set "QA=%~f1"
if not exist "%QA%\classes\tests\TesteIdiomasCatalogo.class" (echo Classes compiladas nao encontradas. & exit /b 2)
set "CP=%QA%\classes;%ROOT%\BibliotecaCultural\+libs\*"
set "OUT=%QA%\cmd-%RANDOM%-%RANDOM%"
mkdir "%OUT%" || exit /b 2
set "REPORT=%OUT%\RESULTADOS_LOTE_ETAPA2.md"
>"%REPORT%" echo # Theoria - QA Etapa 2
>>"%REPORT%" echo.
>>"%REPORT%" echo Data da execucao: %DATE% %TIME%
>>"%REPORT%" echo Classes reutilizadas: %QA%\classes
>>"%REPORT%" echo HEAD atual do repositorio ^(conferir se corresponde a compilacao^):
 git rev-parse HEAD >>"%REPORT%" 2>nul
>>"%REPORT%" echo.
>>"%REPORT%" echo Codigo 0 significa termino normal; conferir as assercoes e logs antes de declarar aprovacao.
>>"%REPORT%" echo.
set /a TOTAL=0,OK=0,FALHAS=0
if /i "%~2"=="-TodosLocais" goto todos
if /i "%~2"=="-Online" goto online
if not "%~2"=="" (echo Modo desconhecido. & exit /b 2)
for %%T in (TesteInicializacaoBanco TesteIntegracao TesteBibliotecaController TesteIntegracaoFilaReservas TesteRollbackTransacao TesteValidacoesReserva TesteIdiomasCatalogo) do call :teste %%T
 goto fim
:todos
for %%F in ("%QA%\classes\tests\Teste*.class") do call :local "%%~nF"
goto fim
:online
for %%T in (TesteCatalogo TesteEdicoes TesteOpenLibrary) do call :teste %%T
goto fim
:local
set "N=%~1"
if not "%N:$=%"=="%N%" exit /b 0
for %%X in (TesteCatalogo TesteEdicoes TesteOpenLibrary TesteTemas) do if /i "%N%"=="%%X" exit /b 0
rem Only classes that declare a public main method in the source.
if not exist "%ROOT%\BibliotecaCultural\tests\%N%.java" exit /b 0
findstr /r /c:"public[ ]*static[ ]*void[ ]*main" "%ROOT%\BibliotecaCultural\tests\%N%.java" >nul || exit /b 0
findstr /i /c:"import javafx." /c:"javafx.application." "%ROOT%\BibliotecaCultural\tests\%N%.java" >nul && exit /b 0
call :teste %N%
exit /b 0
:teste
set "NAME=%~1"
set /a TOTAL+=1
mkdir "%OUT%\%NAME%" || exit /b 2
pushd "%OUT%\%NAME%" || exit /b 2
"%JAVA%" -ea -cp "%CP%" tests.%NAME% >"%OUT%\%NAME%.log" 2>&1
set "CODE=%ERRORLEVEL%"
popd
if "%CODE%"=="0" (set /a OK+=1) else (set /a FALHAS+=1)
echo %NAME% : %CODE%
>>"%REPORT%" echo - %NAME%: codigo %CODE% - [%NAME%.log]^(%NAME%.log^)
exit /b 0
:fim
>>"%REPORT%" echo.
>>"%REPORT%" echo Executados: %TOTAL%; saida zero: %OK%; saida diferente de zero: %FALHAS%.
echo Executados: %TOTAL%; saida zero: %OK%; falhas: %FALHAS%.
echo RESULTADO: %REPORT%
echo LOGS: %OUT%
if %FALHAS% GTR 0 exit /b 1
exit /b 0
