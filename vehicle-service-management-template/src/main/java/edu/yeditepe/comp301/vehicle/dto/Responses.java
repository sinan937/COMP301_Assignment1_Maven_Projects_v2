package edu.yeditepe.comp301.vehicle.dto;

import edu.yeditepe.comp301.vehicle.entity.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class Responses {
    private Responses() {
    }

    public record CustomerResponse(Long id, String fullName, String email, String phone) {
        public static CustomerResponse from(Customer c) {
            return new CustomerResponse(c.getId(), c.getFullName(), c.getEmail(), c.getPhone());
        }
    }

    public record VehicleResponse(Long id, String plateNumber, String brand, String model,
                                  Integer productionYear, CustomerResponse customer) {
        public static VehicleResponse from(Vehicle v) {
            return new VehicleResponse(v.getId(), v.getPlateNumber(), v.getBrand(), v.getModel(),
                    v.getProductionYear(), CustomerResponse.from(v.getCustomer()));
        }
    }

    public record ItemResponse(Long id, String description, Long partId, Integer quantity,
                               BigDecimal unitPrice) {
        public static ItemResponse from(AppointmentItem i) {
            return new ItemResponse(i.getId(), i.getDescription(), i.getPartId(), i.getQuantity(), i.getUnitPrice());
        }
    }

    public record AppointmentResponse(Long id, LocalDate appointmentDate, String status,
                                      BigDecimal estimatedTotal, CustomerResponse customer,
                                      VehicleResponse vehicle, List<ItemResponse> items) {
        public static AppointmentResponse from(ServiceAppointment a) {
            return new AppointmentResponse(a.getId(), a.getAppointmentDate(), a.getStatus(),
                    a.getEstimatedTotal(), CustomerResponse.from(a.getCustomer()),
                    VehicleResponse.from(a.getVehicle()), a.getItems().stream().map(ItemResponse::from).toList());
        }
    }
}
