# Smart Parking Assistant
## Java Swing and Arduino UNO R3 over USB Serial

**Student:** [Your full name]  
**Course:** Course projects 2: Java  
**Institution:** RNU  
**Date:** [Submission date]

## 1. Project title and summary
The Smart Parking Assistant measures the distance between a vehicle model and an obstacle. An Arduino UNO R3 reads an HC-SR04 ultrasonic sensor and controls visual and audio warnings. A Java Swing desktop application communicates with the Arduino through USB Serial, displays live distance measurements, and allows the user to change the stop threshold and enable or disable the buzzer.

## 2. Overview and purpose
The purpose is to demonstrate an end-to-end Java ↔ Arduino application using a simple, documented, line-based serial protocol. The system has three distance zones:
- Safe: more than 20 cm above the configured stop threshold.
- Caution: above the stop threshold and within the next 20 cm.
- Stop: at or below the configured stop threshold.

The default stop threshold is 20 cm. The Java GUI can change it from 5 to 100 cm. This is a learning prototype and not a certified automotive safety device.

## 3. Components / bill of materials
| Component | Quantity | Purpose |
|---|---:|---|
| Arduino UNO R3 (KS0001 or compatible) | 1 | Main controller and USB serial interface |
| HC-SR04 ultrasonic sensor (KS0328) | 1 | Measures obstacle distance |
| KS0016 LED modules | 3 | Green, yellow and red distance indicators |
| KS0019 passive buzzer module | 1 | Audible stop warning |
| Jumper wires | As needed | Connections |
| USB cable | 1 | Power, programming and serial data |
| Breadboard | Optional | Organises wiring |

## 4. Wiring / circuit
| Module pin | Arduino UNO pin |
|---|---|
| HC-SR04 VCC | 5V |
| HC-SR04 GND | GND |
| HC-SR04 TRIG | D9 |
| HC-SR04 ECHO | D10 |
| Green LED module signal | D4 |
| Yellow LED module signal | D5 |
| Red LED module signal | D6 |
| Buzzer module signal | D3 |
| LED modules VCC | 5V (if required by module label) |
| LED modules GND | GND |
| Buzzer module VCC / GND | 5V / GND (confirm module labels) |

**Important wiring note:** the KS0016 inventory entry identifies a 3-pin LED module but does not show its detailed pinout. Check the printed S, V, and G labels or module documentation. Connect signal to the assigned digital pin, VCC to 5V, and GND to GND only if those labels match. If your module uses a different polarity, adjust the sketch. Do not connect any pin based only on wire colour.

`../assets/wiring.svg` is a conceptual wiring overview. Add a photograph of your actual wiring after assembly at `docs/images/hardware-photo.jpg`.

## 5. Java Swing GUI
The Java application includes serial port selection and refresh, connect/disconnect controls, live distance display, safe/caution/stop status, a 5–100 cm stop-threshold slider, buzzer checkbox, and serial event log. Add a genuine screenshot after running the application at `docs/images/gui-screenshot.png`.

## 6. Serial protocol
Communication settings: **9600 baud, 8 data bits, no parity, 1 stop bit (8-N-1)**. Messages are ASCII text, one message per line, terminated by newline.

| Direction | Example | Description |
|---|---|---|
| Arduino → Java | `STATUS:READY` | Startup / ready status |
| Arduino → Java | `DIST:42` | Measured distance in cm |
| Arduino → Java | `DIST:OUT_OF_RANGE` | No valid echo |
| Java → Arduino | `LIMIT:25` | Set stop threshold (5–100 cm) |
| Java → Arduino | `BUZZER:ON` | Enable buzzer |
| Java → Arduino | `BUZZER:OFF` | Disable buzzer |
| Java → Arduino | `PING` | Request ready response |
| Arduino → Java | `ACK:LIMIT:25` | Threshold accepted |
| Arduino → Java | `ACK:BUZZER:ON` | Buzzer command accepted |
| Arduino → Java | `ERROR:...` | Invalid command or value |

## 7. Implementation notes
### Arduino
The sketch configures the HC-SR04 trigger and echo pins, measures echo duration, converts it to centimetres, and updates LEDs and buzzer. Sensor sampling is scheduled with millis() at 150 ms intervals. Echo wait has a 25 ms timeout. Serial commands are collected until newline and validated before application.

### Java
The Java Swing interface uses Swing components. jSerialComm enumerates serial ports, opens the selected port at 9600 baud, and reads incoming messages on a background thread. UI updates are transferred to Swing's Event Dispatch Thread. The GUI sends threshold and buzzer commands when controls change.

## 8. Testing and results
**Do not fill this section with assumed results.** Complete the table after testing the physical circuit and Java application.

| Test | Procedure | Expected result | Actual result |
|---|---|---|---|
| T1 Serial connection | Connect UNO and select its port | GUI shows connected | [Record result] |
| T2 Distance telemetry | Move a flat object in front of sensor | GUI updates distance | [Record result] |
| T3 Safe zone | Place object beyond threshold + 20 cm | Green LED; safe label | [Record result] |
| T4 Caution zone | Place object between threshold and threshold + 20 cm | Yellow LED; caution label | [Record result] |
| T5 Stop zone | Place object at or below threshold | Red LED; stop label | [Record result] |
| T6 Buzzer toggle | Disable and enable buzzer in GUI | Buzzer follows checkbox in stop zone | [Record result] |
| T7 Threshold update | Change slider and approach new threshold | Arduino applies new threshold | [Record result] |
| T8 Disconnect | Disconnect from GUI or unplug USB | GUI handles disconnect without freezing | [Record result] |

**Measured results:** [After testing, summarize what worked, observed distances, and any issues.]

## 9. Reflection and conclusion
The project demonstrates sensor input, actuator output, Java Swing controls, USB serial communication, and structured technical documentation. Integration points to verify include selecting the correct serial port, closing Serial Monitor before Java connects, confirming module pin labels, and checking readings at different object angles. Possible future improvements include filtering noisy readings, adding calibration, recording parking sessions, or using a servo barrier.

## 10. Live demonstration plan
1. Show the real Arduino circuit and explain the HC-SR04, LEDs and buzzer.
2. Open the Java GUI and connect to the Arduino COM port.
3. Move an object from far to near and show live distance.
4. Demonstrate green, yellow and red zones.
5. Change the stop threshold in Java and show the new behavior.
6. Disable and re-enable the buzzer.
7. Explain one telemetry line and one Java command from the protocol.

## References
- RNU E-Learning, *Course Paper Handbook (Java Swing + Arduino)*, chapters 01–11.
- RNU Robotika equipment inventory, pages 1–5.
