$ErrorActionPreference = "Stop"

$projectRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$sourceStatic = Join-Path $projectRoot "src\main\resources\static"
$targetStatic = Join-Path $projectRoot "target\classes\static"

function Sync-StaticFiles {
    $sourceFiles = Get-ChildItem -LiteralPath $sourceStatic -Recurse -File
    $sourcePaths = @{}

    $sourceFiles | ForEach-Object {
        $sourceFile = $_
        $relativePath = $sourceFile.FullName.Substring($sourceStatic.Length).TrimStart('\')
        $destinationFile = Join-Path $targetStatic $relativePath
        $destinationDirectory = Split-Path -Parent $destinationFile
        $sourcePaths[$relativePath] = $true

        $needsCopy = -not (Test-Path -LiteralPath $destinationFile -PathType Leaf)
        if (-not $needsCopy) {
            $destination = Get-Item -LiteralPath $destinationFile
            $needsCopy = $sourceFile.Length -ne $destination.Length `
                -or $sourceFile.LastWriteTimeUtc -gt $destination.LastWriteTimeUtc
        }

        if ($needsCopy) {
            New-Item -ItemType Directory -Path $destinationDirectory -Force | Out-Null
            Copy-Item -LiteralPath $sourceFile.FullName -Destination $destinationFile -Force
            Write-Host "Live update: $relativePath"
        }
    }

    Get-ChildItem -LiteralPath $targetStatic -Recurse -File -ErrorAction SilentlyContinue |
        ForEach-Object {
            $relativePath = $_.FullName.Substring($targetStatic.Length).TrimStart('\')
            if (-not $sourcePaths.ContainsKey($relativePath)) {
                Remove-Item -LiteralPath $_.FullName -Force
                Write-Host "Live delete: $relativePath"
            }
        }
}

New-Item -ItemType Directory -Path $targetStatic -Force | Out-Null
Sync-StaticFiles

Write-Host "Watching frontend files in $sourceStatic"
Write-Host "Starting Spring Boot..."

$server = $null

try {
    $server = Start-Process `
        -FilePath ".\mvnw.cmd" `
        -ArgumentList "spring-boot:run" `
        -WorkingDirectory $projectRoot `
        -PassThru `
        -NoNewWindow

    while (-not $server.HasExited) {
        Sync-StaticFiles
        Start-Sleep -Milliseconds 500
    }
}
finally {
    if ($null -ne $server -and -not $server.HasExited) {
        Stop-Process -Id $server.Id -Force
    }
}
