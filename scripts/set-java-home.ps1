# Set JAVA_HOME for this session so Maven can find Java.
# Run: . .\scripts\set-java-home.ps1

$possiblePaths = @(
    "C:\Program Files\Java\jdk-24",
    "C:\Program Files\Java\jdk-21",
    "C:\Program Files\Java\jdk-17"
)
# Add any Eclipse Adoptium / Microsoft JDK folders
Get-ChildItem "C:\Program Files\Java" -ErrorAction SilentlyContinue | ForEach-Object { $possiblePaths += $_.FullName }
Get-ChildItem "C:\Program Files\Eclipse Adoptium" -ErrorAction SilentlyContinue | ForEach-Object { $possiblePaths += $_.FullName }

$jdkHome = $null
foreach ($p in $possiblePaths) {
    if ($p -and (Test-Path (Join-Path $p "bin\javac.exe"))) {
        $jdkHome = $p
        break
    }
}

if ($jdkHome) {
    $env:JAVA_HOME = $jdkHome
    Write-Host "JAVA_HOME set to: $jdkHome" -ForegroundColor Green
    Write-Host "Run 'mvn spring-boot:run' from the project root."
} else {
    Write-Host "No JDK found. Install JDK 17+ from https://adoptium.net/ and run this script again." -ForegroundColor Red
}
