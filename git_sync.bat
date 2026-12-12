@echo off
rem Autori: MartinRaSt, Claude
rem Synchronizace s GitHubem: stahne zmeny ze serveru a odesle lokalni commity.
setlocal
cd /d "%~dp0"
title BYD Logger - Git sync

echo === Pulling from origin (rebase, local changes auto-stashed) ===
git pull --rebase --autostash
if errorlevel 1 (
    echo.
    echo ERROR: pull failed. Resolve the conflict, then run: git rebase --continue
    echo        or cancel it with: git rebase --abort
    pause
    exit /b 1
)

echo.
echo === Pushing local commits ===
git push
if errorlevel 1 (
    echo ERROR: push failed.
    pause
    exit /b 1
)

echo.
git status --short --branch
echo Sync done.
pause
