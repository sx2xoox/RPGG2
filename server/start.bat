@echo off
chcp 65001 >nul
cd /d "%~dp0"
where java >nul 2>nul || (echo Java 25 가 필요합니다. https://adoptium.net 에서 설치한 뒤 다시 실행하세요. & pause & exit /b 1)
if not exist fabric-server.jar curl -fL -o fabric-server.jar https://meta.fabricmc.net/v2/versions/loader/26.4/0.20.1/2.0.1/server/jar || (echo 서버 파일을 받지 못했습니다. 인터넷 연결을 확인하세요. & pause & exit /b 1)
if not exist eula.txt (
  echo 서버를 열려면 마인크래프트 사용권 계약에 동의해야 합니다. https://aka.ms/MinecraftEULA
  choice /c YN /m "동의합니까"
  if errorlevel 2 exit /b 1
  echo eula=true>eula.txt
)
java -Xms2G -Xmx6G -XX:+UseZGC -jar fabric-server.jar nogui
pause
