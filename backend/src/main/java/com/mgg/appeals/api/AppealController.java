package com.mgg.appeals.api;

import com.mgg.appeals.internet.CustomerAppeal;
import com.mgg.appeals.service.AppealService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class AppealController {
    private final AppealService appealService;

    public AppealController(AppealService appealService) {
        this.appealService = appealService;
    }

    @PostMapping("/appeals")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerAppeal submitAppeal(@Valid @RequestBody CreateAppealRequest request) {
        return appealService.submitAppeal(request);
    }

    @GetMapping("/staff/appeals")
    public List<AppealDto> listStaffAppeals() {
        return appealService.listStaffAppeals();
    }

    @GetMapping("/staff/appeals/{id}")
    public AppealDto getStaffAppeal(@PathVariable Long id) {
        return appealService.getStaffAppeal(id);
    }

    @PostMapping("/staff/appeals/{id}/response")
    public AppealDto postOfficerResponse(
            @PathVariable Long id,
            @Valid @RequestBody OfficerResponseRequest request
    ) {
        return appealService.postOfficerResponse(id, request);
    }

    @PostMapping("/admin/sync")
    public Map<String, Integer> syncNow() {
        return Map.of("copied", appealService.syncNewAppeals());
    }

    @PostMapping("/admin/auto-close")
    public Map<String, Integer> autoCloseNow() {
        return Map.of("closed", appealService.autoCloseOldAwaitingAppeals());
    }
}
