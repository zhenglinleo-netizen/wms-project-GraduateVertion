@echo off

rem Start frontend service
echo Starting frontend service...
start "Frontend Service" cmd /c "cd wms-frontend && npm run dev"

rem Wait for frontend to start
echo Waiting for frontend service to start...
timeout /t 3 /nobreak >nul

rem Start backend service
echo Starting backend service...
start "Backend Service" cmd /c "cd wms-project && java -jar target\wms-0.0.1-SNAPSHOT.jar"

echo Services started successfully!
echo Frontend service: http://localhost:8080/
echo Backend service: http://localhost:9090/
echo Press any key to exit...
pause >nul