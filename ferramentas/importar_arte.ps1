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
$idsComArte = @{}   # ids que ainda têm PNG de origem em arte\Personagens
foreach ($arq in Get-ChildItem $origem -Filter *.png) {
    if ($arq.Name -notmatch '^(\d+)') {
        Write-Host "IGNORADO  $($arq.Name): o nome precisa comecar com o numero da carta (ex.: 03_goblin.png)" -ForegroundColor Yellow
        continue
    }
    $id = [int]$Matches[1]
    $idsComArte[$id] = $true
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

# Imagens da interface: arte\modelo\<origem>  ->  assets\interface\<destino>
$interface = @{ "Fundo_Menu.png" = "fundo_menu.png"; "Botao_124X24.png" = "botao.png"; "Engrenagem.png" = "engrenagem.png"; "Tela_Cheia.png" = "tela_cheia.png"; "Fechar.png" = "fechar.png"; "Sair.png" = "sair.png" }
$destinoInterface = Join-Path $raiz "assets\interface"
New-Item -ItemType Directory -Force $destinoInterface | Out-Null
# Se o arquivo de assets estiver DIFERENTE do modelo, ele é guardado em arte\modelo\_substituidos antes de ser
# sobrescrito (acontece quando a arte nova foi salva direto em assets e o modelo ficou para trás; assim dá para
# recuperar). Arquivos iguais não geram cópia.
$backupInterface = Join-Path $raiz "arte\modelo\_substituidos"
foreach ($origemInterface in $interface.Keys) {
    $arquivo = Join-Path $raiz "arte\modelo\$origemInterface"
    if (Test-Path $arquivo) {
        $destinoDoArquivo = Join-Path $destinoInterface $interface[$origemInterface]
        if ((Test-Path $destinoDoArquivo) -and ((Get-FileHash $arquivo).Hash -ne (Get-FileHash $destinoDoArquivo).Hash)) {
            New-Item -ItemType Directory -Force $backupInterface | Out-Null
            Copy-Item $destinoDoArquivo (Join-Path $backupInterface $interface[$origemInterface]) -Force
            Write-Host ("GUARDADO  interface\{0} era diferente do modelo; copia em arte\modelo\_substituidos" -f $interface[$origemInterface]) -ForegroundColor Yellow
        }
        Copy-Item $arquivo $destinoDoArquivo -Force
        Write-Host ("OK        {0}  ->  interface\{1}" -f $origemInterface, $interface[$origemInterface]) -ForegroundColor Green
    }
}

# Retratos antigos cujo PNG de origem foi apagado também saem de assets (senão a carta continuaria com a arte velha)
$removidos = 0
foreach ($arq in Get-ChildItem $destino -Filter *.png) {
    if ($arq.BaseName -match '^\d+$' -and -not $idsComArte.ContainsKey([int]$arq.BaseName)) {
        Remove-Item $arq.FullName
        Write-Host "REMOVIDO  $($arq.Name): nao existe mais arquivo de origem em arte\Personagens" -ForegroundColor Cyan
        $removidos++
    }
}
Write-Host ""
if ($removidos -gt 0) { Write-Host "$removidos retrato(s) antigo(s) removido(s)." }
Write-Host "$importados retrato(s) importado(s). Agora rode o jogo (rodar_jogo.bat)."
