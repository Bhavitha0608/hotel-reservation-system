@echo off
echo Building Hotel Reservation System...
if not exist bin mkdir bin

javac -d bin -sourcepath src src/com/hotel/app/Main.java

if %ERRORLEVEL% EQU 0 (
    echo Compilation successful! Starting Hotel Reservation System...
    java -cp bin com.hotel.app.Main %*
) else (
    echo Compilation failed. Please check Java SDK installation.
    pause
)
