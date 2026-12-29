param([switch]$Dev)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
try {
    $wrapper = if ($env:OS -eq 'Windows_NT') { './gradlew.bat' } else { './gradlew' }
    $npm = if ($env:OS -eq 'Windows_NT') { 'npm.cmd' } else { 'npm' }
    & $wrapper :docs:extractDocsApi :docs:wasmJsBrowserDistribution --no-configuration-cache --console=plain --max-workers=2
    if ($LASTEXITCODE) { throw 'Compose Wasm build failed' }
    $wasm = 'docs/build/dist/wasmJs/productionExecutable'
    foreach ($file in 'index.html','docs.js','*.wasm') {
        if (!(Test-Path "$wasm/$file")) { throw "Missing demo asset: $file" }
    }
    $dest = Join-Path $root 'docs-site/public/compose'
    New-Item -ItemType Directory -Path $dest -Force | Out-Null
    if ((Resolve-Path -LiteralPath $dest).Path -ne [IO.Path]::GetFullPath($dest)) { throw 'Unexpected demo output path' }
    Get-ChildItem -LiteralPath $dest -Force | Remove-Item -Recurse -Force
    Copy-Item "$wasm/*" -Destination $dest -Recurse -Force
    $docsJsHash = (Get-FileHash -LiteralPath (Join-Path $dest 'docs.js') -Algorithm SHA256).Hash.Substring(0, 8).ToLowerInvariant()
    $indexPath = Join-Path $dest 'index.html'
    $indexHtml = [IO.File]::ReadAllText($indexPath, [Text.UTF8Encoding]::new($false))
    $indexHtml = $indexHtml.Replace('src="docs.js"', "src=""docs.js?v=$docsJsHash""").Replace('href="styles.css"', "href=""styles.css?v=$docsJsHash""")
    [IO.File]::WriteAllText($indexPath, $indexHtml, [Text.UTF8Encoding]::new($false))
    Set-Location docs-site
    if (!$Dev -or !(Test-Path node_modules)) {
        & $npm ci --no-audit --no-fund
        if ($LASTEXITCODE) { throw 'npm ci failed' }
    }
    node generate-api.mjs
    if ($LASTEXITCODE) { throw 'API generation failed' }
    $action = if ($Dev) { 'dev' } else { 'build' }
    & $npm run $action
    if ($LASTEXITCODE) { throw "Astro $action failed" }
} finally { Pop-Location }
