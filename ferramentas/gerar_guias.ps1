# Gera os guias de arte em arte\modelo\ (carta 80x70 e maquete da tela 640x360).
Add-Type -AssemblyName System.Drawing

$saida = Join-Path $PSScriptRoot "..\arte\modelo"
New-Item -ItemType Directory -Force $saida | Out-Null
$saida = (Resolve-Path $saida).Path

$W = 80; $H = 70

# pixel (x,y) está dentro de um triângulo W x H? (apontando para cima, ou invertido)
function DentroTri([int]$x, [int]$y, [bool]$cima) {
    $cx = $x + 0.5; $cy = $y + 0.5
    if (-not $cima) { $cy = $H - $cy }
    if ($cy -lt 0 -or $cy -gt $H) { return $false }
    return [math]::Abs($cx - $W / 2) -le ($cy / $H * ($W / 2))
}

# ---------- guia da carta (1x) ----------
$bmp = New-Object System.Drawing.Bitmap $W, $H, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$contorno = [System.Drawing.Color]::FromArgb(255, 60, 60, 60)
$miolo    = [System.Drawing.Color]::FromArgb(70, 255, 255, 255)
$caixa    = [System.Drawing.Color]::FromArgb(230, 0, 190, 255)    # retrato 32x32
$circulo  = [System.Drawing.Color]::FromArgb(230, 255, 210, 0)    # círculo inscrito
$numero   = [System.Drawing.Color]::FromArgb(230, 255, 0, 200)    # onde ficam os números

$cxc = $W / 2.0; $cyc = $H * 2.0 / 3.0                             # centro do triângulo
$raio = $W / (2 * [math]::Sqrt(3))                                 # raio do círculo inscrito
$bx0 = [int]($cxc - 16); $by0 = [int]($cyc - 16)                   # caixa 32x32 centrada

