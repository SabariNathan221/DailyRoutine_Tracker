$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (-not $env:JAVA_HOME) {
    $jbr = Join-Path $env:ProgramFiles 'Android\Android Studio\jbr'
    if (Test-Path "$jbr\bin\java.exe") { $env:JAVA_HOME = $jbr }
}
if ($env:JAVA_HOME) { $env:Path = "$env:JAVA_HOME\bin;$env:Path" }
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Install Android Studio or JDK 17/21, then retry.' }
if (Test-Path '.\gradle\wrapper\gradle-wrapper.jar') { Write-Host 'Gradle wrapper already installed.'; exit 0 }
$cache = Join-Path $env:LOCALAPPDATA 'LevelUpBuild'
New-Item -ItemType Directory -Force $cache | Out-Null
$zip = Join-Path $cache 'gradle-8.9-bin.zip'
$dist = Join-Path $cache 'gradle-8.9'
if (-not (Test-Path "$dist\bin\gradle.bat")) {
    if (-not (Test-Path $zip)) {
        Write-Host 'Downloading official Gradle 8.9 distribution...'
        Invoke-WebRequest -UseBasicParsing 'https://services.gradle.org/distributions/gradle-8.9-bin.zip' -OutFile $zip
    }
    $expected = (Invoke-RestMethod 'https://services.gradle.org/distributions/gradle-8.9-bin.zip.sha256').Trim().ToLower()
    $actual = (Get-FileHash $zip -Algorithm SHA256).Hash.ToLower()
    if ($actual -ne $expected) { Remove-Item $zip; throw 'Gradle checksum mismatch. Run setup again.' }
    Expand-Archive $zip $cache -Force
}
# Generate the standard Gradle wrapper in a minimal temporary project, without configuring Android.
$temp = Join-Path $cache 'wrapper-bootstrap'
New-Item -ItemType Directory -Force $temp | Out-Null
Set-Content -Path "$temp\settings.gradle" -Value "rootProject.name = 'wrapper-bootstrap'" -Encoding ASCII
& "$dist\bin\gradle.bat" -p $temp wrapper --gradle-version 8.9 --distribution-type bin --no-validate-url
if ($LASTEXITCODE -ne 0) { throw 'Gradle wrapper generation failed.' }
Copy-Item "$temp\gradlew.bat" . -Force
Copy-Item "$temp\gradlew" . -Force
Copy-Item "$temp\gradle\wrapper\gradle-wrapper.jar" '.\gradle\wrapper\' -Force
Write-Host 'Setup complete. Open this folder in Android Studio, sync, and build APK.' -ForegroundColor Green

