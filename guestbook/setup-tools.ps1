# Downloads portable JDK 21 (Eclipse Temurin) and Apache Maven 3.9.11 into ..\..\tools
# (folder next to the repository, not inside it; no install, no admin)
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
$log = Join-Path $PSScriptRoot 'setup.log'
function Log($m) { $line = "$(Get-Date -Format HH:mm:ss) $m"; Write-Host $line; Add-Content -Path $log -Value $line -Encoding UTF8 }
Set-Content -Path $log -Value '' -Encoding UTF8
try {
    $repo  = Split-Path $PSScriptRoot -Parent
    $tools = Join-Path (Split-Path $repo -Parent) 'tools'
    New-Item -ItemType Directory -Force -Path $tools | Out-Null
    Log "Tools dir: $tools"

    if (-not (Get-ChildItem $tools -Directory -Filter 'jdk-21*' -ErrorAction SilentlyContinue)) {
        $zip = Join-Path $tools 'jdk21.zip'
        Log 'Downloading Temurin JDK 21...'
        Invoke-WebRequest -UseBasicParsing -Uri 'https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse?project=jdk' -OutFile $zip
        Log ("JDK zip: {0:N1} MB, extracting..." -f ((Get-Item $zip).Length / 1MB))
        tar.exe -xf $zip -C $tools
        if ($LASTEXITCODE -ne 0) { Expand-Archive -Path $zip -DestinationPath $tools -Force }
        Remove-Item $zip
    } else { Log 'JDK 21 already present' }

    $mvnDir = Join-Path $tools 'apache-maven-3.9.11'
    if (-not (Test-Path $mvnDir)) {
        $zip = Join-Path $tools 'maven.zip'
        Log 'Downloading Apache Maven 3.9.11...'
        Invoke-WebRequest -UseBasicParsing -Uri 'https://archive.apache.org/dist/maven/maven-3/3.9.11/binaries/apache-maven-3.9.11-bin.zip' -OutFile $zip
        Log ("Maven zip: {0:N1} MB, extracting..." -f ((Get-Item $zip).Length / 1MB))
        tar.exe -xf $zip -C $tools
        if ($LASTEXITCODE -ne 0) { Expand-Archive -Path $zip -DestinationPath $tools -Force }
        Remove-Item $zip
    } else { Log 'Maven already present' }

    $jdk = (Get-ChildItem $tools -Directory -Filter 'jdk-21*' | Select-Object -First 1).FullName
    Log "JAVA_HOME=$jdk"
    Log "MAVEN_HOME=$mvnDir"
    if (-not (Test-Path "$jdk\bin\java.exe")) { throw 'java.exe not found after extraction' }
    if (-not (Test-Path "$mvnDir\bin\mvn.cmd")) { throw 'mvn.cmd not found after extraction' }
    Log 'SETUP OK'
} catch {
    Log "SETUP FAILED: $($_.Exception.Message)"
}
