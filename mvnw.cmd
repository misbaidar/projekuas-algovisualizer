@echo off
REM Peluncur Maven untuk cmd.exe / PowerShell: pakai mvn di PATH, atau cache wrapper.
where mvn >nul 2>nul
if %ERRORLEVEL%==0 (
    mvn %*
    exit /b %ERRORLEVEL%
)

for /d %%D in ("%USERPROFILE%\.m2\wrapper\dists\apache-maven-*") do (
    for /d %%H in ("%%D\*") do (
        if exist "%%H\bin\mvn.cmd" (
            call "%%H\bin\mvn.cmd" %*
            exit /b %ERRORLEVEL%
        )
    )
)

echo Maven tidak ditemukan. Pasang Maven lalu jalankan: mvn spring-boot:run
exit /b 1
