@echo off
rem Autori: MartinRaSt, Claude
rem Commit vsech zmen a push na GitHub.
rem Pouziti: git_commit_push.bat "commit message"   (bez parametru se zepta)
setlocal
cd /d "%~dp0"
title BYD Logger - Git commit and push

echo === Changes ===
git status --short
git add -A
git diff --cached --quiet
if not errorlevel 1 (
    echo Nothing to commit.
    goto push
)

set "MSG=%~1"
if "%MSG%"=="" set /p "MSG=Commit message: "
if "%MSG%"=="" (
    echo ERROR: empty commit message, nothing committed.
    git reset -q
    pause
    exit /b 1
)

git commit -m "%MSG%"
if errorlevel 1 (
    echo ERROR: commit failed.
    pause
    exit /b 1
)

:push
echo.
echo === Pulling from origin before push ===
git pull --rebase
if errorlevel 1 (
    echo ERROR: pull failed. Resolve the conflict, then run: git rebase --continue
    pause
    exit /b 1
)
echo.
echo === Pushing ===
git push
if errorlevel 1 (
    echo ERROR: push failed.
    pause
    exit /b 1
)
echo Commit and push done.
pause
