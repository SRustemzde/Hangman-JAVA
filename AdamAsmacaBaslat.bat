@echo off
title Adam Asmaca
cd /d "%~dp0"

:: Sinif dosyalarinin bulundugu klasor (sondaki \ kaldirilir)
set "PROJE_DIR=%~dp0"
if "%PROJE_DIR:~-1%"=="\" set "PROJE_DIR=%PROJE_DIR:~0,-1%"

set "JAVA_EXE="

:: ------------------------------------------------------------------
:: 1. JAVA_HOME ortam degiskeni
:: ------------------------------------------------------------------
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" (
        set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
        goto CALISTIR
    )
)

:: ------------------------------------------------------------------
:: 2. Sistem PATH'inde java var mi?
:: ------------------------------------------------------------------
where java >nul 2>&1
if %ERRORLEVEL% == 0 (
    set "JAVA_EXE=java"
    goto CALISTIR
)

:: ------------------------------------------------------------------
:: 3. Program Files - standart Oracle / OpenJDK / Adoptium / Corretto
:: ------------------------------------------------------------------
for /d %%i in (
    "C:\Program Files\Java\jdk*"
    "C:\Program Files\Java\jre*"
    "C:\Program Files\Eclipse Adoptium\*"
    "C:\Program Files\Microsoft\jdk*"
    "C:\Program Files\Amazon Corretto\*"
    "C:\Program Files (x86)\Java\jdk*"
    "C:\Program Files (x86)\Java\jre*"
) do (
    if exist "%%~i\bin\java.exe" (
        set "JAVA_EXE=%%~i\bin\java.exe"
        goto CALISTIR
    )
)

:: ------------------------------------------------------------------
:: 4. Registry'den kurulu JDK (Oracle kurulumu)
:: ------------------------------------------------------------------
for /f "tokens=1,2,*" %%a in ('reg query "HKLM\SOFTWARE\JavaSoft\JDK" /s /v JavaHome 2^>nul') do (
    if /i "%%a"=="JavaHome" (
        if exist "%%c\bin\java.exe" (
            set "JAVA_EXE=%%c\bin\java.exe"
            goto CALISTIR
        )
    )
)
for /f "tokens=1,2,*" %%a in ('reg query "HKLM\SOFTWARE\JavaSoft\Java Runtime Environment" /s /v JavaHome 2^>nul') do (
    if /i "%%a"=="JavaHome" (
        if exist "%%c\bin\java.exe" (
            set "JAVA_EXE=%%c\bin\java.exe"
            goto CALISTIR
        )
    )
)

:: ------------------------------------------------------------------
:: 5. Masaustu kok klasoru - dogrudan jdk* klasorler
:: ------------------------------------------------------------------
for /d %%i in ("%USERPROFILE%\Desktop\jdk*") do (
    if exist "%%~i\bin\java.exe" (
        set "JAVA_EXE=%%~i\bin\java.exe"
        goto CALISTIR
    )
)

:: ------------------------------------------------------------------
:: 6. Masaustu ALT klasorleri (ornek: Desktop\bosch\jdk-17.0.2)
:: ------------------------------------------------------------------
for /d %%i in ("%USERPROFILE%\Desktop\*") do (
    for /d %%j in ("%%~i\jdk*") do (
        if exist "%%~j\bin\java.exe" (
            set "JAVA_EXE=%%~j\bin\java.exe"
            goto CALISTIR
        )
    )
)

:: ------------------------------------------------------------------
:: 7. IDE bundled JDK (NetBeans, IntelliJ, Eclipse) - C D E suruculeri
:: ------------------------------------------------------------------
for %%D in (C D E F) do (
    if exist "%%D:\Apache NetBeans\jdk\bin\java.exe" (
        set "JAVA_EXE=%%D:\Apache NetBeans\jdk\bin\java.exe"
        goto CALISTIR
    )
    for /d %%i in ("%%D:\NetBeans*") do (
        if exist "%%~i\jdk\bin\java.exe" (
            set "JAVA_EXE=%%~i\jdk\bin\java.exe"
            goto CALISTIR
        )
    )
    for /d %%i in ("%%D:\JetBrains\*") do (
        if exist "%%~i\jbr\bin\java.exe" (
            set "JAVA_EXE=%%~i\jbr\bin\java.exe"
            goto CALISTIR
        )
    )
    for /d %%i in ("%%D:\IntelliJ*") do (
        if exist "%%~i\jbr\bin\java.exe" (
            set "JAVA_EXE=%%~i\jbr\bin\java.exe"
            goto CALISTIR
        )
    )
)

:: ------------------------------------------------------------------
:: Bulunamazsa hata
:: ------------------------------------------------------------------
echo.
echo  *** Java bulunamadi! ***
echo.
echo  Cozum:
echo   1. https://www.oracle.com/java/technologies/downloads/
echo      adresinden Java JDK 17 indirip kurun.
echo   2. JAVA_HOME ortam degiskenini ayarlayin veya
echo      java.exe konumunu sistem PATH'ine ekleyin.
echo.
pause
exit /b 1

:: ------------------------------------------------------------------
:CALISTIR
:: ------------------------------------------------------------------
:: Kaynak dosya var ama .class eksikse otomatik derle
if not exist "%PROJE_DIR%\AdamAsmaca.class" (
    echo  Derleniyor...
    set "JAVAC_EXE=%JAVA_EXE:java.exe=javac.exe%"
    if exist "%JAVAC_EXE%" (
        "%JAVAC_EXE%" -encoding UTF-8 -cp "%PROJE_DIR%" "%PROJE_DIR%\KelimeYoneticisi.java" "%PROJE_DIR%\SifreEkrani.java" "%PROJE_DIR%\OyunEkrani.java" "%PROJE_DIR%\AdamAsmaca.java"
        if %ERRORLEVEL% neq 0 (
            echo  Derleme basarisiz! Java kaynak dosyalarini kontrol edin.
            pause
            exit /b 1
        )
    )
)
start "" "%JAVA_EXE%" -cp "%PROJE_DIR%" AdamAsmaca
