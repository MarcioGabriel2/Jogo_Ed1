# Gera dois tipos de ícone (ferramenta de apoio, não faz parte do jogo):
#  1) Ícone da janela do jogo (barra de tarefas etc.): o retrato do Fantasma (carta 06) ampliado em 16, 32, 64 e 128 px
#     -> assets\icones\iconeNN.png (sempre regenerado; se o retrato do Fantasma mudar, rode de novo)
#  2) Ícones PROVISÓRIOS de interface (engrenagem e tela cheia, 24x24) -> assets\interface\
#     (só criados se ainda não existirem; quando você desenhar os definitivos, coloque-os em arte\modelo e rode importar_arte.bat)
Add-Type -AssemblyName System.Drawing
$raiz = Resolve-Path (Join-Path $PSScriptRoot "..")

# ---------------------------------------------------------------- 1) ícone da janela
$pastaIcones = Join-Path $raiz "assets\icones"
New-Item -ItemType Directory -Force $pastaIcones | Out-Null
$origem = [System.Drawing.Bitmap]::FromFile((Join-Path $raiz "assets\cartas\retratos\06.png"))
foreach ($tamanho in 16, 32, 64, 128) {
    $bmp = New-Object System.Drawing.Bitmap $tamanho, $tamanho, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    # ampliações inteiras ficam nítidas; o 16 (redução) usa suavização
    if ($tamanho -lt 32) { $g.InterpolationMode = 'HighQualityBicubic' } else { $g.InterpolationMode = 'NearestNeighbor' }
    $g.PixelOffsetMode = 'Half'
    $g.SmoothingMode = 'None'
    $g.Clear([System.Drawing.Color]::Transparent)
    $g.DrawImage($origem, 0, 0, $tamanho, $tamanho)
    $g.Dispose()
    $bmp.Save((Join-Path $pastaIcones "icone$tamanho.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Host "OK  assets\icones\icone$tamanho.png"
}
$origem.Dispose()

# ---------------------------------------------------------------- 2) ícones provisórios
$N = 24
$contorno = [System.Drawing.Color]::FromArgb(255, 0x18, 0x14, 0x25)
$luz = [System.Drawing.Color]::FromArgb(255, 0xc0, 0xcb, 0xdc)
$sombra = [System.Drawing.Color]::FromArgb(255, 0x8b, 0x9b, 0xb4)

# Pinta uma máscara (true = tem desenho): borda de 1 px escura, miolo claro, 1 px de sombra embaixo.
function Salvar-Mascara($mascara, $arquivo) {
    $bmp = New-Object System.Drawing.Bitmap $N, $N, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    for ($y = 0; $y -lt $N; $y++) {
        for ($x = 0; $x -lt $N; $x++) {
            if (-not $mascara[$y, $x]) { continue }
            $fora = $false
            foreach ($d in @(@(1, 0), @(-1, 0), @(0, 1), @(0, -1))) {
                $vx = $x + $d[0]; $vy = $y + $d[1]
                if ($vx -lt 0 -or $vy -lt 0 -or $vx -ge $N -or $vy -ge $N -or -not $mascara[$vy, $vx]) { $fora = $true }
            }
            if ($fora) { $cor = $contorno }
            elseif ($y + 2 -lt $N -and -not $mascara[($y + 2), $x]) { $cor = $sombra }
            else { $cor = $luz }
            $bmp.SetPixel($x, $y, $cor)
        }
    }
    $bmp.Save($arquivo, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

$pastaInterface = Join-Path $raiz "assets\interface"
New-Item -ItemType Directory -Force $pastaInterface | Out-Null

# engrenagem: corpo redondo com 8 dentes e furo no meio
$engrenagem = Join-Path $pastaInterface "engrenagem.png"
if (-not (Test-Path $engrenagem)) {
    $m = New-Object 'bool[,]' $N, $N
    $quarto = [Math]::PI / 4
    for ($y = 0; $y -lt $N; $y++) {
        for ($x = 0; $x -lt $N; $x++) {
            $dx = $x - 11.5; $dy = $y - 11.5
            $r = [Math]::Sqrt($dx * $dx + $dy * $dy)
            $a = ([Math]::Atan2($dy, $dx) + 2 * [Math]::PI) % $quarto
            $distanciaDoDente = [Math]::Min($a, $quarto - $a)
            $corpo = $r -le 8.6
            $dente = ($distanciaDoDente -lt 0.30) -and ($r -le 11.3)
            $m[$y, $x] = (($corpo -or $dente) -and ($r -ge 3.8))
        }
    }
    Salvar-Mascara $m $engrenagem
    Write-Host "OK  assets\interface\engrenagem.png (provisorio)"
}

# tela cheia: quatro cantoneiras
$telaCheia = Join-Path $pastaInterface "tela_cheia.png"
if (-not (Test-Path $telaCheia)) {
    $m = New-Object 'bool[,]' $N, $N
    $espessura = 4; $braco = 9; $margem = 2
    for ($y = 0; $y -lt $N; $y++) {
        for ($x = 0; $x -lt $N; $x++) {
            $xm = [Math]::Min($x, $N - 1 - $x); $ym = [Math]::Min($y, $N - 1 - $y)   # espelha para o canto superior esquerdo
            $horizontal = ($ym -ge $margem -and $ym -lt $margem + $espessura -and $xm -ge $margem -and $xm -lt $margem + $braco)
            $vertical = ($xm -ge $margem -and $xm -lt $margem + $espessura -and $ym -ge $margem -and $ym -lt $margem + $braco)
            $m[$y, $x] = ($horizontal -or $vertical)
        }
    }
    Salvar-Mascara $m $telaCheia
    Write-Host "OK  assets\interface\tela_cheia.png (provisorio)"
}

# fechar: um X feito de duas diagonais grossas
$fechar = Join-Path $pastaInterface "fechar.png"
if (-not (Test-Path $fechar)) {
    $m = New-Object 'bool[,]' $N, $N
    for ($y = 0; $y -lt $N; $y++) {
        for ($x = 0; $x -lt $N; $x++) {
            $dentro = ($x -ge 3 -and $x -le $N - 4 -and $y -ge 3 -and $y -le $N - 4)
            $diagonal = ([Math]::Abs($x - $y) -le 2) -or ([Math]::Abs($x + $y - ($N - 1)) -le 2)
            $m[$y, $x] = ($dentro -and $diagonal)
        }
    }
    Salvar-Mascara $m $fechar
    Write-Host "OK  assets\interface\fechar.png (provisorio)"
}

# sair do jogo: seta para a esquerda (diferente do X, que só volta de uma tela)
$sair = Join-Path $pastaInterface "sair.png"
if (-not (Test-Path $sair)) {
    $m = New-Object 'bool[,]' $N, $N
    for ($y = 0; $y -lt $N; $y++) {
        for ($x = 0; $x -lt $N; $x++) {
            $dy = [Math]::Abs($y - 11.5)
            $cabeca = ($x -ge 2 -and $x -le 11 -and $dy -le ($x - 2) * 1.1 + 0.5)
            $haste = ($x -ge 10 -and $x -le 21 -and $dy -le 2.5)
            $m[$y, $x] = ($cabeca -or $haste)
        }
    }
    Salvar-Mascara $m $sair
    Write-Host "OK  assets\interface\sair.png (provisorio)"
}
