#include <BluetoothSerial.h>
#include <Wire.h>
#include <U8g2lib.h>

BluetoothSerial SerialBT;

// OLED
U8G2_SH1106_128X64_NONAME_F_HW_I2C u8g2(U8G2_R0);

String direction = "";
int distanceVal = 0;
String lastMessage = "";

void setup() {

  Serial.begin(115200);

  SerialBT.begin("ESP32_TRIPPER");

  u8g2.begin();

  Serial.println("Navigation Ready");
}

void loop() {

  if (SerialBT.available()) {

    String incoming = SerialBT.readStringUntil('\n');

    incoming.trim();

    if (incoming != lastMessage) {

      lastMessage = incoming;

      Serial.println("Received: " + incoming);

      parseData(incoming);

      updateDisplay();
    }
  }

  delay(50);
}

void parseData(String data) {

  int commaIndex = data.indexOf(',');

  if (commaIndex != -1) {

    direction = data.substring(0, commaIndex);

    distanceVal =
      data.substring(commaIndex + 1).toInt();
  }
}

void updateDisplay() {

  u8g2.clearBuffer();

  // Draw navigation icon
  if (direction == "LEFT") {

    drawLeftArrow();

  } else if (direction == "RIGHT") {

    drawRightArrow();

  } else if (direction == "STRAIGHT") {

    drawStraightArrow();

  } else if (direction == "UTURN_LEFT") {

    drawUTurnLeft();

  } else if (direction == "UTURN_RIGHT") {

    drawUTurnRight();

  } else if (direction == "SLIGHT_LEFT") {

    drawSlightLeft();

  } else if (direction == "SLIGHT_RIGHT") {

    drawSlightRight();

  } else if (direction == "ROUNDABOUT_LEFT") {

    drawRoundaboutLeft();

  } else if (direction == "ROUNDABOUT_RIGHT") {

    drawRoundaboutRight();

  } else if (direction == "DESTINATION") {

    drawDestination();
  }

  // Distance text
  u8g2.setFont(u8g2_font_ncenB14_tr);

  char distStr[20];

  sprintf(distStr, "%d m", distanceVal);

  int textWidth =
    u8g2.getStrWidth(distStr);

  u8g2.drawStr(
    (128 - textWidth) / 2,
    62,
    distStr
  );

  u8g2.sendBuffer();
}

void drawLeftArrow() {

  u8g2.drawTriangle(20, 32, 50, 10, 50, 54);
  u8g2.drawBox(50, 28, 50, 8);
}

void drawRightArrow() {

  u8g2.drawTriangle(108, 32, 78, 10, 78, 54);
  u8g2.drawBox(28, 28, 50, 8);
}

void drawStraightArrow() {

  u8g2.drawTriangle(64, 10, 40, 40, 88, 40);
  u8g2.drawBox(60, 40, 8, 20);
}

void drawUTurnLeft() {

  u8g2.drawCircle(50, 32, 18);

  u8g2.drawTriangle(20, 32, 40, 20, 40, 44);
}

void drawUTurnRight() {

  u8g2.drawCircle(78, 32, 18);

  u8g2.drawTriangle(108, 32, 88, 20, 88, 44);
}

void drawSlightLeft() {

  u8g2.drawLine(90, 50, 40, 20);

  u8g2.drawTriangle(35, 18, 50, 18, 40, 5);
}

void drawSlightRight() {

  u8g2.drawLine(40, 50, 90, 20);

  u8g2.drawTriangle(85, 5, 95, 18, 80, 18);
}

void drawRoundaboutLeft() {

  u8g2.drawCircle(64, 30, 18);

  u8g2.drawTriangle(35, 30, 50, 20, 50, 40);
}

void drawRoundaboutRight() {

  u8g2.drawCircle(64, 30, 18);

  u8g2.drawTriangle(93, 30, 78, 20, 78, 40);
}

void drawDestination() {

  u8g2.drawFrame(34, 10, 60, 40);

  u8g2.drawStr(40, 35, "END");
}