# Lab 11: portable psql (PostgreSQL client) in ..\..\tools\pgsql - next to the JDK and Maven, outside the repository.
# Downloads the official EDB "binaries" zip of PostgreSQL 18 for Windows x64 (~300 MB) and keeps only the bin folder.
$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
$tools = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..\..\tools'))
$target = Join-Path $tools 'pgsql'
$psql = Join-Path $target 'bin\psql.exe'
if (Test-Path $psql) {
    Write-Output "psql already installed: $psql"
    & $psql --version
    exit 0
}
New-Item -ItemType Directory -Force -Path $tools | Out-Null
$zip = Join-Path $tools 'pgsql-binaries.zip'
# EDB download page: https://www.enterprisedb.com/download-postgresql-binaries (PostgreSQL 18.7, Windows x86-64)
$url = 'https://sbp.enterprisedb.com/getfile.jsp?fileid=1260824'
Write-Output "Downloading $url"
Write-Output "to $zip (about 300 MB, may take a few minutes)..."
Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing
Write-Output ("Downloaded {0:N0} MB" -f ((Get-Item $zip).Length / 1MB))
Write-Output "Extracting pgsql\bin ..."
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive = [IO.Compression.ZipFile]::OpenRead($zip)
try {
    foreach ($entry in $archive.Entries) {
        if ($entry.FullName -like 'pgsql/bin/*' -and $entry.Name) {
            $dest = Join-Path $target ($entry.FullName.Substring('pgsql/'.Length) -replace '/', '\')
            New-Item -ItemType Directory -Force -Path (Split-Path $dest) | Out-Null
            [IO.Compression.ZipFileExtensions]::ExtractToFile($entry, $dest, $true)
        }
    }
} finally {
    $archive.Dispose()
}
Remove-Item $zip
& $psql --version
Write-Output "OK: $psql"
