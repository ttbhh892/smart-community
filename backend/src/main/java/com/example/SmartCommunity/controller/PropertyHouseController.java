package com.example.SmartCommunity.controller;

import com.example.SmartCommunity.dto.PropertyHouseRequest;
import com.example.SmartCommunity.model.PropertyHouse;
import com.example.SmartCommunity.service.PropertyHouseService;
import com.example.SmartCommunity.security.CurrentPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "房屋主数据")
@RestController
@RequestMapping("/api/property-houses")
public class PropertyHouseController {

    private final PropertyHouseService service;
    private final CurrentPrincipal currentPrincipal;

    public PropertyHouseController(PropertyHouseService service, CurrentPrincipal currentPrincipal) {
        this.service = service;
        this.currentPrincipal = currentPrincipal;
    }

    @Operation(summary = "新增房屋主数据")
    @PostMapping
    public PropertyHouse create(@Valid @RequestBody PropertyHouseRequest request) {
        currentPrincipal.requireAdminID();
        return service.create(request);
    }

    @Operation(summary = "更新房屋主数据")
    @PutMapping("/{id}")
    public PropertyHouse update(@PathVariable Long id, @Valid @RequestBody PropertyHouseRequest request) {
        currentPrincipal.requireAdminID();
        return service.update(id, request);
    }

    @Operation(summary = "查询房屋主数据")
    @GetMapping
    public List<PropertyHouse> list(@RequestParam(required = false) Boolean onlyEnabled) {
        return service.list(onlyEnabled);
    }
}
