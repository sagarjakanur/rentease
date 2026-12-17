package com.rentease.room;

import com.rentease.common.api.ApiResponse;
import com.rentease.room.dto.BedCreateRequest;
import com.rentease.room.dto.BedResponse;
import com.rentease.room.dto.BedStatusUpdateRequest;
import com.rentease.room.dto.RoomRequest;
import com.rentease.room.dto.RoomResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Room and bed management endpoints for PG owners and managers.
 */
@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyRole('OWNER', 'MANAGER')")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping("/rooms")
    public ApiResponse<List<RoomResponse>> listRooms(@RequestParam(required = false) UUID propertyId) {
        return ApiResponse.ok(roomService.listRooms(propertyId));
    }

    @PostMapping("/rooms")
    public ResponseEntity<ApiResponse<RoomResponse>> createRoom(@Valid @RequestBody RoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Room created", roomService.createRoom(request)));
    }

    @PostMapping("/rooms/{roomId}/beds")
    public ResponseEntity<ApiResponse<BedResponse>> addBed(
            @PathVariable UUID roomId,
            @Valid @RequestBody BedCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Bed added", roomService.addBed(roomId, request)));
    }

    @PatchMapping("/beds/{bedId}/status")
    public ApiResponse<BedResponse> updateBedStatus(
            @PathVariable UUID bedId,
            @Valid @RequestBody BedStatusUpdateRequest request
    ) {
        return ApiResponse.ok("Bed status updated", roomService.updateBedStatus(bedId, request.status()));
    }
}
