<#
.SYNOPSIS
    Compila NotasApp, ejecuta las pruebas y genera el JAR ejecutable en dist/.

.EXAMPLE
    .\construir.ps1              # compila, prueba y empaqueta
    .\construir.ps1 -SinPruebas  # omite las pruebas
    .\construir.ps1 -JavaDoc     # ademas genera la documentacion en docs/javadoc
#>
param(
    [switch]$SinPruebas,
    [switch]$JavaDoc
)

# Los errores se detectan con $LASTEXITCODE: en Windows PowerShell 5.1, 'Stop'
# convertiria en error cualquier aviso que javac o java escriban en stderr.
$ErrorActionPreference = 'Continue'
Set-Location $PSScriptRoot

# Localiza las herramientas del JDK (jar y javadoc no siempre estan en el PATH).
$javaHome = if ($env:JAVA_HOME) { $env:JAVA_HOME } else {
    $propiedades = cmd /c "java -XshowSettings:properties -version 2>&1"
    ($propiedades | Select-String 'java\.home\s*=\s*(.+)$').Matches[0].Groups[1].Value.Trim()
}
function Herramienta([string]$nombre) {
    $ruta = Join-Path $javaHome "bin\$nombre.exe"
    if (Test-Path $ruta) { return $ruta }
    return $nombre
}
$cmdJavac = Herramienta 'javac'
$cmdJar = Herramienta 'jar'
$cmdJavadoc = Herramienta 'javadoc'

function Invocar([string]$descripcion, [scriptblock]$comando) {
    Write-Host "==> $descripcion" -ForegroundColor Cyan
    & $comando
    if ($LASTEXITCODE -ne 0) { throw "Fallo: $descripcion (codigo $LASTEXITCODE)" }
}

$fuentes = (Get-ChildItem -Recurse -Filter *.java -Path src).FullName
$pruebas = (Get-ChildItem -Recurse -Filter *.java -Path test).FullName

if (Test-Path build) { Remove-Item build -Recurse -Force }

Invocar 'Compilando codigo fuente' {
    & $cmdJavac -encoding UTF-8 --release 17 -d build/classes $fuentes
}

if (-not $SinPruebas) {
    Invocar 'Compilando pruebas' {
        & $cmdJavac -encoding UTF-8 --release 17 -cp build/classes -d build/test $pruebas
    }
    Invocar 'Ejecutando pruebas' {
        java "-Dstdout.encoding=UTF-8" -cp "build/classes;build/test" prueba.EjecutarPruebas
    }
}

New-Item -ItemType Directory -Force -Path dist | Out-Null
Invocar 'Empaquetando dist/NotasApp.jar' {
    & $cmdJar --create --file dist/NotasApp.jar --main-class principal.NotasApp -C build/classes .
}

if ($JavaDoc) {
    Invocar 'Generando JavaDoc en docs/javadoc' {
        & $cmdJavadoc -quiet "-Xdoclint:all,-missing" -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 -private `
            -d docs/javadoc -windowtitle 'NotasApp' -doctitle 'NotasApp - Documentacion' $fuentes
    }
}

Write-Host "Listo. Ejecuta: java -jar dist/NotasApp.jar" -ForegroundColor Green
