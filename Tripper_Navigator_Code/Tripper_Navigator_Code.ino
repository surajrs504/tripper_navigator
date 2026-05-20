#include <BluetoothSerial.h>
#include <Wire.h>
#include <U8g2lib.h>

BluetoothSerial SerialBT;

// SH1106 display
U8G2_SH1106_128X64_NONAME_F_HW_I2C u8g2(U8G2_R0);

String receivedText = "";
String lastMessage = "";

void setup() {

  Serial.begin(115200);

  // Bluetooth name
  SerialBT.begin("ESP32_TRIPPER");

  // Start display
  u8g2.begin();

  // Font
  u8g2.setFont(u8g2_font_6x12_tf);

  // Startup screen
  u8g2.clearBuffer();
  u8g2.drawStr(10, 30, "Waiting...");
  u8g2.sendBuffer();

  Serial.println("Ready...");
}

void loop() {

  if (SerialBT.available()) {

    String incoming = SerialBT.readStringUntil('\n');

    incoming.trim();

    // Avoid unnecessary redraw
    if (incoming != lastMessage) {

      lastMessage = incoming;

      Serial.println("Received: " + incoming);

      showNotification(incoming);
    }
  }

  delay(50);
}

void showNotification(String text) {

  u8g2.clearBuffer();

  // Title
  u8g2.setFont(u8g2_font_ncenB08_tr);
  u8g2.drawStr(0, 12, "Notification");

  // Message font
  u8g2.setFont(u8g2_font_6x12_tf);

  // Convert String -> char array
  char buffer[200];

  text.toCharArray(buffer, sizeof(buffer));

  // Draw multi-line wrapped text
  int y = 28;

  int maxCharsPerLine = 20;

  for (int i = 0; i < strlen(buffer); i += maxCharsPerLine) {

    char line[25];

    strncpy(line, buffer + i, maxCharsPerLine);

    line[maxCharsPerLine] = '\0';

    u8g2.drawStr(0, y, line);

    y += 12;

    // Stop if screen full
    if (y > 62) {
      break;
    }
  }

  u8g2.sendBuffer();
}