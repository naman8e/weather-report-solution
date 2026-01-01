package com.weather.report.reports;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

import com.weather.report.reports.NetworkReport;

//implementation of network report interface

public class NetworkReportImpl implements NetworkReport {
    
    private final String code;
    private final String startDate;
    private final String endDate;
    private final long numberOfMeasurements;
    private final Collection<String> mostActiveGateways;
    private final Collection<String> leastActiveGateways;
    private final Map<String, Double> gatewaysLoadRatio;
    private final SortedMap<Range<LocalDateTime>, Long> histogram;


    public NetworkReportImpl(
      String code,
      String startDate,
      String endDate,
      long numberOfMeasurements,
      Collection<String> mostActiveGateways,
      Collection<String> leastActiveGateways,
      Map<String, Double> gatewaysLoadRatio,
      SortedMap<Range<LocalDateTime>, Long> histogram) {

      this.code = code;
    this.startDate = startDate;
    this.endDate = endDate;
    this.numberOfMeasurements = numberOfMeasurements;
    this.mostActiveGateways = mostActiveGateways;
    this.leastActiveGateways = leastActiveGateways;
    this.gatewaysLoadRatio = gatewaysLoadRatio;
    this.histogram = histogram;
  }

    @Override
    public String getCode() {
        // TODO Auto-generated method stub
       return code;
    }

    @Override
    public String getStartDate() {
        return startDate;
        // TODO Auto-generated method stub
    }

    @Override
    public String getEndDate() {
        return endDate;
        // TODO Auto-generated method stub
    }

    @Override
    public long getNumberOfMeasurements() {
        // TODO Auto-generated method stub
      return numberOfMeasurements;
    }
    @Override
    public Collection<String> getMostActiveGateways() {
        // TODO Auto-generated method stub
        return mostActiveGateways;
    }

    @Override
    public Collection<String> getLeastActiveGateways() {
        // TODO Auto-generated method stub
        return leastActiveGateways;
    }

    @Override
    public Map<String, Double> getGatewaysLoadRatio() {
        // TODO Auto-generated method stub
        return gatewaysLoadRatio;
    }

    @Override
    public SortedMap<Range<LocalDateTime>, Long> getHistogram() {
        // TODO Auto-generated method stub
       return histogram;
    }

    public static class TimeRange implements Range<LocalDateTime> {
        private final LocalDateTime start;
        private final LocalDateTime end;
        private final ChronoUnit unit;
        private final boolean isLast;

        public TimeRange(LocalDateTime start, LocalDateTime end, ChronoUnit unit, boolean isLast) {
            this.start = start;
            this.end = end;
            this.unit = unit;
            this.isLast = isLast;
        }

        @Override
        public LocalDateTime getStart() {
            return start;
        }

        @Override
        public LocalDateTime getEnd() {
            return end;
        }

        
        public ChronoUnit getUnit() {
            return unit;
        }

        @Override
        public boolean contains(LocalDateTime value) {
            if ( value == null) {
                return false;
            }
        boolean afterStart = !value.isBefore(start);
        
        if(isLast) {
            boolean beforeOrAtEnd = !value.isAfter(end);
            return afterStart && beforeOrAtEnd;

        }else {
            boolean beforeEnd = value.isBefore(end);
            return afterStart && beforeEnd;
        }
        }

        @Override
        public String toString() {
            return String.format("[%s, %s%s %s", start, end, isLast ? "]" : ")", unit);
        }

    }

}
