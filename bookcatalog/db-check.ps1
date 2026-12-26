# Lab 11: runs db-check.sql against the Render PostgreSQL. Called from db-check.bat (after db.local.bat).
# Prints only the host and database name - never the password.
$psql = $env:PSQL
$url = "$env:DATABASE_URL".Trim().Trim('"').Trim()
if (-not $url) { Write-Output 'DATABASE_URL is empty - check db.local.bat'; exit 1 }
if ($url -notmatch '^postgres(ql)?://') {
    Write-Output ('DATABASE_URL must start with postgresql:// (now it starts with "' + $url.Substring(0, [Math]::Min(12, $url.Length)) + '")')
    exit 1
}
$uri = [Uri]$url
Write-Output ("Host: {0}  Database: {1}" -f $uri.Host, $uri.AbsolutePath.TrimStart('/'))
if ($uri.Host -notlike '*.render.com') {
    Write-Output 'Warning: this is not the External Database URL (host must end with .render.com)'
}
& $psql -X -f db-check.sql $url
