@echo off
setlocal
cd /d "%~dp0"

where java >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java no esta instalado o no esta agregado al PATH.
    echo Instala un JDK 17 o superior y vuelve a ejecutar este archivo.
    pause
    exit /b 1
)

where javac >nul 2>&1
if errorlevel 1 (
    echo ERROR: No se encontro javac. Se necesita un JDK, no solo un JRE.
    pause
    exit /b 1
)

for /f "tokens=2" %%V in ('javac -version 2^>^&1') do set "JDK_VERSION=%%V"
for /f "tokens=1 delims=." %%M in ("%JDK_VERSION%") do set "JDK_MAJOR=%%M"
if not defined JDK_MAJOR (
    echo ERROR: No se pudo determinar la version del JDK.
    pause
    exit /b 1
)
if %JDK_MAJOR% LSS 17 (
    echo ERROR: Se requiere JDK 17 o superior. Version encontrada: %JDK_VERSION%
    pause
    exit /b 1
)

if not exist ".env" (
    copy /Y ".env.example" ".env" >nul
    echo Se creo .env desde .env.example.
    echo Completa las contrasenas y DB_URL en el Bloc de notas.
    start /wait "Editar configuracion local" notepad.exe "%CD%\.env"
)

findstr /x /c:"DB_PASSWORD=" ".env" >nul
if not errorlevel 1 (
    echo ERROR: DB_PASSWORD esta vacia en .env.
    pause
    exit /b 1
)
findstr /c:"CambiaEstaClavePanaderia123" ".env" >nul
if not errorlevel 1 (
    echo ERROR: Reemplaza el valor de ejemplo DB_PASSWORD en .env.
    pause
    exit /b 1
)

if not exist "mvnw.cmd" (
    echo ERROR: No se encontro mvnw.cmd. Ejecuta este archivo desde una copia completa del proyecto.
    pause
    exit /b 1
)

echo Iniciando Panaderia. Oracle debe estar disponible y tener creado el esquema PANADERIA.PRODUCTOS.
call mvnw.cmd -B javafx:run
if errorlevel 1 (
    echo.
    echo La aplicacion no pudo iniciar. Revisa JDK, conexion Oracle y README.md.
    pause
    exit /b 1
)

endlocal
