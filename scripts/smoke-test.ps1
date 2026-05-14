param(
    [string]$GatewayBaseUrl = "http://127.0.0.1:8000",
    [string]$Password = "abc12345",
    [string]$PaymentChannel = "ALIPAY",
    [switch]$OutputJson
)

$ErrorActionPreference = "Stop"

function Invoke-Api {
    param(
        [ValidateSet("GET", "POST", "PUT", "DELETE")]
        [string]$Method,
        [string]$Path,
        [hashtable]$Headers,
        $Body,
        [switch]$AllowError
    )

    $uri = if ($Path.StartsWith("http://") -or $Path.StartsWith("https://")) { $Path } else { "$GatewayBaseUrl$Path" }
    $params = @{
        Method      = $Method
        Uri         = $uri
        ErrorAction = "Stop"
    }
    if ($Headers) {
        $params.Headers = $Headers
    }
    if ($PSBoundParameters.ContainsKey("Body") -and $null -ne $Body) {
        $params.ContentType = "application/json"
        $params.Body = ($Body | ConvertTo-Json -Compress)
    }

    try {
        $data = Invoke-RestMethod @params
        return [PSCustomObject]@{
            StatusCode = 200
            Data       = $data
            RawBody    = $null
        }
    }
    catch {
        $response = $_.Exception.Response
        if (-not $response) {
            throw
        }
        $statusCode = [int]$response.StatusCode
        $rawBody = ""
        $stream = $response.GetResponseStream()
        if ($stream) {
            $reader = New-Object IO.StreamReader($stream)
            $rawBody = $reader.ReadToEnd()
            $reader.Close()
        }
        $data = $null
        if ($rawBody) {
            try {
                $data = $rawBody | ConvertFrom-Json
            }
            catch {
                $data = $null
            }
        }

        if (-not $AllowError) {
            throw "HTTP $statusCode @ $uri, body: $rawBody"
        }
        return [PSCustomObject]@{
            StatusCode = $statusCode
            Data       = $data
            RawBody    = $rawBody
        }
    }
}

function Assert-ApiSuccess {
    param(
        $Response,
        [string]$StepName
    )
    if ($null -eq $Response) {
        throw "$StepName failed: empty response."
    }
    if ($Response.StatusCode -lt 200 -or $Response.StatusCode -ge 300) {
        throw "$StepName failed: HTTP $($Response.StatusCode), body: $($Response.RawBody)"
    }
    if ($null -eq $Response.Data) {
        throw "$StepName failed: empty body."
    }
    if ($null -eq $Response.Data.code) {
        throw "$StepName failed: missing result code."
    }
    if ([int]$Response.Data.code -ne 0) {
        throw "$StepName failed: business code=$($Response.Data.code), message=$($Response.Data.message)"
    }
    return $Response.Data
}

