# 测试基于文本的推荐功能
$response = Invoke-RestMethod -Uri "http://localhost:9090/product/recommend-by-text" -Method POST -Form @{ text = "蓝色牛仔布" }
Write-Output $response
