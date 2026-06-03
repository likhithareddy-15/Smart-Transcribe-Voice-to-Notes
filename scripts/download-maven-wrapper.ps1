# Download maven-wrapper.jar into .mvn/wrapper/ using wrapperUrl in maven-wrapper.properties
# Determine project root (parent of the scripts folder)
$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
$projRoot = Resolve-Path (Join-Path $scriptDir "..")
$propsPath = Join-Path $projRoot ".mvn\wrapper\maven-wrapper.properties"
if (-Not (Test-Path $propsPath)) { Write-Error "maven-wrapper.properties not found at $propsPath"; exit 1 }
$props = Get-Content $propsPath | ForEach-Object { $_.Trim() } | Where-Object { $_ -and -not $_.StartsWith('#') }
$wrapperUrl = ($props | Where-Object { $_ -like 'wrapperUrl=*' }) -replace 'wrapperUrl=',''
if (-Not $wrapperUrl) { Write-Error 'wrapperUrl property not found'; exit 1 }
$destDir = Join-Path $projRoot ".mvn\wrapper"
if (-Not (Test-Path $destDir)) { New-Item -ItemType Directory -Path $destDir | Out-Null }
$dest = Join-Path $destDir "maven-wrapper.jar"
Write-Host "Downloading wrapper jar from $wrapperUrl to $dest"
Invoke-WebRequest -Uri $wrapperUrl -OutFile $dest -UseBasicParsing
Write-Host "Downloaded to $dest"; exit 0