try {
    $ts = [DateTimeOffset]::Now.ToUnixTimeSeconds()
    $username = "smoke$ts"
    $nickname = "smoke$ts"

    $register = Assert-ApiSuccess (Invoke-Api -Method POST -Path "/auth/register" -Body @{
            username = $username
            password = $Password
            nickname = $nickname
        }) "register"
    $userId = [long]$register.data.userId

    $login = Assert-ApiSuccess (Invoke-Api -Method POST -Path "/auth/login" -Body @{
            username = $username
            password = $Password
        }) "login"
    $accessToken = [string]$login.data.accessToken
    $refreshToken = [string]$login.data.refreshToken
    if ([string]::IsNullOrWhiteSpace($accessToken) -or [string]::IsNullOrWhiteSpace($refreshToken)) {
        throw "login failed: token is empty."
    }
    $authHeaders = @{ Authorization = "Bearer $accessToken" }

    $refresh = Assert-ApiSuccess (Invoke-Api -Method POST -Path "/auth/refresh" -Body @{
            refreshToken = $refreshToken
        }) "refresh"

    $productCreate = Assert-ApiSuccess (Invoke-Api -Method POST -Path "/product/admin" -Headers $authHeaders -Body @{
            name  = "Smoke-$ts"
            price = 19.90
            stock = 50
        }) "product create"
    $productId = [long]$productCreate.data

    $null = Assert-ApiSuccess (Invoke-Api -Method GET -Path "/product/public/$productId") "product detail"
    $null = Assert-ApiSuccess (Invoke-Api -Method GET -Path "/product/public/list?pageNum=1&pageSize=10") "product list"

    $null = Assert-ApiSuccess (Invoke-Api -Method POST -Path "/cart/items" -Headers $authHeaders -Body @{
            productId = $productId
            quantity  = 2
        }) "cart add"
    $cartList1 = Assert-ApiSuccess (Invoke-Api -Method GET -Path "/cart/items" -Headers $authHeaders) "cart list #1"

    $null = Assert-ApiSuccess (Invoke-Api -Method PUT -Path "/cart/items/$productId/quantity" -Headers $authHeaders -Body @{
            quantity = 3
        }) "cart update"
    $cartList2 = Assert-ApiSuccess (Invoke-Api -Method GET -Path "/cart/items" -Headers $authHeaders) "cart list #2"

    $orderCreate = Assert-ApiSuccess (Invoke-Api -Method POST -Path "/order" -Headers $authHeaders -Body @{
            productId = $productId
            quantity  = 3
            unitPrice = 19.90
        }) "order create"
    $orderId = [long]$orderCreate.data

    $orderDetailBeforePay = Assert-ApiSuccess (Invoke-Api -Method GET -Path "/order/$orderId" -Headers $authHeaders) "order detail before pay"

    $paymentCreate = Assert-ApiSuccess (Invoke-Api -Method POST -Path "/payment" -Headers $authHeaders -Body @{
            orderId = $orderId
            amount  = 59.70
            channel = $PaymentChannel
        }) "payment create"
    $paymentNo = [string]$paymentCreate.data.paymentNo
    if ([string]::IsNullOrWhiteSpace($paymentNo)) {
        throw "payment create failed: paymentNo is empty."
    }

    $paymentDetailBeforeSuccess = Assert-ApiSuccess (Invoke-Api -Method GET -Path "/payment/$paymentNo" -Headers $authHeaders) "payment detail before success"
    $null = Assert-ApiSuccess (Invoke-Api -Method POST -Path "/payment/$paymentNo/success" -Headers $authHeaders) "payment success"
    $paymentDetailAfterSuccess = Assert-ApiSuccess (Invoke-Api -Method GET -Path "/payment/$paymentNo" -Headers $authHeaders) "payment detail after success"
    $orderDetailAfterPay = Assert-ApiSuccess (Invoke-Api -Method GET -Path "/order/$orderId" -Headers $authHeaders) "order detail after pay"

    $null = Assert-ApiSuccess (Invoke-Api -Method POST -Path "/auth/logout" -Headers $authHeaders) "logout"

    $postLogout = Invoke-Api -Method GET -Path "/cart/items" -Headers $authHeaders -AllowError
    if ($postLogout.StatusCode -ne 401) {
        throw "post-logout auth check failed: expected HTTP 401, actual HTTP $($postLogout.StatusCode)."
    }

    $summary = [PSCustomObject]@{
        runAt                          = (Get-Date).ToString("yyyy-MM-dd HH:mm:ss")
        gateway                        = $GatewayBaseUrl
        username                       = $username
        userId                         = $userId
        productId                      = $productId
        orderId                        = $orderId
        paymentNo                      = $paymentNo
        refreshCode                    = [int]$refresh.code
        cartItemCountAfterAdd          = @($cartList1.data).Count
        cartFirstItemQuantityAfterEdit = $cartList2.data[0].quantity
        orderStatusBeforePay           = $orderDetailBeforePay.data.status
        paymentStatusBeforeSuccess     = $paymentDetailBeforeSuccess.data.status
        paymentStatusAfterSuccess      = $paymentDetailAfterSuccess.data.status
        orderStatusAfterPay            = $orderDetailAfterPay.data.status
        postLogoutStatus               = $postLogout.StatusCode
        passed                         = $true
    }

    if ($OutputJson) {
        $summary | ConvertTo-Json -Depth 6
    }
    else {
        Write-Host "Smoke test passed."
        $summary | Format-List
    }
}
catch {
    Write-Error "Smoke test failed: $($_.Exception.Message)"
    exit 1
}
