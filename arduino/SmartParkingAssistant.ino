// Smart Parking Assistant — Arduino UNO R3
// HC-SR04 + 3 LED modules + passive buzzer module
// USB Serial protocol: one message per line, 9600 baud.

const byte TRIG_PIN = 9;
const byte ECHO_PIN = 10;
const byte GREEN_LED = 4;
const byte YELLOW_LED = 5;
const byte RED_LED = 6;
const byte BUZZER_PIN = 3;

const unsigned long SAMPLE_INTERVAL_MS = 150;
const unsigned long ECHO_TIMEOUT_US = 25000UL;

int stopLimitCm = 20;
bool buzzerEnabled = true;
unsigned long lastSampleMs = 0;
String inputLine;

void setup() {
  pinMode(TRIG_PIN, OUTPUT);
  pinMode(ECHO_PIN, INPUT);
  pinMode(GREEN_LED, OUTPUT);
  pinMode(YELLOW_LED, OUTPUT);
  pinMode(RED_LED, OUTPUT);
  pinMode(BUZZER_PIN, OUTPUT);
  digitalWrite(TRIG_PIN, LOW);
  setLeds(false, false, false);
  noTone(BUZZER_PIN);
  Serial.begin(9600);
  Serial.println("STATUS:READY");
  Serial.println("INFO:SmartParkingAssistant");
}

void loop() {
  readSerialCommands();
  unsigned long now = millis();
  if (now - lastSampleMs >= SAMPLE_INTERVAL_MS) {
    lastSampleMs = now;
    int distanceCm = measureDistanceCm();
    if (distanceCm > 0) {
      updateParkingIndicators(distanceCm);
      Serial.print("DIST:");
      Serial.println(distanceCm);
    } else {
      setLeds(false, false, false);
      noTone(BUZZER_PIN);
      Serial.println("DIST:OUT_OF_RANGE");
    }
  }
}

int measureDistanceCm() {
  digitalWrite(TRIG_PIN, LOW);
  delayMicroseconds(2);
  digitalWrite(TRIG_PIN, HIGH);
  delayMicroseconds(10);
  digitalWrite(TRIG_PIN, LOW);
  unsigned long duration = pulseIn(ECHO_PIN, HIGH, ECHO_TIMEOUT_US);
  if (duration == 0) return -1;
  int cm = (int)(duration * 0.0343 / 2.0);
  if (cm < 2 || cm > 400) return -1;
  return cm;
}

void updateParkingIndicators(int cm) {
  bool green = cm > stopLimitCm + 20;
  bool yellow = cm > stopLimitCm && cm <= stopLimitCm + 20;
  bool red = cm <= stopLimitCm;
  setLeds(green, yellow, red);
  if (buzzerEnabled && red) {
    if ((millis() / 250) % 2 == 0) tone(BUZZER_PIN, 1800);
    else noTone(BUZZER_PIN);
  } else {
    noTone(BUZZER_PIN);
  }
}

void setLeds(bool green, bool yellow, bool red) {
  digitalWrite(GREEN_LED, green ? HIGH : LOW);
  digitalWrite(YELLOW_LED, yellow ? HIGH : LOW);
  digitalWrite(RED_LED, red ? HIGH : LOW);
}

void readSerialCommands() {
  while (Serial.available() > 0) {
    char c = (char)Serial.read();
    if (c == '\n' || c == '\r') {
      if (inputLine.length() > 0) {
        processCommand(inputLine);
        inputLine = "";
      }
    } else if (inputLine.length() < 48) {
      inputLine += c;
    } else {
      inputLine = "";
      Serial.println("ERROR:COMMAND_TOO_LONG");
    }
  }
}

void processCommand(String command) {
  command.trim();
  command.toUpperCase();
  if (command.startsWith("LIMIT:")) {
    int value = command.substring(6).toInt();
    if (value >= 5 && value <= 100) {
      stopLimitCm = value;
      Serial.print("ACK:LIMIT:");
      Serial.println(stopLimitCm);
    } else {
      Serial.println("ERROR:LIMIT_RANGE_5_TO_100");
    }
  } else if (command == "BUZZER:ON") {
    buzzerEnabled = true;
    Serial.println("ACK:BUZZER:ON");
  } else if (command == "BUZZER:OFF") {
    buzzerEnabled = false;
    noTone(BUZZER_PIN);
    Serial.println("ACK:BUZZER:OFF");
  } else if (command == "PING") {
    Serial.println("STATUS:READY");
  } else {
    Serial.println("ERROR:UNKNOWN_COMMAND");
  }
}
