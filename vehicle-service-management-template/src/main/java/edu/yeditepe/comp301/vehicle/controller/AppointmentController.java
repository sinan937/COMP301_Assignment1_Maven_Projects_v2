package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.dto.Responses.AppointmentResponse;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api")
public class AppointmentController {
    private final AppointmentService s;

    public AppointmentController(AppointmentService s) {
        this.s = s;
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse create(@Valid @RequestBody AppointmentRequest r) {
        return s.createAppointment(r);
    }

    @GetMapping("/appointments/{id}")
    public AppointmentResponse get(@PathVariable Long id) {
        return s.getAppointment(id);
    }

    @GetMapping("/customers/{id}/appointments")
    public List<AppointmentResponse> customer(@PathVariable Long id) {
        return s.byCustomer(id);
    }

    @GetMapping("/vehicles/{id}/appointments")
    public List<AppointmentResponse> vehicle(@PathVariable Long id) {
        return s.byVehicle(id);
    }

    @GetMapping("/customers/{id}/appointments/total")
    public BigDecimal total(@PathVariable Long id) {
        return s.totalForCustomer(id);
    }

    @GetMapping("/appointments")
    public List<AppointmentResponse> search(@RequestParam String status, @RequestParam LocalDate afterDate) {
        return s.byStatusAndDateAfter(status, afterDate);
    }
}
