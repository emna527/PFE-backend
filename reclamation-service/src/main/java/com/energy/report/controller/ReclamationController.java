package com.energy.report.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.energy.report.dto.CreateReclamationDTO;
import com.energy.report.dto.UpdateReclamationDTO;
import com.energy.report.entity.Reclamation;
import com.energy.report.service.ReclamationService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/reclamations")
@CrossOrigin(origins = "http://localhost:4200")
public class ReclamationController {
	
	@Autowired
    private ReclamationService service;

    @PostMapping("/submit")
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA','USER')")
    public ResponseEntity<Reclamation> submit(@RequestBody CreateReclamationDTO dto,
                                               HttpServletRequest request) {
        return ResponseEntity.status(201).body(service.submit(dto, request));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA','USER')")
    public List<Reclamation> getMine(HttpServletRequest request) {
        return service.getMine(request);
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
    public List<Reclamation> getAll(HttpServletRequest request) {
        return service.getAll(request);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
    public ResponseEntity<Reclamation> updateStatus(@PathVariable Long id,
                                                     @RequestBody UpdateReclamationDTO dto) {
        return ResponseEntity.ok(service.updateStatus(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('SUB_ADMIN','ADMIN','ADMIN_TUNISIE','ADMIN_FRANCE','ADMIN_AFRICA')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

}
