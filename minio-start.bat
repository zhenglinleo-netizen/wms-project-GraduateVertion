@echo off
:: 切换编码为 UTF-8，避免中文乱码
chcp 65001 > nul
echo 正在启动MinIO服务...
:: 切换至程序目录
cd D:\MinIO\bin
:: 启动服务，指定数据目录、控制台端口，并允许匿名访问
minio.exe server D:\MinIO\data --console-address ":9001" --anonymous
pause