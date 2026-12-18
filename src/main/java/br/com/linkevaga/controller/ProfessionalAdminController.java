package br.com.linkevaga.controller;

import br.com.linkevaga.dto.*;
import br.com.linkevaga.service.ProfessionalAdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/{slug}")
public class ProfessionalAdminController {

    private final ProfessionalAdminService adminService;

    public ProfessionalAdminController(ProfessionalAdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/services")
    public List<ServiceItemResponse> listServices(@PathVariable String slug) {
        return adminService.listAllServices(slug);
    }

    @PostMapping("/services")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceItemResponse createService(
        @PathVariable String slug,
        @RequestBody @Valid ServiceItemRequest request
    ) {
        return adminService.createService(slug, request);
    }

    @PutMapping("/services/{serviceId}")
    public ServiceItemResponse updateService(
        @PathVariable String slug,
        @PathVariable UUID serviceId,
        @RequestBody @Valid ServiceItemRequest request
    ) {
        return adminService.updateService(slug, serviceId, request);
    }

    @DeleteMapping("/services/{serviceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateService(@PathVariable String slug, @PathVariable UUID serviceId) {
        adminService.deactivateService(slug, serviceId);
    }

    @GetMapping("/working-hours")
    public List<WorkingHourDto> getWorkingHours(@PathVariable String slug) {
        return adminService.getWorkingHours(slug);
    }

    @PutMapping("/working-hours")
    public List<WorkingHourDto> saveWorkingHours(
        @PathVariable String slug,
        @RequestBody @Valid List<WorkingHourDto> hours
    ) {
        return adminService.saveWorkingHoursBatch(slug, hours);
    }

    @GetMapping("/time-blocks")
    public List<TimeBlockResponse> listBlocks(@PathVariable String slug) {
        return adminService.listUpcomingBlocks(slug);
    }

    @PostMapping("/time-blocks")
    @ResponseStatus(HttpStatus.CREATED)
    public TimeBlockResponse createBlock(
        @PathVariable String slug,
        @RequestBody @Valid TimeBlockRequest request
    ) {
        return adminService.createBlock(slug, request);
    }

    @DeleteMapping("/time-blocks/{blockId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBlock(@PathVariable String slug, @PathVariable UUID blockId) {
        adminService.deleteBlock(slug, blockId);
    }
}
