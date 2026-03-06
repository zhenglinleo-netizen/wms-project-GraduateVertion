# 启动后端服务
Write-Host "正在启动后端服务..." -ForegroundColor Green
Set-Location "D:\Graduate_design\application\wms-project-main\wms-project"
Start-Process powershell -ArgumentList "-NoExit","-Command mvn spring-boot:run" -WindowStyle Normal

# 等待后端启动
Start-Sleep -Seconds 10

# 启动前端服务
Write-Host "正在启动前端服务..." -ForegroundColor Green
Set-Location "D:\Graduate_design\application\wms-project-main\wms-frontend"
Start-Process powershell -ArgumentList "-NoExit","-Command npm run dev" -WindowStyle Normal

Write-Host "前后端服务已启动！" -ForegroundColor Yellow
Write-Host "后端服务: http://localhost:9090" -ForegroundColor Cyan
Write-Host "前端服务: http://localhost:3000" -ForegroundColor Cyan