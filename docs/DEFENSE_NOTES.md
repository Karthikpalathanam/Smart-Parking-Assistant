# Live Defense — Smart Parking Assistant

## 60–90 second introduction
"My project is a Smart Parking Assistant. An HC-SR04 ultrasonic sensor measures the distance to an obstacle. The Arduino UNO converts the echo time into centimetres and selects a safe, caution or stop zone. Green, yellow and red LED modules show the zone, and an optional buzzer warns in the stop zone. A Java Swing desktop application connects to the Arduino through USB Serial. It displays the distance and lets the user change the stop threshold and enable or disable the buzzer."

## Demo sequence
1. Show the Arduino, sensor, LEDs and buzzer.
2. Start the Java application and select the UNO serial port.
3. Click Connect; point out STATUS:READY and incoming DIST: lines.
4. Move a flat object from far away toward the sensor.
5. Show green → yellow → red.
6. Change the threshold slider and demonstrate the new stop point.
7. Disable the buzzer, then enable it again.
8. Explain DIST:..., LIMIT:... and BUZZER:....

## Likely defense questions
**1. What is the purpose of the HC-SR04?** It measures distance by sending an ultrasonic pulse and timing the returning echo.

**2. How is distance calculated?** Distance in centimetres is approximately echo duration in microseconds × 0.0343 / 2. The division by two accounts for sound travelling to the object and back.

**3. Why is the protocol line-based?** Newline-delimited messages are simple to read, debug and parse consistently on both devices.

**4. What is the baud rate?** 9600 baud, with 8 data bits, no parity and one stop bit.

**5. Why does Java use a background reader thread?** Serial reads should not block Swing's Event Dispatch Thread; otherwise the interface can freeze.

**6. What happens if there is no echo?** The Arduino sends DIST:OUT_OF_RANGE and turns indicators and buzzer off.

**7. What happens if the user enters an invalid threshold?** Arduino accepts only values from 5 to 100 cm and returns an ERROR: message otherwise.

**8. Does this replace a real car parking sensor?** No. It is an educational prototype, not a certified automotive safety system.

## Small live changes to practise
- Change default stop threshold from 20 to 25 cm in the sketch.
- Change caution band from 20 cm to 30 cm.
- Change sample interval from 150 ms to 200 ms.
- Add a STATUS message when buzzer is disabled.
