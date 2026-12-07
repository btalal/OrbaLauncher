# Construit Orba sans Gradle, avec les outils du SDK Android.
#   .\build.ps1            -> orbalauncher.apk (paquet fr.maison.accueil, version GitHub)
#   .\build.ps1 -Play      -> orbalauncher-play.aab (paquet com.orbatech.launcher, pour Google Play)
#                             + orbalauncher-play.apks (même appli en APK, pour l'essayer sur une télé)
# Sur un PC : SDK dans %LOCALAPPDATA%\Android\Sdk, JDK d'Android Studio ou JDK 17 installé.
# Sur GitHub Actions : ANDROID_HOME / JAVA_HOME fournis par le runner, et -RequireKey pour refuser
# de créer une nouvelle clé (un APK signé avec une autre clé ne s'installe pas par-dessus).
param([switch]$RequireKey, [switch]$Play)
$ErrorActionPreference = "Stop"
$here = $PSScriptRoot
$sdk  = if ($env:ANDROID_HOME -and (Test-Path $env:ANDROID_HOME)) { $env:ANDROID_HOME } else { "$env:LOCALAPPDATA\Android\Sdk" }
$bt   = (Get-ChildItem "$sdk\build-tools" | Where-Object { $_.Name -match '^\d+(\.\d+)*$' } | Sort-Object { [version]$_.Name } | Select-Object -Last 1).FullName
$jar  = (Get-ChildItem "$sdk\platforms" | Where-Object { $_.Name -match '^android-\d+(\.\d+)?$' } | Sort-Object { [version](($_.Name -replace 'android-','') + '.0') } | Select-Object -Last 1).FullName + "\android.jar"

# JDK : le premier qui contient javac (le dossier d'Android Studio change parfois de nom à la réinstallation)
$jdks = @(Get-ChildItem "C:\Program Files\Android" -Directory -Filter "Android Studio*" -ErrorAction SilentlyContinue | ForEach-Object { "$($_.FullName)\jbr\bin" })
$jdks += @(Get-ChildItem "C:\Program Files\Eclipse Adoptium", "C:\Program Files\Microsoft" -Directory -Filter "jdk-*" -ErrorAction SilentlyContinue | ForEach-Object { "$($_.FullName)\bin" })
if ($env:JAVA_HOME) { $jdks = @("$env:JAVA_HOME\bin") + $jdks }
$jbr = $jdks | Where-Object { Test-Path "$_\javac.exe" } | Select-Object -First 1
if (-not $jbr) { throw "Aucun JDK trouvé (javac.exe) : installer Android Studio ou un JDK 17" }
$out  = "$here\build"
$env:JAVA_HOME = Split-Path $jbr; $env:PATH = "$jbr;$env:PATH"   # d8, apksigner et bundletool ont besoin de Java
$motDePasse = 'accueil-local'

Remove-Item -Recurse -Force $out -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force "$out\classes", "$out\gen", "$here\res\drawable-xhdpi" | Out-Null

# 1. Icône et bannière : dessinées par icone.ps1 (aurore + pilule + Inter), seulement si absentes
if (-not (Test-Path "$here\res\drawable-xhdpi\banniere.png") -or -not (Test-Path "$here\res\drawable-xxxhdpi\icone.png")) {
    & "$here\icone.ps1" -here $here | Out-Null
}
Remove-Item "$here\res\drawable-xhdpi\icone.png" -ErrorAction SilentlyContinue   # ancienne icône

# 2. Ressources. Version Play : le paquet devient com.orbatech.launcher ; le code Java garde fr.maison.accueil
#    (aapt2 écrit les noms de classes du manifeste en entier, la classe R ne change pas).
$renommer = if ($Play) { @('--rename-manifest-package', 'com.orbatech.launcher', '--rename-resources-package', 'com.orbatech.launcher') } else { @() }
$format   = if ($Play) { @('--proto-format') } else { @() }
& "$bt\aapt2.exe" compile --dir "$here\res" -o "$out\res.zip"
& "$bt\aapt2.exe" link -I $jar --manifest "$here\AndroidManifest.xml" -o "$out\base.apk" "$out\res.zip" -A "$here\assets" `
    --min-sdk-version 26 --target-sdk-version 34 --java "$out\gen" --custom-package fr.maison.accueil $renommer $format
if ($LASTEXITCODE) { throw "aapt2 link a échoué" }

# 3. Code Java -> .class -> .dex
$src = Get-ChildItem -Recurse "$here\src", "$out\gen" -Filter *.java | ForEach-Object FullName
& "$jbr\javac.exe" -source 8 -target 8 -bootclasspath $jar '-Xlint:-options' -encoding UTF-8 -d "$out\classes" $src
if ($LASTEXITCODE) { throw "javac a échoué" }
$classes = Get-ChildItem -Recurse "$out\classes" -Filter *.class | ForEach-Object FullName
[IO.File]::WriteAllLines("$out\classes.txt", [string[]]$classes)   # liste dans un fichier : la ligne de commande serait trop longue
& "$bt\d8.bat" --release --min-api 26 --lib $jar --output $out "@$out\classes.txt"
if ($LASTEXITCODE) { throw "d8 a échoué" }

$ks = "$here\cle-accueil.jks"
if (-not (Test-Path $ks)) {
    if ($RequireKey -or $Play) { throw "cle-accueil.jks absente : impossible de signer avec la clé d'origine" }
    & "$jbr\keytool.exe" -genkeypair -keystore $ks -alias accueil -keyalg RSA -keysize 2048 -validity 10000 `
        -storepass $motDePasse -keypass $motDePasse -dname "CN=OrbaLauncher" | Out-Null
}

