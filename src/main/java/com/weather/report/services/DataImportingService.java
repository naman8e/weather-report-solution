package com.weather.report.services;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;

import com.weather.report.WeatherReport;
import com.weather.report.model.ThresholdType;
import com.weather.report.model.entities.Network;
import com.weather.report.model.entities.Operator;
import com.weather.report.model.entities.Threshold;
import com.weather.report.repositories.MeasurementRepository;
import com.weather.report.model.entities.Measurement;
import com.weather.report.model.entities.Sensor;
import com.weather.report.repositories.CRUDRepository;

/**
 * Service responsible for importing measurements from CSV files and validating
 * them
 * against sensor thresholds, triggering notifications when needed (see README).
 */
public class DataImportingService {

  private DataImportingService(){
  
    // utility class
  }

  /**
   * Reads measurements from CSV files, persists them through repositories and
   * invokes {@link #checkMeasurement(Measurement)} after each insertion. 
   * The time window format and CSV location are defined in the README.
   *
   * @param filePath path to the CSV file to import
   */
  public static void storeMeasurements(String filePath) {
    MeasurementRepository measurementRepo = new MeasurementRepository();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(WeatherReport.DATE_FORMAT);
    
    try (BufferedReader br = new BufferedReader(new FileReader(filePath))){

      String line;
      boolean isFirstLine = true;

      while ((line = br.readLine())!= null) {
        if (isFirstLine) {
          isFirstLine = false;
          continue;
        }
      

      line = line.trim();
      if(line.isEmpty()) {
        continue;
      }

      try {
        Measurement measurement = parseLine(line,formatter);
        measurement = measurementRepo.create(measurement);
        checkMeasurement(measurement);
      } catch (Exception e){
        System.err.println("Error processing line:" + line);
        e.printStackTrace();
      }

    }
    // TODO
  } catch (IOException e) {
    throw new RuntimeException("Error reading file: " + filePath, e);
  }
}


private static Measurement parseLine(String line, DateTimeFormatter formatter) {
  String[] parts = line.split(",");
  if (parts.length < 5) {
    throw new IllegalArgumentException("Invalid CSV line format: " + line);

  }
  String dateStr = parts[0].trim();
  String networkCode = parts[1].trim();
  String gatewayCode = parts[2].trim();
  String sensorCode = parts[3].trim();
  String valueStr = parts[4].trim();

LocalDateTime timestamp = LocalDateTime.parse(dateStr, formatter);
double value = Double.parseDouble(valueStr);
return new Measurement(networkCode, gatewayCode, sensorCode, value, timestamp);
}

  /**
   * Validates the saved measurement against the threshold of the corresponding
   * sensor
   * and notifies operators when the value is out of bounds. To be implemented in
   * R1.
   *
   * @param measurement newly stored measurement
   */
  private static void checkMeasurement(Measurement measurement) {
    /***********************************************************************/
    /* Do not change these lines, use currentSensor to check for possible */
    /* threshold violation, tests mocks this db interaction */
    /***********************************************************************/
    CRUDRepository<Sensor, String> sensorRepository = new CRUDRepository<>(Sensor.class);
    Sensor currentSensor = sensorRepository.read().stream()
        .filter(s -> measurement.getSensorCode().equals(s.getCode()))
        .findFirst()
        .orElse(null);
    /***********************************************************************/
  if (currentSensor == null) {
    return;
  }
  Threshold threshold = currentSensor.getThreshold();

  if (threshold == null){
    return;
  }

  boolean isViolation = checkThresholdViolation(measurement.getValue(), threshold.getValue(), threshold.getType());
  if (isViolation) {
    CRUDRepository<Network, String> networkRepo = new CRUDRepository<>(Network.class);
    Network network = networkRepo.read(measurement.getNetworkCode());

    if (network != null){
      Collection<Operator> operators = network.getOperators();
      AlertingService.notifyThresholdViolation(operators, currentSensor.getCode());

    }
  }
}
private static boolean checkThresholdViolation(double measuredValue,double thresholdValue, ThresholdType type) {
  return switch(type) {
    case GREATER_THAN -> measuredValue > thresholdValue;
    case LESS_THAN -> measuredValue < thresholdValue;
    case GREATER_OR_EQUAL -> measuredValue >= thresholdValue;
    case LESS_OR_EQUAL -> measuredValue <= thresholdValue;
    case EQUAL -> Math.abs(measuredValue - thresholdValue) < 0.0001;
    case NOT_EQUAL -> Math.abs(measuredValue - thresholdValue) >= 0.0001;
  };
}

}