for ($y = 0; $y -lt $H; $y++) {
    for ($x = 0; $x -lt $W; $x++) {
        if (-not (DentroTri $x $y $true)) { continue }
        $borda = -not (DentroTri ($x - 1) $y $true) -or -not (DentroTri ($x + 1) $y $true) `
                 -or -not (DentroTri $x ($y - 1) $true) -or -not (DentroTri $x ($y + 1) $true)
        $bmp.SetPixel($x, $y, $(if ($borda) { $contorno } else { $miolo }))
    }
}
# círculo inscrito
for ($y = 0; $y -lt $H; $y++) { for ($x = 0; $x -lt $W; $x++) {
    $d = [math]::Sqrt([math]::Pow($x + 0.5 - $cxc, 2) + [math]::Pow($y + 0.5 - $cyc, 2))
    if ([math]::Abs($d - $raio) -lt 0.55) { $bmp.SetPixel($x, $y, $circulo) }
} }
# caixa do retrato
for ($i = 0; $i -lt 32; $i++) {
    $bmp.SetPixel($bx0 + $i, $by0, $caixa);        $bmp.SetPixel($bx0 + $i, $by0 + 31, $caixa)
    $bmp.SetPixel($bx0, $by0 + $i, $caixa);        $bmp.SetPixel($bx0 + 31, $by0 + $i, $caixa)
}
# zonas dos números (9x9), no meio de cada lado puxado 30% para o centro
$pontos = @(@(60, 35), @(40, 70), @(20, 35))
foreach ($p in $pontos) {
    $nx = [int]($p[0] + ($cxc - $p[0]) * 0.3); $ny = [int]($p[1] + ($cyc - $p[1]) * 0.3)
    for ($i = -4; $i -le 4; $i++) {
        foreach ($pt in @(@(($nx + $i), ($ny - 4)), @(($nx + $i), ($ny + 4)), @(($nx - 4), ($ny + $i)), @(($nx + 4), ($ny + $i)))) {
            if ($pt[0] -ge 0 -and $pt[0] -lt $W -and $pt[1] -ge 0 -and $pt[1] -lt $H) { $bmp.SetPixel($pt[0], $pt[1], $numero) }
        }
    }
}
$bmp.Save((Join-Path $saida "guia_carta_80x70.png"), [System.Drawing.Imaging.ImageFormat]::Png)

# versão ampliada 8x só para visualizar
$grande = New-Object System.Drawing.Bitmap ($W * 8), ($H * 8)
$g = [System.Drawing.Graphics]::FromImage($grande)
$g.Clear([System.Drawing.Color]::FromArgb(210, 184, 133))
$g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$g.DrawImage($bmp, 0, 0, $W * 8, $H * 8)
$grande.Save((Join-Path $saida "guia_carta_8x_so_para_ver.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $grande.Dispose(); $bmp.Dispose()

# ---------- maquete da tela 640x360 ----------
$tela = New-Object System.Drawing.Bitmap 640, 360
$g = [System.Drawing.Graphics]::FromImage($tela)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::None
$g.Clear([System.Drawing.Color]::FromArgb(210, 184, 133))
$pen = New-Object System.Drawing.Pen ([System.Drawing.Color]::FromArgb(60, 38, 13)), 1
$vazio = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(188, 163, 115))
$azul  = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(64, 115, 217))
$verm  = New-Object System.Drawing.SolidBrush ([System.Drawing.Color]::FromArgb(217, 71, 71))

function Poli($g, $brush, $pts) { $g.FillPolygon($brush, $pts); $g.DrawPolygon($pen, $pts) }
function PontoF($x, $y) { New-Object System.Drawing.PointF ([single]$x), ([single]$y) }

$linha = @(0, 1, 1, 1, 2, 2, 2, 2, 2); $coluna = @(0, 0, 1, 2, 0, 1, 2, 3, 4)
$cima = @($true, $true, $false, $true, $true, $false, $true, $false, $true)
$x0 = 200; $topo = 75
for ($e = 0; $e -lt 9; $e++) {
    $x = $x0 + (2 - $linha[$e]) * 40 + $coluna[$e] * 40
    $r = $linha[$e]
    if ($cima[$e]) {
        $base = $topo + ($r + 1) * $H
        $pts = [System.Drawing.PointF[]]@((PontoF $x $base), (PontoF ($x + $W) $base), (PontoF ($x + 40) ($base - $H)))
    } else {
        $t = $topo + $r * $H
        $pts = [System.Drawing.PointF[]]@((PontoF $x $t), (PontoF ($x + $W) $t), (PontoF ($x + 40) ($t + $H)))
    }
    Poli $g $vazio $pts
}
for ($i = 0; $i -lt 5; $i++) {      # mãos com cartas sobrepostas (passo vertical de 56 px)
    $y = 30 + $i * 56
    Poli $g $azul ([System.Drawing.PointF[]]@((PontoF 30 ($y + $H)), (PontoF (30 + $W) ($y + $H)), (PontoF 70 $y)))
    Poli $g $verm ([System.Drawing.PointF[]]@((PontoF 530 ($y + $H)), (PontoF (530 + $W) ($y + $H)), (PontoF 570 $y)))
}
$tela.Save((Join-Path $saida "maquete_tela_640x360.png"), [System.Drawing.Imaging.ImageFormat]::Png)

$dobro = New-Object System.Drawing.Bitmap 1280, 720
$g2 = [System.Drawing.Graphics]::FromImage($dobro)
$g2.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$g2.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$g2.DrawImage($tela, 0, 0, 1280, 720)
$dobro.Save((Join-Path $saida "maquete_tela_2x_so_para_ver.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $g2.Dispose(); $tela.Dispose(); $dobro.Dispose()
# ---------- guia do retrato (32x32): onde os números da carta caem ----------
# O retrato fica no centro do triângulo, sempre em pé. Os números ficam no meio de cada lado,
# puxados 30% para o centro. Carta para cima: números nos cantos de cima e embaixo no centro.
# Carta invertida (espaços 2, 5 e 7 do tabuleiro): o contrário.
$r = New-Object System.Drawing.Bitmap 32, 32, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$corCima  = [System.Drawing.Color]::FromArgb(255, 255, 0, 200)   # rosa: carta para cima
$corBaixo = [System.Drawing.Color]::FromArgb(255, 255, 140, 0)   # laranja: carta invertida
$fundoCima  = [System.Drawing.Color]::FromArgb(60, 255, 0, 200)
$fundoBaixo = [System.Drawing.Color]::FromArgb(60, 255, 140, 0)
$zonas = @(
    @(30, 8, $true), @(2, 8, $true), @(16, 32, $true),
    @(30, 24, $false), @(2, 24, $false), @(16, 0, $false)
)
foreach ($z in $zonas) {
    $cor = if ($z[2]) { $corCima } else { $corBaixo }
    $fun = if ($z[2]) { $fundoCima } else { $fundoBaixo }
    for ($dy = -4; $dy -le 4; $dy++) { for ($dx = -4; $dx -le 4; $dx++) {
        $px = $z[0] + $dx; $py = $z[1] + $dy
        if ($px -lt 0 -or $px -ge 32 -or $py -lt 0 -or $py -ge 32) { continue }
        $borda = ([math]::Abs($dx) -eq 4 -or [math]::Abs($dy) -eq 4)
        $r.SetPixel($px, $py, $(if ($borda) { $cor } else { $fun }))
    } }
}
$r.Save((Join-Path $saida "guia_retrato_32x32.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$gr = New-Object System.Drawing.Bitmap 256, 256
$gg = [System.Drawing.Graphics]::FromImage($gr)
$gg.Clear([System.Drawing.Color]::FromArgb(210, 184, 133))
$gg.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
$gg.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
$gg.DrawImage($r, 0, 0, 256, 256)
$gr.Save((Join-Path $saida "guia_retrato_8x_so_para_ver.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$gg.Dispose(); $gr.Dispose(); $r.Dispose()
Write-Output "Guias gerados em $saida"
