# Build do APK sem Gradle: aapt2 + javac + d8 + apksigner
$ErrorActionPreference = "Stop"
$root = "C:\Users\ptvin\OneDrive\Documentos\Epub Reader"
$sdk = "C:\Users\ptvin\AppData\Local\Temp\opencode\sdk"
$bt = "$sdk\build-tools-35\android-15"
$jar = "$sdk\platform\android-35\android.jar"
$proj = "$root\android"
$out = "$proj\build"
$dist = "$root\dist"

foreach ($p in @("$bt\aapt2.exe", "$bt\d8.bat", "$bt\apksigner.bat", "$bt\zipalign.exe", $jar)) {
  if (-not (Test-Path $p)) { throw "Faltando: $p" }
}

if (Test-Path $out) { Remove-Item $out -Recurse -Force }
New-Item -ItemType Directory -Force -Path $out, "$out\assets", "$out\gen", "$out\classes", "$out\dex", $dist | Out-Null

Write-Host "1/7 copiando assets"
Copy-Item "$root\app\index.html" "$out\assets\index.html"
Copy-Item "$root\app\i18n.js" "$out\assets\i18n.js"
Copy-Item "$root\app\library.js" "$out\assets\library.js"
Copy-Item "$root\app\fonts" "$out\assets\fonts" -Recurse

Write-Host "2/7 aapt2 compile"
& "$bt\aapt2.exe" compile --dir "$proj\res" -o "$out\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile falhou" }

Write-Host "3/7 aapt2 link"
& "$bt\aapt2.exe" link -o "$out\base.apk" -I $jar `
  --manifest "$proj\AndroidManifest.xml" `
  --java "$out\gen" `
  --min-sdk-version 26 --target-sdk-version 34 `
  "$out\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 link falhou" }

Write-Host "4/7 javac"
$sources = @(Get-ChildItem -Recurse -Filter *.java "$proj\src" | ForEach-Object { $_.FullName })
$sources += @(Get-ChildItem -Recurse -Filter R.java "$out\gen" | ForEach-Object { $_.FullName })
& javac -nowarn -source 8 -target 8 -encoding UTF-8 -bootclasspath $jar -classpath $jar -d "$out\classes" @sources
if ($LASTEXITCODE -ne 0) { throw "javac falhou" }

Write-Host "5/7 d8"
$classes = @(Get-ChildItem -Recurse -Filter *.class "$out\classes" | ForEach-Object { $_.FullName })
& "$bt\d8.bat" --min-api 26 --lib $jar --output "$out\dex" @classes
if ($LASTEXITCODE -ne 0) { throw "d8 falhou" }

Write-Host "6/7 empacotando e alinhando"
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open("$out\base.apk", "Update")
[System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, "$out\dex\classes.dex", "classes.dex", [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
# aapt2 -A grava caminhos com "\" no Windows e o WebView nao acha os assets: entra na mao
Get-ChildItem -Recurse -File "$out\assets" | ForEach-Object {
  $name = "assets/" + ($_.FullName.Substring("$out\assets\".Length) -replace '\\', '/')
  [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $_.FullName, $name, [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
}
$zip.Dispose()
& "$bt\zipalign.exe" -p -f 4 "$out\base.apk" "$out\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "zipalign falhou" }

Write-Host "7/7 assinando"
$ks = "$proj\estante.keystore"
if (-not (Test-Path $ks)) {
  & keytool -genkeypair -keystore $ks -storepass android -keypass android -alias estante `
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Estante, O=Estante, C=BR" | Out-Null
}
$apk = "$dist\Estante-0.3.apk"
if (Test-Path $apk) { Remove-Item $apk -Force }
& "$bt\apksigner.bat" sign --ks $ks --ks-pass pass:android --key-pass pass:android --ks-key-alias estante --out $apk "$out\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "apksigner falhou" }

Write-Host ""
& "$bt\apksigner.bat" verify --print-certs $apk | Select-Object -First 3
& "$bt\aapt2.exe" dump badging $apk | Select-String "package:|launchable-activity|sdkVersion|targetSdkVersion"
""
"APK: $apk  (" + [math]::Round((Get-Item $apk).Length/1mb, 1) + " MB)"
