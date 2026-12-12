package com.ankit.studentmanagement.controller;


import com.ankit.studentmanagement.entity.Role;
import com.ankit.studentmanagement.repository.RoleRepository;
import com.ankit.studentmanagement.service.RoleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/roles")
public class RoleController {

    private RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping
    public ResponseEntity<String> addRole(@RequestBody Role role){
      roleService.addRole(role);
      return ResponseEntity.ok("Done");
    }
}
