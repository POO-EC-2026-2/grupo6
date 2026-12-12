[CmdletBinding()]
param(
    [switch]$TodosLocais,
    [switch]$Online,
    [string]$Jdk = '',
    [string]$JavaFx = '',
    [switch]$ComJavaFx
)
$ErrorActionPreference = 'Stop'
if ($TodosLocais -and $Online) { throw 'Escolha -TodosLocais ou -Online, nao ambos.' }
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$project = Join-Path $root 'BibliotecaCultural'
$libs = Join-Path $project '+libs'
if (!(Test-Path (Join-Path $project 'Main.java')) -or !(Test-Path $libs)) { throw 'O script deve estar na pasta scripts do repositorio.' }
Set-Location -LiteralPath $root
$sha = (& git rev-parse HEAD)
if ($LASTEXITCODE -ne 0 -or !$sha) { throw 'Git nao encontrou o commit atual.' }
$dirty = @(& git status --porcelain --untracked-files=no -- ":(glob)BibliotecaCultural/**/*.java" ":(glob)BibliotecaCultural/+libs/*.jar")
if ($LASTEXITCODE -ne 0) { throw 'Falha ao verificar arquivos Java.' }
if ($dirty.Count -gt 0) { throw 'Existem alteracoes nos fontes ou dependencias de BibliotecaCultural. Confira e registre antes de testar o commit.' }
$tracked = @(& git ls-files -- BibliotecaCultural | Where-Object { $_ -match '\.java$' })
if ($LASTEXITCODE -ne 0 -or $tracked.Count -eq 0) { throw 'Nao encontrei fontes Java versionados.' }
$untracked = @(& git ls-files --others --exclude-standard -- BibliotecaCultural | Where-Object { $_ -match '\.java$' })
if ($untracked.Count -gt 0) { throw 'Existem fontes Java nao versionados. Revise antes da rodada.' }
$bluejDirs = @((Join-Path $env:ProgramFiles 'BlueJ'))
if (${env:ProgramFiles(x86)}) { $bluejDirs += (Join-Path ${env:ProgramFiles(x86)} 'BlueJ') }
if ($env:LOCALAPPDATA) { $bluejDirs += (Join-Path $env:LOCALAPPDATA 'Programs\BlueJ') }
$bluejDirs = @($bluejDirs | Where-Object { Test-Path -LiteralPath $_ })
if ($Jdk) {
    $javac = Join-Path $Jdk 'bin\javac.exe'
} else {
    $candidates = @()
    if ($env:JAVA_HOME) { $candidates += (Join-Path $env:JAVA_HOME 'bin\javac.exe') }
    foreach ($d in $bluejDirs) {
        $candidates += @(Get-ChildItem -LiteralPath $d -Filter javac.exe -File -Recurse -ErrorAction SilentlyContinue | ForEach-Object FullName)
    }
    $cmd = Get-Command javac.exe -ErrorAction SilentlyContinue
    if ($cmd) { $candidates += $cmd.Source }
    $javac = $candidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1
}
if (!$javac -or !(Test-Path -LiteralPath $javac)) { throw 'JDK nao localizado. Use -Jdk "C:\caminho\do\jdk" (pasta que contem bin\javac.exe).' }
$java = Join-Path (Split-Path $javac -Parent) 'java.exe'
if (!(Test-Path -LiteralPath $java)) { throw 'java.exe nao encontrado junto ao javac.' }
$modules = @(& $java --list-modules)
if ($LASTEXITCODE -ne 0) { throw 'Nao consegui consultar os modulos Java.' }
$fxArgs = @()
if ($modules -match '^javafx\.controls(@|$)') {
    $fxArgs = @('--add-modules=javafx.controls')
    if ($modules -match '^javafx\.swing(@|$)') { $fxArgs[$fxArgs.Count - 1] = '--add-modules=javafx.controls,javafx.swing' }
} else {
    if (!$JavaFx -and $env:PATH_TO_FX) { $JavaFx = $env:PATH_TO_FX }
    if (!$JavaFx) {
        foreach ($d in $bluejDirs) {
            $jar = Get-ChildItem -LiteralPath $d -File -Recurse -Filter '*.jar' -ErrorAction SilentlyContinue | Where-Object { $_.Name -match '^javafx[.-]controls(?:[-.]|\.jar)' -and $_.Name -notmatch 'sources|javadoc' } | Select-Object -First 1
            if ($jar) { $JavaFx = $jar.DirectoryName; break }
        }
    }
    if (!$JavaFx -or !(Test-Path -LiteralPath $JavaFx)) { throw 'JavaFX nao localizado. Informe -JavaFx "C:\caminho\javafx-sdk\lib".' }
    $JavaFx = (Resolve-Path -LiteralPath $JavaFx).Path
    $fxArgs = @('--module-path', $JavaFx, '--add-modules=javafx.controls')
    if (Get-ChildItem -LiteralPath $JavaFx -File -Filter '*.jar' | Where-Object { $_.Name -match '^javafx[.-]swing(?:[-.]|\.jar)' }) { $fxArgs[$fxArgs.Count - 1] = '--add-modules=javafx.controls,javafx.swing' }
}
# All build files, logs and working directories live in a new temporary folder.
$run = Join-Path ([IO.Path]::GetTempPath()) ('theoria-qa-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '-' + [guid]::NewGuid().ToString('N').Substring(0,6))
$classes = Join-Path $run 'classes'
$logs = Join-Path $run 'logs'
$work = Join-Path $run 'execucoes'
New-Item -ItemType Directory -Path $classes,$logs,$work | Out-Null
$utf8 = New-Object System.Text.UTF8Encoding($false)
function Quote-Arg([string]$s) { '"' + $s + '"' }
function Run-Process([string]$exe, [string[]]$argv, [string]$cwd, [string]$label, [int]$limit) {
    $stdout = Join-Path $logs ($label + '.stdout.log')
    $stderr = Join-Path $logs ($label + '.stderr.log')
    $info = New-Object System.Diagnostics.ProcessStartInfo
    $info.FileName = $exe
    $info.Arguments = ($argv | ForEach-Object { Quote-Arg $_ }) -join ' '
    $info.WorkingDirectory = $cwd
    $info.UseShellExecute = $false
    $info.CreateNoWindow = $true
    $info.RedirectStandardOutput = $true
    $info.RedirectStandardError = $true
    $p = New-Object System.Diagnostics.Process
    $p.StartInfo = $info
    try {
        if (!$p.Start()) { throw "Falha ao iniciar $exe" }
        # Read both streams concurrently to avoid blocking on compiler/test output.
        $outTask = $p.StandardOutput.ReadToEndAsync()
        $errTask = $p.StandardError.ReadToEndAsync()
        $timedOut = !$p.WaitForExit($limit * 1000)
        if ($timedOut) {
            if (!$p.HasExited) {
                try { $p.Kill() } catch { if (!$p.HasExited) { throw } }
            }
        }
        $p.WaitForExit()
        $code = $p.ExitCode
        [IO.File]::WriteAllText($stdout, $outTask.GetAwaiter().GetResult(), $utf8)
        [IO.File]::WriteAllText($stderr, $errTask.GetAwaiter().GetResult(), $utf8)
        if ($timedOut) { return 'TIMEOUT' }
        if ($null -eq $code) { throw "Codigo de saida indisponivel: $label" }
        return [int]$code
    } finally {
        $p.Dispose()
    }
}
# Testes: chamada nativa direta, como no CMD. Sem timeout automatico.
function Run-TestDirect([string]$name, [string]$cwd) {
    $stdout = Join-Path $logs ($name + '.stdout.log')
    $stderr = Join-Path $logs ($name + '.stderr.log')
    $testArgs = @('-ea','-cp',$cp)
    if ($ComJavaFx) { $testArgs += $fxArgs }
    $testArgs += ('tests.' + $name)
    $previousPreference = $ErrorActionPreference
    Push-Location -LiteralPath $cwd
    try {
        $ErrorActionPreference = 'Continue'
        $LASTEXITCODE = $null
        & $java @testArgs 1> $stdout 2> $stderr
        $code = $LASTEXITCODE
        if ($null -eq $code) { throw "Java nao retornou codigo de saida: $name" }
        return [int]$code
    } finally {
        $ErrorActionPreference = $previousPreference
        Pop-Location
    }
}
# javac argfile avoids the Windows command length limit.
$sourceFile = Join-Path $run 'fontes.txt'
$sourceLines = @($tracked | ForEach-Object { Quote-Arg ((Join-Path $root $_).Replace('\','/')) })
[IO.File]::WriteAllLines($sourceFile, [string[]]$sourceLines, $utf8)
$cp = "$classes;$libs\*"
$compileArgs = @('-encoding','UTF-8','-d',$classes,'-classpath',"$libs\*") + $fxArgs + @('@' + $sourceFile)
Write-Host "Executor QA v3 - chamada nativa direta para testes"
Write-Host "Commit: $sha"
Write-Host "JDK: $javac"
Write-Host "Saida: $run"
Write-Host "Compilando $($tracked.Count) fontes Java..."
Write-Host "Testes sem timeout automatico; Ctrl+C interrompe a rodada se necessario."
$compileCode = Run-Process $javac $compileArgs $project 'compilacao' 180
$summary = Join-Path $run 'RESULTADOS_LOTE_ETAPA2.md'
$report = @('# Execucao em lote - Theoria / Etapa 2', '', ('Data: ' + (Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')), ('Commit: `' + $sha + '`'), ('Fontes compilados: ' + $tracked.Count), ('Compilacao - codigo de saida: ' + $compileCode), '')
Write-Host "Codigo de saida do javac: $compileCode"
if ($compileCode -ne 0) {
    $report += 'Compilacao nao concluida com sucesso. Nenhum teste foi executado nesta rodada.'
    [IO.File]::WriteAllLines($summary,[string[]]$report,$utf8)
    Write-Host "ERRO DE COMPILACAO. Consulte $logs\compilacao.stderr.log"
    Get-Content -LiteralPath (Join-Path $logs 'compilacao.stderr.log') -Tail 35
    exit 1
}
$prioritarios = @('TesteInicializacaoBanco','TesteIntegracao','TesteBibliotecaController','TesteIntegracaoFilaReservas','TesteRollbackTransacao','TesteValidacoesReserva','TesteIdiomasCatalogo')
$externos = @('TesteCatalogo','TesteEdicoes','TesteOpenLibrary')
$gui = @()
$locais = @()
foreach ($f in $tracked | Where-Object { $_ -match '^BibliotecaCultural/tests/[^/]+\.java$' }) {
    $name = [IO.Path]::GetFileNameWithoutExtension($f)
    $content = Get-Content -LiteralPath (Join-Path $root $f) -Raw
    if ($content -notmatch '\bpublic\s+static\s+void\s+main\s*\(') { continue }
    if ($name -in $externos) { continue }
    if ($content -match '(?m)^\s*import\s+javafx\.|\bPlatform\.startup\s*\(|\bApplication\.launch\s*\(') { $gui += $name; continue }
    $locais += $name
}
if ($Online) { $selecionados = $externos; $modo = 'Internet - conferir logs manualmente' }
elseif ($TodosLocais) { $selecionados = @($prioritarios + @($locais | Where-Object { $_ -notin $prioritarios } | Sort-Object)); $modo = 'Locais em lote' }
else { $selecionados = $prioritarios; $modo = 'Sete prioritarios' }
# In Windows PowerShell, parenthesize concatenation inside arrays to keep distinct lines.
$report = @('# Execucao em lote - Theoria / Etapa 2', '', ('Data: ' + (Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')), ('Commit: `' + $sha + '`'), ('Fontes compilados: ' + $tracked.Count), ('Compilacao - codigo de saida: ' + $compileCode), '', ('Modo: ' + $modo), ('JavaFX na execucao: ' + [bool]$ComJavaFx), '', '| Classe | Saida | Resultado |', '|---|---|---|')
$ok = 0; $falhas = 0; $revisar = 0
foreach ($name in $selecionados) {
    $cwd = Join-Path $work $name
    New-Item -ItemType Directory -Path $cwd | Out-Null
    $code = Run-TestDirect $name $cwd
    if ($code -eq 0 -and $Online) { $status = 'Revisar log (online)'; $revisar++ }
    elseif ($code -eq 0) { $status = 'Saida zero - conferir assercoes/log'; $ok++ }
    else { $status = 'Falha de execucao'; $falhas++ }
    $report += "| $name | $code | $status |"
    Write-Host "$name : $code - $status"
    if ($code -ne 0) {
        foreach ($logFile in @((Join-Path $logs ($name + '.stdout.log')), (Join-Path $logs ($name + '.stderr.log')))) {
            if (Test-Path -LiteralPath $logFile) { Get-Content -LiteralPath $logFile -Tail 12 | ForEach-Object { Write-Host $_ } }
        }
    }
    # Save after each test, so partial results survive interruption.
    [IO.File]::WriteAllLines($summary,[string[]]$report,$utf8)
}
$report += @('', ('Processos com saida zero (locais): ' + $ok), ('Falhas: ' + $falhas), ('Online para revisar: ' + $revisar), ('Total executado: ' + $selecionados.Count), '', ('Testes com dependencia grafica detectada (fora do lote local): ' + ($gui -join ', ')), '', 'A saida zero nao comprova sozinha a cobertura ou a aprovacao de todas as assercoes. Conferir logs antes de publicar.')
[IO.File]::WriteAllLines($summary,[string[]]$report,$utf8)
Write-Host "RESULTADO: $summary"
Write-Host "LOGS: $logs"
Write-Host "Locais com saida zero: $ok; falhas: $falhas; online para revisar: $revisar"
if ($falhas -gt 0) { exit 1 }
