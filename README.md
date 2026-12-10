# Smart Parking Assistant

Arduino UNO + HC-SR04 parking distance indicator with a Java Swing desktop monitor.

## Project contents
- `arduino/SmartParkingAssistant.ino` — Arduino firmware
- `java-app/` — Java 17 + Maven Swing desktop application
- `wokwi/` — Wokwi circuit and simulation sketch
- `docs/report.md` — English project report
- `docs/index.html` — project documentation website for GitHub Pages
- `docs/Smart_Parking_Assistant_Presentation.pptx` — presentation
- `assets/wiring.svg` — wiring illustration

## Hardware
- Arduino UNO R3
- HC-SR04 ultrasonic sensor (TRIG D9, ECHO D10)
- Green / yellow / red LEDs (D4 / D5 / D6), each with a 220Ω series resistor
- Buzzer (D3)

## Software
- Java 17 and Maven
- jSerialComm 2.11.0
- Serial speed: 9600 baud, 8-N-1

## Important status note
The source package is prepared, but the physical circuit and end-to-end serial connection must be tested on actual hardware. A Wokwi simulation does not prove the physical Java-to-Arduino USB serial connection. Add genuine screenshots and measured test results after completing those tests.
