WOKWI SIMULATION

1. Open https://wokwi.com/ and create an Arduino Uno project.
2. Add the HC-SR04 sensor, three LEDs, three 220-ohm resistors, and a buzzer.
3. Wire the sensor: VCC to 5V, GND to GND, TRIG to D9, ECHO to D10.
4. Wire green/yellow/red LED anodes to D4/D5/D6 respectively, each through its own 220-ohm series resistor; connect each cathode to GND.
5. Wire buzzer positive to D3 and negative to GND.
6. Copy the sketch from this folder into the Wokwi code editor and use diagram.json as the circuit layout.
7. Start simulation and open Serial Monitor. Try PING, LIMIT:25, BUZZER:OFF, BUZZER:ON.
8. Change the HC-SR04 distance property to test zones. With threshold 20 cm: 100 cm = green, 35 cm = yellow, 15 cm = red.

Note: Wokwi Serial Monitor is not a physical USB COM port. Test the Java Swing serial application with a real Arduino board.
