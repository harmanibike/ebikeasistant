/*
 * E-Bike Assistant — ESP32 BLE sensor bridge (starter firmware)
 * Board package: "esp32 by Espressif Systems" (Arduino IDE)
 * BLE UUIDs must match SensorBleManager.kt in the Android app.
 *
 * SAFETY:
 * - This starter sends null readings; it does NOT measure a traction battery.
 * - Do not connect battery, phase, or Hall wires directly to ESP32 GPIO.
 * - Add correctly rated, protected and isolated sensor interfaces before enabling readings.
 */

#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLEUtils.h>
#include <BLE2902.h>
#include <math.h>

static const char* DEVICE_NAME = "E-Bike Assistant Sensor";
static const char* SERVICE_UUID = "0000FFE0-0000-1000-8000-00805F9B34FB";
static const char* DATA_UUID    = "0000FFE1-0000-1000-8000-00805F9B34FB";

BLECharacteristic* dataCharacteristic = nullptr;
bool deviceConnected = false;
unsigned long lastNotify = 0;

// Sensor adapters intentionally return NAN until suitable hardware is installed.
float readPackVoltage() { return NAN; }
float readPackCurrent() { return NAN; }
float readSensorTemperature() { return NAN; }
float readMotorRpm() { return NAN; }
const char* readHallStatus() { return "NOT_CONFIGURED"; }

class ServerCallbacks : public BLEServerCallbacks {
  void onConnect(BLEServer* server) override {
    deviceConnected = true;
  }
  void onDisconnect(BLEServer* server) override {
    deviceConnected = false;
    BLEDevice::startAdvertising();
  }
};

String jsonNumber(float value, int decimals) {
  if (!isfinite(value)) return "null";
  return String(value, decimals);
}

String makePayload() {
  String json = "{";
  json += "\"voltage\":" + jsonNumber(readPackVoltage(), 2) + ",";
  json += "\"current\":" + jsonNumber(readPackCurrent(), 2) + ",";
  json += "\"temperature\":" + jsonNumber(readSensorTemperature(), 1) + ",";
  json += "\"rpm\":" + jsonNumber(readMotorRpm(), 0) + ",";
  json += "\"hall\":\"" + String(readHallStatus()) + "\"";
  json += "}";
  return json;
}

void setup() {
  Serial.begin(115200);
  BLEDevice::init(DEVICE_NAME);

  BLEServer* server = BLEDevice::createServer();
  server->setCallbacks(new ServerCallbacks());

  BLEService* service = server->createService(SERVICE_UUID);
  dataCharacteristic = service->createCharacteristic(
    DATA_UUID,
    BLECharacteristic::PROPERTY_READ | BLECharacteristic::PROPERTY_NOTIFY
  );
  dataCharacteristic->addDescriptor(new BLE2902());
  dataCharacteristic->setValue("{\"voltage\":null,\"current\":null,\"temperature\":null,\"rpm\":null,\"hall\":\"NOT_CONFIGURED\"}");
  service->start();

  BLEAdvertising* advertising = BLEDevice::getAdvertising();
  advertising->addServiceUUID(SERVICE_UUID);
  advertising->setScanResponse(true);
  advertising->start();

  Serial.println("E-Bike Assistant BLE ready; sensor readings are not configured.");
}

void loop() {
  if (deviceConnected && millis() - lastNotify >= 1000) {
    lastNotify = millis();
    String payload = makePayload();
    dataCharacteristic->setValue(payload.c_str());
    dataCharacteristic->notify();
    Serial.println(payload);
  }
  delay(10);
}
