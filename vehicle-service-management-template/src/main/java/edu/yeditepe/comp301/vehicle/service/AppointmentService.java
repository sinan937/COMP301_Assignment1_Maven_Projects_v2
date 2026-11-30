package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.dto.Responses.AppointmentResponse;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }

    @Transactional
    public AppointmentResponse createAppointment(AppointmentRequest r) {
        Customer c = findCustomer(r.customerId());
        Vehicle v = findVehicle(r.vehicleId());
        if (!v.getCustomer().getId().equals(c.getId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vehicle does not belong to customer");

        ServiceAppointment a = new ServiceAppointment(r.appointmentDate(), "CONFIRMED", c, v);
        BigDecimal total = BigDecimal.ZERO;
        Map<Long, Long> quantities = new HashMap<>();
        for (var item : r.items()) {
            long quantity = quantities.merge(item.partId(), item.quantity().longValue(), Long::sum);
            var part = inventory.getPart(item.partId());
            if (quantity > Integer.MAX_VALUE || !inventory.checkAvailability(item.partId(), (int) quantity).available())
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock for part: " + item.partId());
            BigDecimal price = part.unitPrice();
            if (price == null || price.signum() < 0)
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Invalid inventory price");
            a.addItem(new AppointmentItem(item.description(), item.partId(), item.quantity(), price));
            total = total.add(price.multiply(BigDecimal.valueOf(item.quantity())));
        }
        a.setEstimatedTotal(total);
        return AppointmentResponse.from(appointments.save(a));
    }

    public AppointmentResponse getAppointment(Long id) {
        return AppointmentResponse.from(appointments.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found: " + id)));
    }

    public List<AppointmentResponse> byCustomer(Long id) {
        findCustomer(id);
        return appointments.findByCustomerIdJpql(id).stream().map(AppointmentResponse::from).toList();
    }

    public List<AppointmentResponse> byVehicle(Long id) {
        findVehicle(id);
        return appointments.findByVehicleOrdered(id).stream().map(AppointmentResponse::from).toList();
    }

    public BigDecimal totalForCustomer(Long id) {
        findCustomer(id);
        return appointments.totalByCustomer(id);
    }

    public List<AppointmentResponse> byStatusAndDateAfter(String status, LocalDate date) {
        return appointments.findByStatusAndDateAfter(status, date).stream().map(AppointmentResponse::from).toList();
    }

    private Customer findCustomer(Long id) {
        return customers.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id));
    }

    private Vehicle findVehicle(Long id) {
        return vehicles.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found: " + id));
    }
}
