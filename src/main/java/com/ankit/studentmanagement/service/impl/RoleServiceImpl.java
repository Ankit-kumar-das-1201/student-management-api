package com.ankit.studentmanagement.service.impl;

import com.ankit.studentmanagement.entity.Role;
import com.ankit.studentmanagement.repository.RoleRepository;
import com.ankit.studentmanagement.service.RoleService;
import org.springframework.stereotype.Service;

@Service
public class RoleServiceImpl implements RoleService {

     private RoleRepository roleRepository;

    public RoleServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public void addRole(Role role) {
     roleRepository.save(role);
    }
}
