# Ruta raíz del proyecto (asumiendo que ejecutas el script desde la carpeta raíz o ajustando la ruta)
$raiz = "C:\Users\jpedreira\IdeaProjects\secu-anglo-deploy"
$salida = Join-Path $raiz "secu_actual.txt"

# Si ya existe un archivo previo, lo borramos para empezar limpio
if (Test-Path $salida) {
    Remove-Item $salida
}

# Buscamos todos los archivos .java recursivamente y los unimos
Get-ChildItem -Path "$raiz\src" -Filter "*.java" -Recurse | ForEach-Object {
    "// =========================================" | Out-File -FilePath $salida -Append -Encoding utf8
    "// ARCHIVO: $($_.FullName)" | Out-File -FilePath $salida -Append -Encoding utf8
    "// =========================================" | Out-File -FilePath $salida -Append -Encoding utf8
    Get-Content $_.FullName | Out-File -FilePath $salida -Append -Encoding utf8
    "`n" | Out-File -FilePath $salida -Append -Encoding utf8
}

Write-Host "¡Listo! Todos los archivos .java se han unificado en: $salida" -ForegroundColor Green