package com.sergiocuervo.restaurant.infrastructure.web.controller;

import com.sergiocuervo.restaurant.application.port.in.MenuUseCase;
import com.sergiocuervo.restaurant.infrastructure.web.dto.MenuDtos.AvailabilityRequest;
import com.sergiocuervo.restaurant.infrastructure.web.dto.MenuDtos.MenuItemRequest;
import com.sergiocuervo.restaurant.infrastructure.web.dto.MenuDtos.MenuItemResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-items")
public class MenuItemController {

    private final MenuUseCase menuUseCase;

    public MenuItemController(MenuUseCase menuUseCase) {
        this.menuUseCase = menuUseCase;
    }

    @GetMapping
    public List<MenuItemResponse> list(@RequestParam(defaultValue = "false") boolean onlyAvailable) {
        return menuUseCase.list(onlyAvailable).stream().map(MenuItemResponse::from).toList();
    }

    @GetMapping("/{id}")
    public MenuItemResponse get(@PathVariable Long id) {
        return MenuItemResponse.from(menuUseCase.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItemResponse create(@Valid @RequestBody MenuItemRequest request) {
        return MenuItemResponse.from(
                menuUseCase.create(request.name(), request.category(), request.price()));
    }

    @PutMapping("/{id}")
    public MenuItemResponse update(@PathVariable Long id, @Valid @RequestBody MenuItemRequest request) {
        return MenuItemResponse.from(
                menuUseCase.update(id, request.name(), request.category(), request.price()));
    }

    @PatchMapping("/{id}/availability")
    public MenuItemResponse changeAvailability(@PathVariable Long id,
                                               @Valid @RequestBody AvailabilityRequest request) {
        return MenuItemResponse.from(menuUseCase.changeAvailability(id, request.available()));
    }
}
