package edu.yeditepe.comp301.vehicle.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record AppointmentRequest(@NotNull @Positive Long customerId, @NotNull @Positive Long vehicleId,
                                 @NotNull LocalDate appointmentDate,
                                 @NotEmpty List<@NotNull @Valid ItemRequest> items) {
    public record ItemRequest(@NotBlank String description, @NotNull @Positive Long partId,
                              @NotNull @Positive Integer quantity) {
    }
}
