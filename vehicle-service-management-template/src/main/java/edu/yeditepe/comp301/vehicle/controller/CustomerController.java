package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.*;
import edu.yeditepe.comp301.vehicle.dto.Responses.*;
import edu.yeditepe.comp301.vehicle.service.VehicleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final VehicleService s;

    public CustomerController(VehicleService s) {
        this.s = s;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@Valid @RequestBody CustomerRequest r) {
        return s.registerCustomer(r);
    }

    @PostMapping("/{id}/vehicles")
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponse add(@PathVariable Long id, @Valid @RequestBody VehicleRequest r) {
        return s.registerVehicle(id, r);
    }

    @GetMapping("/{id}/vehicles")
    public List<VehicleResponse> list(@PathVariable Long id) {
        return s.getCustomerVehicles(id);
    }
}
