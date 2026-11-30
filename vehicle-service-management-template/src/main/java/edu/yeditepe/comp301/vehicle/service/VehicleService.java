package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.dto.*;
import edu.yeditepe.comp301.vehicle.dto.Responses.*;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class VehicleService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;

    public VehicleService(CustomerRepository customers, VehicleRepository vehicles) {
        this.customers = customers;
        this.vehicles = vehicles;
    }

    @Transactional
    public CustomerResponse registerCustomer(CustomerRequest r) {
        return CustomerResponse.from(customers.save(new Customer(r.fullName(), r.email(), r.phone())));
    }

    @Transactional
    public VehicleResponse registerVehicle(Long id, VehicleRequest r) {
        Customer c = findCustomer(id);
        return VehicleResponse.from(vehicles.save(new Vehicle(r.plateNumber(), r.brand(), r.model(), r.productionYear(), c)));
    }

    public List<VehicleResponse> getCustomerVehicles(Long id) {
        findCustomer(id);
        return vehicles.findByCustomerId(id).stream().map(VehicleResponse::from).toList();
    }

    private Customer findCustomer(Long id) {
        return customers.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id));
    }
}
