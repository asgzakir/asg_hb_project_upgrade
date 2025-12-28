package com.asg.hb.admin.controller;

import com.asg.hb.admin.dto.RoleMenuAssignmentDTO;
import com.asg.hb.admin.service.RoleMenuAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/admin/roles/menu-assignment/api")
@RequiredArgsConstructor
public class RoleMenuAssignmentFormController {

    private final RoleMenuAssignmentService roleMenuAssignmentService;

    /**
     * Get menu hierarchy for a role
     */
    @GetMapping("/menus/{roleId}")
    public ResponseEntity<List<RoleMenuAssignmentDTO>> getMenuHierarchy(@PathVariable Long roleId) {
        try {
            List<RoleMenuAssignmentDTO> menuHierarchy = roleMenuAssignmentService.getMenuHierarchyForRole(roleId);
            return ResponseEntity.ok(menuHierarchy);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Save menu assignments (AJAX)
     */
    @PostMapping("/assign/{roleId}")
    public ResponseEntity<Map<String, Object>> saveMenuAssignments(
            @PathVariable Long roleId,
            @RequestBody Map<String, Object> request) {

        Map<String, Object> response = new HashMap<>();

        try {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> assignments = (List<Map<String, Object>>) request.get("assignments");

            if (assignments == null) {
                assignments = new ArrayList<>();
            }

            roleMenuAssignmentService.assignMenusToRoleApi(roleId, assignments);

            response.put("success", true);
            response.put("message", "Menu assignments saved successfully! (" + assignments.size() + " menus)");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("ERROR in saveMenuAssignments:");
            e.printStackTrace();

            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            response.put("error", e.getClass().getName());

            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Copy menu assignments from one role to another
     */
    @PostMapping("/copy")
    public ResponseEntity<Map<String, Object>> copyMenuAssignments(
            @RequestBody Map<String, Long> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long sourceRoleId = request.get("sourceRoleId");
            Long targetRoleId = request.get("targetRoleId");

            roleMenuAssignmentService.copyMenuAssignments(sourceRoleId, targetRoleId);

            response.put("success", true);
            response.put("message", "Menu assignments copied successfully!");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Apply preset permission template to all menus for a role
     */
    @PostMapping("/apply-preset/{roleId}")
    public ResponseEntity<Map<String, Object>> applyPreset(
            @PathVariable Long roleId,
            @RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String preset = request.get("preset");

            roleMenuAssignmentService.applyPresetToRole(roleId, preset);

            response.put("success", true);
            response.put("message", "Preset '" + preset + "' applied successfully!");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * Clear all menu assignments for a role
     */
    @DeleteMapping("/clear/{roleId}")
    public ResponseEntity<Map<String, Object>> clearAllAssignments(@PathVariable Long roleId) {
        Map<String, Object> response = new HashMap<>();

        try {
            roleMenuAssignmentService.clearAllAssignments(roleId);

            response.put("success", true);
            response.put("message", "All menu assignments cleared successfully!");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}