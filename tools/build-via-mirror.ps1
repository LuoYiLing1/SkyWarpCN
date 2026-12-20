<#
.SYNOPSIS
    在 piston-meta.mojang.com 无法访问时构建 SkyWarp CN。

.DESCRIPTION
    Fabric Loom 默认从 piston-meta.mojang.com 读取 Minecraft 版本清单。该域名在部分网络
    环境下会在 TLS 握手阶段被中断，导致构建在配置阶段就失败，报错形如
    "Failed to calculate the value of extension 'loom' property 'minecraftJarConfiguration'"。

    本脚本改用 launchermeta.mojang.com 上的同一份清单（两个域名路径一致），把清单里的
    piston-meta 主机名替换为 launchermeta，保存到临时目录，再通过 Loom 的
    loom_version_manifests 属性让 Loom 读取这份本地清单，最后执行 Gradle 构建。

    脚本只改写临时文件，不会修改仓库内容，也不需要管理员权限。

.PARAMETER Gradle
    gradle 可执行文件，默认为 PATH 上的 gradle，也可以传入 gradle.bat 的完整路径。

.PARAMETER JavaHome
    JDK 25 的目录，默认取环境变量 JAVA_HOME。

.PARAMETER GradleArgs
    传给 Gradle 的参数，默认为 build。

.EXAMPLE
    pwsh -File tools/build-via-mirror.ps1

.EXAMPLE
    pwsh -File tools/build-via-mirror.ps1 -Gradle 'C:\Gradle\gradle-9.7.1\bin\gradle.bat' -GradleArgs build, --stacktrace
#>
[CmdletBinding()]
param(
    [string]$Gradle = 'gradle',
    [string]$JavaHome = $env:JAVA_HOME,
    [string[]]$GradleArgs = @('build')
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot

$properties = Join-Path $root 'gradle.properties'
if (-not (Test-Path $properties)) { throw "找不到 gradle.properties：$properties" }

$line = (Select-String -Path $properties -Pattern '^minecraft_version=').Line
if (-not $line) { throw 'gradle.properties 中缺少 minecraft_version' }
$mcVersion = ($line -split '=', 2)[1].Trim()

$work = Join-Path ([System.IO.Path]::GetTempPath()) ('skywarp-mirror-' + [guid]::NewGuid().ToString('N').Substring(0, 8))
New-Item -ItemType Directory -Force $work | Out-Null

$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
$manifest = Join-Path $work 'version_manifest_v2.json'
$initScript = Join-Path $work 'mirror.init.gradle'

try {
    Write-Host "Minecraft $mcVersion：从 launchermeta.mojang.com 获取版本清单"

    $client = [System.Net.WebClient]::new()
    $client.Headers.Add('User-Agent', 'SkyWarpCN-build')
    $raw = $client.DownloadString('https://launchermeta.mojang.com/mc/game/version_manifest_v2.json')

    $rewritten = $raw -replace 'piston-meta\.mojang\.com', 'launchermeta.mojang.com'
    [System.IO.File]::WriteAllText($manifest, $rewritten, $utf8NoBom)

    $index = $rewritten | ConvertFrom-Json
    $entry = $index.versions | Where-Object { $_.id -eq $mcVersion } | Select-Object -First 1
    if (-not $entry) { throw "版本清单中没有 Minecraft $mcVersion" }
    Write-Host "  版本条目：$($entry.id) -> $($entry.url)"

    $uri = 'file:///' + ($manifest -replace '\\', '/')
    $body = "allprojects {`n    ext.loom_version_manifests = '$uri'`n}`n"
    [System.IO.File]::WriteAllText($initScript, $body, $utf8NoBom)

    if ($JavaHome) { $env:JAVA_HOME = $JavaHome }
    if (-not $env:JAVA_HOME) { throw '未设置 JAVA_HOME，请用 -JavaHome 指定 JDK 25 目录' }

    Write-Host "执行：$Gradle $($GradleArgs -join ' ')"
    Push-Location $root
    try {
        & $Gradle -I $initScript --no-daemon @GradleArgs
        $code = $LASTEXITCODE
    } finally {
        Pop-Location
    }

    if ($code -ne 0) { throw "Gradle 构建失败，退出码 $code" }

    $libs = Join-Path $root 'build\libs'
    if (Test-Path $libs) {
        Write-Host '构建产物：'
        Get-ChildItem $libs -Filter '*.jar' | Where-Object { $_.Name -notlike '*sources*' } |
            ForEach-Object { Write-Host "  $($_.FullName)  ($([math]::Round($_.Length / 1KB)) KB)" }
    }
} finally {
    Remove-Item -Recurse -Force $work -ErrorAction SilentlyContinue
}
