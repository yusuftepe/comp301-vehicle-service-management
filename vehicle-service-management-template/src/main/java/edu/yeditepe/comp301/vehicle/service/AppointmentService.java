package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;
import edu.yeditepe.comp301.vehicle.error.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c; vehicles = v; appointments = a; inventory = i;
    }

    @Transactional
    public ServiceAppointment create(AppointmentRequest request) {
        Customer customer = customers.findById(request.customerId()).orElseThrow(() -> new NotFoundException("Customer not found"));
        Vehicle vehicle = vehicles.findById(request.vehicleId()).orElseThrow(() -> new NotFoundException("Vehicle not found"));
        if (!vehicle.getCustomer().getId().equals(customer.getId())) throw new ConflictException("Vehicle does not belong to customer");
        ServiceAppointment appointment = new ServiceAppointment(request.appointmentDate(), "REQUESTED", customer, vehicle);
        BigDecimal total = BigDecimal.ZERO;
        for (AppointmentRequest.ItemRequest requested : request.items()) {
            PartsInventoryClient.PartResponse part = inventory.getPart(requested.partId());
            PartsInventoryClient.AvailabilityResponse availability = inventory.checkAvailability(requested.partId(), requested.quantity());
            if (!availability.available()) throw new ConflictException("Insufficient stock for part " + requested.partId());
            BigDecimal price = part.unitPrice();
            total = total.add(price.multiply(BigDecimal.valueOf(requested.quantity())));
            appointment.addItem(new AppointmentItem(requested.description(), part.id(), requested.quantity(), price));
        }
        appointment.setEstimatedTotal(total);
        return appointments.save(appointment);
    }

    @Transactional(readOnly = true)
    public ServiceAppointment get(Long id) { return appointments.findById(id).orElseThrow(() -> new NotFoundException("Appointment not found")); }
    public List<ServiceAppointment> byCustomer(Long id) { if (!customers.existsById(id)) throw new NotFoundException("Customer not found"); return appointments.findByCustomerIdJpql(id); }
    public List<ServiceAppointment> byVehicle(Long id) { if (!vehicles.existsById(id)) throw new NotFoundException("Vehicle not found"); return appointments.findByVehicleOrdered(id); }
    public BigDecimal totalForCustomer(Long id) { if (!customers.existsById(id)) throw new NotFoundException("Customer not found"); return appointments.totalByCustomer(id); }
    public List<ServiceAppointment> byStatusAfter(String status, java.time.LocalDate date) { return appointments.findByStatusAndDateAfter(status, date); }
}
