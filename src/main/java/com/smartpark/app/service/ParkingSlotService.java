package com.smartpark.app.service;


import java.util.List;

import org.springframework.stereotype.Service;

import com.smartpark.app.dto.ParkingSlotRequest;
import com.smartpark.app.dto.ParkingSlotResponse;
import com.smartpark.app.entity.ParkingSlot;
import com.smartpark.app.entity.ParkingZone;
import com.smartpark.app.repository.ParkingSlotRepository;
import com.smartpark.app.repository.ParkingZoneRepository;

import lombok.RequiredArgsConstructor;

@Service

public class ParkingSlotService {

    private final ParkingSlotRepository parkingSlotRepository;
    private final ParkingZoneRepository parkingZoneRepository;

    public ParkingSlotService(
            ParkingSlotRepository parkingSlotRepository,
            ParkingZoneRepository parkingZoneRepository) {

        this.parkingSlotRepository = parkingSlotRepository;
        this.parkingZoneRepository = parkingZoneRepository;
    }

    
    private ParkingSlotResponse mapToResponse(ParkingSlot slot) {

        ParkingSlotResponse response = new ParkingSlotResponse();

        response.setId(slot.getId());
        response.setSlotNumber(slot.getSlotNumber());
        response.setVehicleType(slot.getVehicleType());
        response.setSlotStatus(slot.getSlotStatus());
        response.setParkingZoneId(slot.getParkingZone().getId());
        response.setParkingZoneName(slot.getParkingZone().getZoneName());

        return response;
    }

    public ParkingSlotResponse addSlot(ParkingSlotRequest request) {

        ParkingZone zone = parkingZoneRepository
                .findById(request.getParkingZoneId())
                .orElseThrow(() -> new RuntimeException(
                        "Parking zone not found with ID: "
                                + request.getParkingZoneId()));

        ParkingSlot slot = new ParkingSlot();

        slot.setSlotNumber(request.getSlotNumber());
        slot.setVehicleType(request.getVehicleType());
        slot.setSlotStatus(request.getSlotStatus());
        slot.setParkingZone(zone);

        ParkingSlot savedSlot = parkingSlotRepository.save(slot);

        return mapToResponse(savedSlot);
    }

    public List<ParkingSlotResponse> getAllSlots() {

        return parkingSlotRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ParkingSlotResponse getSlotById(Long id) {

        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking slot not found with ID: " + id));

        return mapToResponse(slot);
    }

    public ParkingSlotResponse updateSlot(
            Long id, ParkingSlotRequest request) {

        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking slot not found with ID: " + id));

        ParkingZone zone = parkingZoneRepository
                .findById(request.getParkingZoneId())
                .orElseThrow(() -> new RuntimeException(
                        "Parking zone not found with ID: "
                                + request.getParkingZoneId()));

        slot.setSlotNumber(request.getSlotNumber());
        slot.setVehicleType(request.getVehicleType());
        slot.setSlotStatus(request.getSlotStatus());
        slot.setParkingZone(zone);

        ParkingSlot updatedSlot = parkingSlotRepository.save(slot);

        return mapToResponse(updatedSlot);
    }

    public String deleteSlot(Long id) {

        ParkingSlot slot = parkingSlotRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Parking slot not found with ID: " + id));

        parkingSlotRepository.delete(slot);

        return "Parking slot deleted successfully";
    }
}
