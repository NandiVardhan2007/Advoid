param(
    [Parameter(Mandatory)][string]$Apk,
    [string]$InstallOn
)
$ErrorActionPreference='Stop'
$file=(Resolve-Path -LiteralPath $Apk).Path
$pkg='app.morphe.android.youtube'
$cert='1636adbddbdcdf4eff4d59539391b912e045d9e738f7a2908c04eb51e4c74413'
$tools=Get-ChildItem "$env:ANDROID_HOME/build-tools" -Directory | Where-Object {Test-Path "$($_.FullName)/apksigner.bat"} | Sort-Object Name -Descending | Select-Object -First 1
$parser=(Get-Item "$env:ANDROID_HOME/cmdline-tools/*/bin/apkanalyzer.bat" | Select-Object -First 1).FullName
$signatures=& "$($tools.FullName)/apksigner.bat" verify --print-certs $file
if($LASTEXITCODE -or !($signatures -match "^Signer #1 certificate SHA-256 digest: $cert$")){throw 'Unexpected signer or invalid APK'}
$xml=& $parser manifest print $file
if($LASTEXITCODE){throw 'Cannot inspect Android manifest'}
[xml]$doc=$xml -join [Environment]::NewLine
if($doc.manifest.package -ne $pkg){throw 'Wrong package'}
$ns=[System.Xml.XmlNamespaceManager]::new($doc.NameTable)
$ns.AddNamespace('a','http://schemas.android.com/apk/res/android')
if($doc.SelectNodes('//intent-filter/category[@a:name="android.intent.category.LAUNCHER"]',$ns).Count){throw 'Rejected duplicate launcher entry'}
$alias=$doc.SelectSingleNode('/manifest/application/activity-alias[@a:name="com.google.android.youtube.app.application.Shell$HomeActivity" and @a:exported="true" and not(@a:enabled="false")]',$ns)
if(!$alias){throw 'Missing AdVoid launch alias'}
$target=$alias.targetActivity
if(!($doc.manifest.application.activity | Where-Object { $_.name -eq $target -and $_.enabled -ne 'false' })){throw 'Missing main activity'}
Write-Output "Checked $pkg $($doc.manifest.versionName) - trusted local signer, no drawer entries, launch alias present."
if($InstallOn){
    & adb -s $InstallOn install -r $file
    if($LASTEXITCODE){throw 'Update failed'}
    foreach($name in $pkg,'com.google.android.youtube'){
        $entries=& adb -s $InstallOn shell cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -p $name
        if($LASTEXITCODE -or ($name -eq $pkg -and !($entries -match 'No activities found')) -or ($name -ne $pkg -and !($entries -match '^1 activities found'))){throw "Review launcher entries for $name"}
    }
    Write-Output 'Verified one stock launcher activity and no patched launcher activity.'
}
