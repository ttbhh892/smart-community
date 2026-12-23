package com.example.SmartCommunity.service;

import com.example.SmartCommunity.dto.PropertyHouseRequest;
import com.example.SmartCommunity.model.PropertyHouse;
import com.example.SmartCommunity.repository.PropertyHouseRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class PropertyHouseService {

    private final PropertyHouseRepository repository;

    public PropertyHouseService(PropertyHouseRepository repository) {
        this.repository = repository;
    }

    public PropertyHouse create(PropertyHouseRequest request) {
        String buildingName = normalize(request.getBuildingName(), "楼栋不能为空");
        String unitName = normalize(request.getUnitName(), "单元不能为空");
        String roomNumber = normalize(request.getRoomNumber(), "房号不能为空");
        repository.findByAreaIDAndBuildingNameAndUnitNameAndRoomNumber(
                        request.getAreaID(), buildingName, unitName, roomNumber)
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "该房屋主数据已经存在");
                });
        PropertyHouse house = new PropertyHouse();
        house.setAreaID(request.getAreaID());
        house.setBuildingName(buildingName);
        house.setUnitName(unitName);
        house.setRoomNumber(roomNumber);
        house.setHouseType(request.getHouseType());
        house.setEnabled(request.getEnabled() == null || request.getEnabled());
        house.setCreatedAt(Instant.now());
        return repository.save(house);
    }

    public PropertyHouse update(Long id, PropertyHouseRequest request) {
        PropertyHouse house = getEnabledOrAny(id);
        house.setAreaID(request.getAreaID());
        house.setBuildingName(normalize(request.getBuildingName(), "楼栋不能为空"));
        house.setUnitName(normalize(request.getUnitName(), "单元不能为空"));
        house.setRoomNumber(normalize(request.getRoomNumber(), "房号不能为空"));
        house.setHouseType(request.getHouseType());
        if (request.getEnabled() != null) {
            house.setEnabled(request.getEnabled());
        }
        house.setUpdatedAt(Instant.now());
        return repository.save(house);
    }

    @Transactional(readOnly = true)
    public List<PropertyHouse> list(Boolean onlyEnabled) {
        if (Boolean.TRUE.equals(onlyEnabled)) {
            return repository.findAllByEnabledTrueOrderByCreatedAtDesc();
        }
        return repository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public PropertyHouse getEnabled(Long id) {
        PropertyHouse house = getEnabledOrAny(id);
        if (!Boolean.TRUE.equals(house.getEnabled())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "房屋主数据已停用");
        }
        return house;
    }

    private PropertyHouse getEnabledOrAny(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "房屋主数据不存在"));
    }

    private String normalize(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
        return value.trim();
    }
}
