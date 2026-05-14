@echo off
powershell -ExecutionPolicy Bypass -File E:\AI-Codes\IDEA\Ugomall\scripts\start-service.ps1 -JarPath E:\AI-Codes\IDEA\Ugomall\ugomall-user\target\ugomall-user.jar -WorkingDirectory E:\AI-Codes\IDEA\Ugomall\ugomall-user -StdoutLog E:\AI-Codes\IDEA\Ugomall\ugomall-user\target\user.out.log -StderrLog E:\AI-Codes\IDEA\Ugomall\ugomall-user\target\user.err.log
