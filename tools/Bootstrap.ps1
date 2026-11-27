$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
$zip = Join-Path $env:TEMP 'gradle-8.9-bin.zip'
Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-8.9-bin.zip' -OutFile $zip
$hash = (Invoke-RestMethod 'https://services.gradle.org/distributions/gradle-8.9-bin.zip.sha256').Trim()
if ((Get-FileHash $zip -Algorithm SHA256).Hash.ToLower() -ne $hash.ToLower()) { throw 'Gradle checksum mismatch' }
Expand-Archive $zip -DestinationPath $env:TEMP -Force
& "$env:TEMP\gradle-8.9\bin\gradle.bat" wrapper --gradle-version 8.9 --distribution-type bin
if ($LASTEXITCODE -ne 0) { throw 'Wrapper generation failed' }
