package helpers;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import models.VehicleMaintenanceRecord;

/**
 * Provides reporting and aggregation helpers for maintenance record
 * collections.
 */
public class Calculation {
    private ArrayList<VehicleMaintenanceRecord> data;

    /**
     * Creates a calculation helper over the supplied records.
     *
     * @param data maintenance records used for report calculations
     */
    public Calculation(ArrayList<VehicleMaintenanceRecord> data) {
        this.data = data;
    }

    /**
     * Calculates the total service cost for each vehicle model.
     *
     * @return a map of vehicle model to total service cost
     */
    public HashMap<String, Double> getTotalCostByVehicle() {
        HashMap<String, Double> map = new HashMap<>();
        for (VehicleMaintenanceRecord record : data) {
            String key = record.getVehicleModel();
            if (map.containsKey(key)) {
                map.put(key, map.get(key) + record.getServiceCost());
            } else {
                map.put(key, record.getServiceCost());
            }
        }

        return map;
    }

    /**
     * Calculates service costs grouped first by vehicle model and then by
     * service type.
     *
     * @return nested cost totals by vehicle model and service type
     */
    public HashMap<String, HashMap<String, Double>> getCostByVehicleCategory() {
        HashMap<String, HashMap<String, Double>> vehicleMap = new HashMap<>();

        for (VehicleMaintenanceRecord record : data) {
            String vehicle = record.getVehicleModel();
            if (vehicleMap.containsKey(vehicle)) {
                HashMap<String, Double> serviceMap = vehicleMap.get(vehicle);
                String category = record.getServiceType();
                double cost = record.getServiceCost();
                if (serviceMap.containsKey(category)) {
                    serviceMap.put(category, serviceMap.get(category) + cost);
                } else {
                    serviceMap.put(category, cost);

                }
            } else {
                HashMap<String, Double> serviceMap = new HashMap<>();
                serviceMap.put(record.getServiceType(), record.getServiceCost());
                vehicleMap.put(vehicle, serviceMap);
            }
        }

        return vehicleMap;
    }

    /**
     * Counts how many records exist for each service type.
     *
     * @return a map of service type to occurrence count
     */
    public HashMap<String, Integer> getServiceCount() {
        HashMap<String, Integer> serviceMap = new HashMap<>();

        for (VehicleMaintenanceRecord record : data) {
            String service = record.getServiceType();
            if (serviceMap.containsKey(service)) {
                serviceMap.put(service, serviceMap.get(service) + 1);
            } else {
                serviceMap.put(service, 1);
            }
        }
        return serviceMap;
    }

    /**
     * Converts service counts into percentage distribution by service type.
     *
     * @return a map of service type to percentage of total records
     */
    public HashMap<String, Double> getServiceTypeDistribution() {
        HashMap<String, Integer> map = getServiceCount();

        int total = 0;
        for (Integer frequency : map.values()) {
            total += frequency;
        }

        HashMap<String, Double> serviceMap = new HashMap<>();
        if (total == 0) {
            return serviceMap;
        }
        for (String service : map.keySet()) {
            int value = map.get(service);
            serviceMap.put(service, (value * 100.0) / total);
        }

        return serviceMap;
    }

    // Upcoming Services Alert:
    // returns records whose nextServiceDue is from today up to `daysAhead` days.
    /**
     * Returns records whose next service date falls between today and the given
     * number of days ahead.
     *
     * @param daysAhead size of the forward-looking alert window in days
     * @return records due within the requested window
     */
    public List<VehicleMaintenanceRecord> getUpcomingServicesAlert(int daysAhead) {
        List<VehicleMaintenanceRecord> upcoming = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(daysAhead);

        for (VehicleMaintenanceRecord record : data) {
            LocalDate dueDate = record.getNextServiceDue();
            if ((dueDate.isEqual(today) || dueDate.isAfter(today)) &&
                    (dueDate.isEqual(endDate) || dueDate.isBefore(endDate))) {
                upcoming.add(record);
            }
        }

        return upcoming;
    }

    /**
     * Returns records due within the default seven-day alert window.
     *
     * @return records due in the next seven days
     */
    public List<VehicleMaintenanceRecord> getUpcomingServicesAlert() {
        return getUpcomingServicesAlert(7);
    }

}
