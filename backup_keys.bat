@echo off
rem Autori: MartinRaSt, Claude
rem Zaloha podpisovych klicu (debug.keystore + slozka KeyStore) do zvolene slozky.
rem Pouziti: backup_keys.bat "E:\Zaloha"   (bez parametru se zepta)
setlocal enabledelayedexpansion
cd /d "%~dp0"
title BYD Logger - Signing key backup

set "DEBUG_KEY=%USERPROFILE%\.android\debug.keystore"
set "PROJECT_KEYS=%~dp0KeyStore"

set "TARGET=%~1"
if "%TARGET%"=="" set /p "TARGET=Backup folder (e.g. E:\Backup or G:\My Drive): "
if "%TARGET%"=="" (
    echo ERROR: no target folder given.
    goto fail
)
if not exist "%TARGET%\" (
    echo ERROR: target folder does not exist: %TARGET%
    goto fail
)
if not exist "%DEBUG_KEY%" (
    echo ERROR: debug key not found: %DEBUG_KEY%
    goto fail
)

for /f %%D in ('powershell -NoProfile -Command "Get-Date -Format yyyy-MM-dd_HHmm"') do set "STAMP=%%D"
set "DEST=%TARGET%\BYD_keys_%STAMP%"
mkdir "%DEST%" || goto fail

echo === Copying debug.keystore ===
copy /y "%DEBUG_KEY%" "%DEST%\debug.keystore" > nul || goto fail
fc /b "%DEBUG_KEY%" "%DEST%\debug.keystore" > nul || (
    echo ERROR: copy of debug.keystore differs from the original.
    goto fail
)
echo OK  debug.keystore

if exist "%PROJECT_KEYS%\" (
    echo === Copying project KeyStore folder ===
    xcopy /e /i /q /y "%PROJECT_KEYS%" "%DEST%\KeyStore" > nul || goto fail
    for /r "%PROJECT_KEYS%" %%F in (*) do (
        set "REL=%%F"
        set "REL=!REL:%PROJECT_KEYS%=!"
        fc /b "%%F" "%DEST%\KeyStore!REL!" > nul || (
            echo ERROR: copy differs: %%F
            goto fail
        )
        echo OK  KeyStore!REL!
    )
)

(
    echo BYD Logger signing keys, backup %STAMP%
    echo.
    echo debug.keystore  -^> restore to %%USERPROFILE%%\.android\debug.keystore
    echo                    store/key password: android, alias: androiddebugkey
    echo KeyStore\       -^> restore to the project folder KeyStore\
    echo.
    echo Without debug.keystore the app on the phone cannot be updated
    echo without uninstalling it, which deletes all its data.
) > "%DEST%\README.txt"

echo.
echo Backup done and verified: %DEST%
pause
exit /b 0

:fail
pause
exit /b 1
