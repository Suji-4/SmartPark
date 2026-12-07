
package com.smartpark.app.service;

import com.smartpark.app.dto.VehicleRequest;
import com.smartpark.app.dto.VehicleResponse;
import com.smartpark.app.entity.User;
import com.smartpark.app.entity.Vehicle;
import com.smartpark.app.exception.ResourceNotFoundException;
import com.smartpark.app.repository.UserRepository;
import com.smartpark.app.repository.VehicleRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public VehicleService(VehicleRepository vehicleRepository,
                          UserRepository userRepository) {
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "User not found"
            ));
    }

    private VehicleResponse convertToResponse(Vehicle vehicle) {
        return new VehicleResponse(
            vehicle.getId(),
            vehicle.getVehicleNumber(),
            vehicle.getVehicleType(),
            vehicle.getBrand(),
            vehicle.getModel(),
            vehicle.getCreatedAt()
        );
    }

    public VehicleResponse addVehicle(
            String email, VehicleRequest request) {

        User user = getUser(email);

        String number = request.getVehicleNumber()
                               .trim().toUpperCase();

        if (vehicleRepository.existsByVehicleNumber(number)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Vehicle number already registered"
            );
        }

        Vehicle vehicle = new Vehicle();

        vehicle.setVehicleNumber(number);
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());
        vehicle.setUser(user);

        return convertToResponse(vehicleRepository.save(vehicle));
    }

    public List<VehicleResponse> getAllVehicles(String email) {

        User user = getUser(email);

        return vehicleRepository.findByUserId(user.getId())
            .stream()
            .map(this::convertToResponse)
            .toList();
    }

    public VehicleResponse getVehicle(String email, Long id) {

        User user = getUser(email);

        Vehicle vehicle = vehicleRepository
            .findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResourceNotFoundException(
               "Vehicle Not Found for this id: "+id
            ));

        return convertToResponse(vehicle);
    }

    public VehicleResponse updateVehicle(
            String email, Long id, VehicleRequest request) {

        User user = getUser(email);

        Vehicle vehicle = vehicleRepository
            .findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Vehicle not found"
            ));

        String number = request.getVehicleNumber()
                               .trim().toUpperCase();

        vehicleRepository.findByVehicleNumber(number)
            .filter(existing -> !existing.getId().equals(id))
            .ifPresent(existing -> {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Vehicle number already registered"
                );
            });

        vehicle.setVehicleNumber(number);
        vehicle.setVehicleType(request.getVehicleType());
        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());

        return convertToResponse(vehicleRepository.save(vehicle));
    }

    public String deleteVehicle(String email, Long id) {

        User user = getUser(email);

        Vehicle vehicle = vehicleRepository
            .findByIdAndUserId(id, user.getId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Vehicle not found"
            ));

        vehicleRepository.delete(vehicle);

        return "Vehicle deleted successfully";
    }
}
