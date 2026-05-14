param(
    [Parameter(Mandatory = $true)]
    [string]$JarPath,

    [Parameter(Mandatory = $true)]
    [string]$WorkingDirectory,

    [Parameter(Mandatory = $true)]
    [string]$StdoutLog,

    [Parameter(Mandatory = $true)]
    [string]$StderrLog
)

$env:UGOMALL_JWT_SECRET = 'abcdefghijklmnopqrstuvwxyz123456'

Start-Process -WindowStyle Hidden `
    -FilePath 'D:\devjava\JDK\jdk-17\jdk-17.0.12\bin\java.exe' `
    -ArgumentList @('-jar', $JarPath) `
    -WorkingDirectory $WorkingDirectory `
    -RedirectStandardOutput $StdoutLog `
    -RedirectStandardError $StderrLog
