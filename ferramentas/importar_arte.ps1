# Importa os retratos de arte\Personagens para assets\cartas\retratos (nome final: NN.png).
# Regra: o nome do arquivo começa com o id da carta (veja assets\dados\cartas.csv).
# Exemplos: 03.png, 03_goblin.png, 3-goblin@1x.png
Add-Type -AssemblyName System.Drawing

$raiz = Resolve-Path (Join-Path $PSScriptRoot "..")
$origem = Join-Path $raiz "arte\Personagens"
$destino = Join-Path $raiz "assets\cartas\retratos"
New-Item -ItemType Directory -Force $destino | Out-Null

# nomes das cartas, para mostrar no resumo
$nomes = @{}
Get-Content (Join-Path $raiz "assets\dados\cartas.csv") -Encoding UTF8 | ForEach-Object {
    $p = $_.Trim().Split(";")
    if ($p.Length -ge 2 -and $p[0] -match '^\d+$') { $nomes[[int]$p[0]] = $p[1] }
}

$importados = 0
foreach ($arq in Get-ChildItem $origem -Filter *.png) {
    if ($arq.Name -notmatch '^(\d+)') {
        Write-Host "IGNORADO  $($arq.Name): o nome precisa comecar com o numero da carta (ex.: 03_goblin.png)" -ForegroundColor Yellow
        continue
    }
    $id = [int]$Matches[1]
    if (-not $nomes.ContainsKey($id)) {
        Write-Host "IGNORADO  $($arq.Name): nao existe carta com id $id no cartas.csv" -ForegroundColor Yellow
        continue
    }
    $img = [System.Drawing.Image]::FromFile($arq.FullName)
    $largura = $img.Width; $altura = $img.Height
    $img.Dispose()
    if ($largura -ne 32 -or $altura -ne 32) {
        Write-Host "IGNORADO  $($arq.Name): tem ${largura}x${altura}, o retrato precisa ter 32x32" -ForegroundColor Red
        continue
    }
    $final = Join-Path $destino ("{0:00}.png" -f $id)
    Copy-Item $arq.FullName $final -Force
    Write-Host ("OK        {0}  ->  carta {1:00} ({2})" -f $arq.Name, $id, $nomes[$id]) -ForegroundColor Green
    $importados++
}
Write-Host ""
Write-Host "$importados retrato(s) importado(s). Agora rode o jogo (rodar_jogo.bat)."
