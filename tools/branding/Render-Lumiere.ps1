param([string]$Python = "python")

$ErrorActionPreference='Stop'
Add-Type -AssemblyName PresentationCore, WindowsBase
$root=(Resolve-Path (Join-Path $PSScriptRoot "../../app/src/main/res")).Path
$artwork=& $Python (Join-Path $PSScriptRoot 'generate_vectors.py')
if($LASTEXITCODE -ne 0){throw 'Vector generation failed'}
$art=$artwork | ConvertFrom-Json -AsHashtable
function New-Brush([string]$color) {
    return [Windows.Media.SolidColorBrush]::new([Windows.Media.ColorConverter]::ConvertFromString($color))
}
function New-Gradient($stops,[double]$x1,[double]$y1,[double]$x2,[double]$y2) {
    $brush=[Windows.Media.LinearGradientBrush]::new()
    $brush.MappingMode=[Windows.Media.BrushMappingMode]::Absolute
    $brush.StartPoint=[Windows.Point]::new($x1,$y1)
    $brush.EndPoint=[Windows.Point]::new($x2,$y2)
    foreach($stop in $stops){
        $color=[Windows.Media.ColorConverter]::ConvertFromString([string]$stop[1])
        $brush.GradientStops.Add([Windows.Media.GradientStop]::new($color,[double]$stop[0]))
    }
    return $brush
}
function Draw-Mark($drawing,[string]$theme,[double]$left,[double]$top,[double]$edge) {
    $drawing.PushTransform([Windows.Media.TranslateTransform]::new($left,$top))
    $drawing.PushTransform([Windows.Media.ScaleTransform]::new($edge/108,$edge/108))
    $drawing.DrawGeometry((New-Gradient $art.tileStops 10 4 97 102),[Windows.Media.Pen]::new((New-Brush '#554779A4'),0.8),[Windows.Media.Geometry]::Parse($art.tile))
    $drawing.DrawGeometry((New-Gradient $art.palette[$theme] 24 21 77 84),[Windows.Media.Pen]::new((New-Brush '#906CC6FF'),0.8),[Windows.Media.Geometry]::Parse($art.letter))
    $drawing.DrawGeometry((New-Brush '#24BBE4FF'),$null,[Windows.Media.Geometry]::Parse($art.reflection))
    $drawing.DrawGeometry((New-Gradient $art.triangleStops 52 25 79 63),[Windows.Media.Pen]::new((New-Brush '#90ECD2FF'),0.8),[Windows.Media.Geometry]::Parse($art.triangle))
    $drawing.Pop()
    $drawing.Pop()
}
function Draw-Name($drawing,[double]$x,[double]$centerY,[double]$size,[double]$centerWidth=0) {
    $culture=[Globalization.CultureInfo]::GetCultureInfo('fr-FR')
    $font=[Windows.Media.Typeface]::new([Windows.Media.FontFamily]::new('Segoe UI'),[Windows.FontStyles]::Normal,[Windows.FontWeights]::Bold,[Windows.FontStretches]::Normal)
    $name=[Windows.Media.FormattedText]::new('LamazTV',$culture,[Windows.FlowDirection]::LeftToRight,$font,$size,(New-Brush '#FFF8F9FF'),1.0)
    $name.SetForegroundBrush((New-Brush '#FFC893FF'),5,2)
    $left=$x+($centerWidth - $name.Width)/2
    if($centerWidth -eq 0){$left=$x}
    $drawing.DrawText($name,[Windows.Point]::new($left,$centerY-$name.Height/2))
}
function Save-Png($visual,[string]$path,[int]$width,[int]$height) {
    $render=[Windows.Media.Imaging.RenderTargetBitmap]::new($width,$height,96,96,[Windows.Media.PixelFormats]::Pbgra32)
    $render.Render($visual)
    $encoder=[Windows.Media.Imaging.PngBitmapEncoder]::new()
    $encoder.Frames.Add([Windows.Media.Imaging.BitmapFrame]::Create($render))
    $stream=[IO.File]::Create($path)
    try { $encoder.Save($stream) } finally { $stream.Dispose() }
}
$visual=[Windows.Media.DrawingVisual]::new()
$drawing=$visual.RenderOpen()
Draw-Mark $drawing cobalt 0 0 512
$drawing.Close()
Save-Png $visual (Join-Path $root 'drawable-nodpi/lamaz_lumiere_intro.png') 512 512

$visual=[Windows.Media.DrawingVisual]::new()
$drawing=$visual.RenderOpen()
Draw-Name $drawing 0 160 148 800
$drawing.Close()
Save-Png $visual (Join-Path $root 'drawable-xxxhdpi/lamaz_lumiere_wordmark.png') 800 320

foreach($theme in $art.palette.Keys) {
    $visual=[Windows.Media.DrawingVisual]::new()
    $drawing=$visual.RenderOpen()
    $background=New-Gradient @(@(0.0,'#1D1535'),@(1.0,'#0E0A1C')) 20 20 310 170
    $drawing.DrawRectangle($background,$null,[Windows.Rect]::new(0,0,320,180))
    Draw-Mark $drawing $theme 22 51 78
    Draw-Name $drawing 113 89 33
    $drawing.Close()
    Save-Png $visual (Join-Path $root "drawable-xhdpi/owntv_banner_$theme.png") 320 180
}
