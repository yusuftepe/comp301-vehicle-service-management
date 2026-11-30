package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.dto.*;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.stereotype.Service;
import edu.yeditepe.comp301.vehicle.error.NotFoundException;

import java.util.*;

@Service
public class VehicleService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;

    public VehicleService(CustomerRepository c, VehicleRepository v) {
        customers = c;
        vehicles = v;
    }

    public Customer registerCustomer(CustomerRequest r) {
        return customers.save(new Customer(r.fullName(), r.email(), r.phone()));
    }

    public Vehicle registerVehicle(Long id, VehicleRequest r) {
        Customer c = customers.findById(id).orElseThrow(() -> new NotFoundException("Customer not found"));
        return vehicles.save(new Vehicle(r.plateNumber(), r.brand(), r.model(), r.productionYear(), c));
    }

    public List<Vehicle> getCustomerVehicles(Long id) {
        if (!customers.existsById(id)) throw new NotFoundException("Customer not found");
        return vehicles.findByCustomerId(id);
    }
}
