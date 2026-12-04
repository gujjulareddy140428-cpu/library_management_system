param(
    [ValidateSet('Build', 'Start', 'Stop', 'Database')][string]$Action = 'Start',
    [switch]$OpenBrowser
)
$ErrorActionPreference = 'Stop'
$projectDir = $PSScriptRoot
$runtimeDir = Join-Path $projectDir '.runtime'
$tomcatDir = Join-Path $runtimeDir 'apache-tomcat-10.1.62'
$dataDir = Join-Path $runtimeDir 'mysql-data'
$mysqlBin = 'C:\xampp\mysql\bin'
$url = 'http://localhost:8080/library/'
$jdkDir = 'C:\Program Files\Java\jdk-27.0.1.1'
if ($env:JAVA_HOME -and (Test-Path -LiteralPath "$env:JAVA_HOME\bin\javac.exe")) {
    $jdkDir = $env:JAVA_HOME
}
$javaExe = Join-Path $jdkDir 'bin\java.exe'
$mysqlExe = Join-Path $mysqlBin 'mysql.exe'
$mysqlArgs = @('--no-defaults', '--protocol=tcp', '--host=127.0.0.1', '--port=3306', '--user=root', '--connect-timeout=2', '--batch', '--raw', '--skip-column-names')

function Test-Port([int]$Port) {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $pending = $client.BeginConnect('127.0.0.1', $Port, $null, $null)
        if (-not $pending.AsyncWaitHandle.WaitOne(500)) { return $false }
        $client.EndConnect($pending)
        return $true
    } catch { return $false } finally { $client.Dispose() }
}

function Invoke-Database([string]$Sql) {
    $result = & $mysqlExe @mysqlArgs -e $Sql
    if ($LASTEXITCODE -ne 0) { throw 'Database command failed. See .runtime\mysql-error.log.' }
    return $result
}