if (-not $Play) {
    # 4. Ajouter le .dex, aligner, signer
    Push-Location $out; & "$bt\aapt.exe" add base.apk classes.dex | Out-Null; Pop-Location
    & "$bt\zipalign.exe" -f -p 4 "$out\base.apk" "$out\aligned.apk"
    & "$bt\apksigner.bat" sign --ks $ks --ks-pass "pass:$motDePasse" --key-pass "pass:$motDePasse" --out "$here\orbalauncher.apk" "$out\aligned.apk"
    if ($LASTEXITCODE) { throw "apksigner a échoué" }
    & "$bt\apksigner.bat" verify "$here\orbalauncher.apk"
    "OK : $here\orbalauncher.apk"
    return
}

# 4 bis. Version Play : module « base » (manifest/, dex/, res/, assets/, resources.pb) -> .aab avec bundletool
# bundletool vient du cache Gradle d'Android Studio (aucun téléchargement) : jar + ses dépendances.
$cache = "$env:USERPROFILE\.gradle\caches\modules-2\files-2.1"
$noms = 'bundletool','aapt2-proto','guava','failureaccess','protobuf-java','protobuf-java-util','dagger','javax.inject','jose4j','slf4j-api','auto-value-annotations','error_prone_annotations','gson'
$cp = foreach ($n in $noms) {
    $j = Get-ChildItem $cache -Recurse -Filter "$n-*.jar" -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -match "^$([regex]::Escape($n))-\d[\w.-]*\.jar$" -and $_.Name -notmatch 'sources|javadoc' } |
        Sort-Object { $_.Directory.Parent.Name } | Select-Object -Last 1 -ExpandProperty FullName
    if (-not $j) { throw "bundletool : $n introuvable dans le cache Gradle" }
    $j
}
function Invoke-Bundletool { & "$jbr\java.exe" -cp ($cp -join ';') com.android.tools.build.bundletool.BundleToolMain @args; if ($LASTEXITCODE) { throw "bundletool a échoué" } }

Add-Type -AssemblyName System.IO.Compression, System.IO.Compression.FileSystem
$module = "$out\base-module.zip"
$src = [IO.Compression.ZipFile]::OpenRead("$out\base.apk")
$dst = [IO.Compression.ZipFile]::Open($module, 'Create')
foreach ($e in $src.Entries) {
    $nom = if ($e.FullName -eq 'AndroidManifest.xml') { 'manifest/AndroidManifest.xml' } else { $e.FullName }
    $s = $e.Open(); $d = $dst.CreateEntry($nom).Open(); $s.CopyTo($d); $d.Dispose(); $s.Dispose()
}
[IO.Compression.ZipFileExtensions]::CreateEntryFromFile($dst, "$out\classes.dex", 'dex/classes.dex') | Out-Null
$dst.Dispose(); $src.Dispose()

$aab = "$here\orbalauncher-play.aab"
Remove-Item $aab, "$here\orbalauncher-play.apks" -ErrorAction SilentlyContinue
Invoke-Bundletool build-bundle "--modules=$module" "--output=$aab"
# Signature avec la clé d'envoi (Google re-signe ensuite avec la clé de l'appli : Play App Signing)
& "$jbr\jarsigner.exe" -keystore $ks -storepass $motDePasse -keypass $motDePasse -sigalg SHA256withRSA -digestalg SHA-256 $aab accueil | Out-Null
if ($LASTEXITCODE) { throw "jarsigner a échoué" }
# APK de test tirés du .aab (comme le ferait le Play Store), installables avec install-apks
Invoke-Bundletool build-apks "--bundle=$aab" "--output=$here\orbalauncher-play.apks" "--ks=$ks" "--ks-key-alias=accueil" `
    "--ks-pass=pass:$motDePasse" "--key-pass=pass:$motDePasse" --mode=universal "--aapt2=$bt\aapt2.exe"
"OK : $aab"
"Essai : java -cp <bundletool> ... install-apks --apks=orbalauncher-play.apks (ou décompresser universal.apk)"
