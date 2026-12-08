$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

$env:DBU_DB_URL = 'jdbc:mysql://localhost:3306/dbu_registrar?connectTimeout=5000&socketTimeout=10000&serverTimezone=UTC'

$username = Read-Host 'MySQL username (press Enter for root)'
if ([string]::IsNullOrWhiteSpace($username)) {
    $username = 'root'
}
$env:DBU_DB_USER = $username

$securePassword = Read-Host 'MySQL password' -AsSecureString
$passwordPointer = [IntPtr]::Zero
try {
    $passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
    $env:DBU_DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    & mvn exec:java '-Dexec.mainClass=com.dbu.cgpa.swing.RegistrarSystemWinApp'
    exit $LASTEXITCODE
} finally {
    $env:DBU_DB_PASSWORD = $null
    if ($passwordPointer -ne [IntPtr]::Zero) {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    }
    $securePassword.Dispose()
}
