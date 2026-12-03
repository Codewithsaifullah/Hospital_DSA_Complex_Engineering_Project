Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force out | Out-Null
javac -encoding UTF-8 -d out src\Main.java
if ($LASTEXITCODE -ne 0) { throw "Compilation failed. Check JDK/PATH." }
java -cp out Main
