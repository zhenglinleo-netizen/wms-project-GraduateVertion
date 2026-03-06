# 测试登录 API
$body = '{"account":"123456789","password":"admin123"}';
Invoke-WebRequest -Uri "http://localhost:9090/user/login" -Method POST -ContentType "application/json" -Body $body -UseBasicParsing;