function Assert-ProjectDatabase {
    $actual = [string](Invoke-Database 'SELECT @@datadir;')
    if ($actual.Trim().Replace('\', '/').TrimEnd('/') -ine $dataDir.Replace('\', '/').TrimEnd('/')) {
        throw 'Port 3306 belongs to another MySQL database. Stop that server before running this project. No data was changed.'
    }
}

function Build-Project {
    if (-not (Test-Path -LiteralPath "$tomcatDir\lib\servlet-api.jar")) { throw "Tomcat is missing at $tomcatDir" }
    if (-not (Test-Path -LiteralPath $javaExe)) { throw "JDK is missing at $jdkDir. Set JAVA_HOME to your JDK folder." }
    New-Item -ItemType Directory -Path "$projectDir\build\web\WEB-INF\classes", "$projectDir\dist" -Force | Out-Null
    Copy-Item -Path "$projectDir\web\*" -Destination "$projectDir\build\web" -Recurse -Force
    $sources = @(Get-ChildItem -LiteralPath "$projectDir\src\java" -Filter '*.java' -Recurse -File | ForEach-Object FullName)
    & "$jdkDir\bin\javac.exe" --release 11 -encoding UTF-8 -cp "$tomcatDir\lib\servlet-api.jar;$projectDir\build\web\WEB-INF\lib\*" -d "$projectDir\build\web\WEB-INF\classes" @sources
    if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed.' }
    & "$jdkDir\bin\jar.exe" --create --file "$projectDir\dist\library.war" -C "$projectDir\build\web" .
    if ($LASTEXITCODE -ne 0) { throw 'WAR packaging failed.' }
    Write-Host 'Build successful: dist\library.war'
}

function Stop-ProjectTomcat {
    $recordFile = Join-Path $runtimeDir 'tomcat-process.json'
    if (-not (Test-Path -LiteralPath $recordFile)) { return }
    $record = Get-Content -LiteralPath $recordFile -Raw | ConvertFrom-Json
    $serverProcess = Get-Process -Id $record.Id -ErrorAction SilentlyContinue
    if ($serverProcess -and $serverProcess.StartTime.ToUniversalTime().Ticks -eq [long]$record.StartTicks) {
        & $javaExe "-Dcatalina.base=$tomcatDir" "-Dcatalina.home=$tomcatDir" -cp "$tomcatDir\bin\bootstrap.jar;$tomcatDir\bin\tomcat-juli.jar" org.apache.catalina.startup.Bootstrap stop
        if ($LASTEXITCODE -ne 0) { throw 'Tomcat shutdown failed; check .runtime\tomcat-stderr.log.' }
        if (-not $serverProcess.WaitForExit(15000)) { throw 'Tomcat is still shutting down. Try again shortly.' }
    }
}

try {
    if ($Action -eq 'Build') { Build-Project; exit 0 }
    if ($Action -eq 'Stop') {
        Stop-ProjectTomcat
        if (Test-Port 3306) {
            Assert-ProjectDatabase
            $dbPidFile = Join-Path $runtimeDir 'mysql.pid'
            $dbProcess = $null
            if (Test-Path -LiteralPath $dbPidFile) {
                $dbProcess = Get-Process -Id ([int](Get-Content -LiteralPath $dbPidFile -Raw).Trim()) -ErrorAction SilentlyContinue
            }
            & "$mysqlBin\mysqladmin.exe" --no-defaults --protocol=tcp --host=127.0.0.1 --port=3306 --user=root --connect-timeout=2 shutdown
            if ($LASTEXITCODE -ne 0) { throw 'MySQL shutdown failed.' }
            if ($dbProcess -and -not $dbProcess.WaitForExit(20000)) { throw 'MySQL is still finishing shutdown. Wait before restarting.' }
        }
        Write-Host 'Project servers stopped.'
        exit 0
    }

    if (-not (Test-Port 3306)) {
        if (-not (Test-Path -LiteralPath "$dataDir\mysql")) { throw 'The project database has not been initialized.' }
        $dbProcess = Start-Process -FilePath "$mysqlBin\mysqld.exe" -ArgumentList @("--defaults-file=`"$runtimeDir\mysql.ini`"") -WorkingDirectory $runtimeDir -WindowStyle Hidden -RedirectStandardOutput "$runtimeDir\mysql-stdout.log" -RedirectStandardError "$runtimeDir\mysql-stderr.log" -PassThru
        $deadline = (Get-Date).AddSeconds(30)
        while (-not (Test-Port 3306)) {
            if ($dbProcess.HasExited -or (Get-Date) -gt $deadline) { throw 'MySQL did not start. Read .runtime\mysql-error.log and mysql-stderr.log.' }
            Start-Sleep -Milliseconds 500
        }
    }
    Assert-ProjectDatabase
    $schemaCount = [int](Invoke-Database "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name='library_db';")
    if ($schemaCount -eq 0) {
        $sqlPath = (Join-Path $projectDir 'database\library.sql').Replace('\', '/')
        Invoke-Database "source $sqlPath" | Out-Null
        Write-Host 'Created library_db with the supplied sample records.'
    }
    $tableCount = [int](Invoke-Database "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='library_db' AND table_name IN ('users','books','members','issues');")
    if ($tableCount -ne 4) { throw 'library_db has an incomplete schema. Existing data was preserved; inspect the database before importing SQL.' }

    if ($Action -eq 'Database') {
        Write-Host 'Library database ready. NetBeans will deploy the application to Tomcat.'
        exit 0
    }

    Stop-ProjectTomcat
    if ((Test-Port 8080) -or (Test-Port 8005)) { throw 'Port 8080 or 8005 is in use by another server. Stop it before running this project.' }
    Build-Project
    $javaArgs = @("`"-Dcatalina.home=$tomcatDir`"", "`"-Dcatalina.base=$tomcatDir`"", "`"-Djava.io.tmpdir=$tomcatDir\temp`"", "`"-Djava.util.logging.config.file=$tomcatDir\conf\logging.properties`"", '-Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager', '-cp', "`"$tomcatDir\bin\bootstrap.jar;$tomcatDir\bin\tomcat-juli.jar`"", 'org.apache.catalina.startup.Bootstrap', 'start')
    $serverProcess = Start-Process -FilePath $javaExe -ArgumentList $javaArgs -WorkingDirectory $tomcatDir -WindowStyle Hidden -RedirectStandardOutput "$runtimeDir\tomcat-stdout.log" -RedirectStandardError "$runtimeDir\tomcat-stderr.log" -PassThru
    @{ Id = $serverProcess.Id; StartTicks = $serverProcess.StartTime.ToUniversalTime().Ticks.ToString(); Path = $javaExe } | ConvertTo-Json | Set-Content -LiteralPath "$runtimeDir\tomcat-process.json" -Encoding UTF8
    $ready = $false
    $deadline = (Get-Date).AddSeconds(45)
    while ((Get-Date) -lt $deadline -and -not $serverProcess.HasExited) {
        try {
            $response = Invoke-WebRequest -Uri ($url + 'login') -UseBasicParsing -TimeoutSec 3
            if ($response.StatusCode -eq 200 -and $response.Content -match 'name="username"') { $ready = $true; break }
        } catch { }
        Start-Sleep -Milliseconds 500
    }
    if (-not $ready) { throw 'The application did not become ready. Read .runtime\tomcat-stderr.log.' }
    Write-Host "Running: $url"
    Write-Host 'Login: admin / admin123'
    if ($OpenBrowser) { Start-Process $url }
} catch {
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}
