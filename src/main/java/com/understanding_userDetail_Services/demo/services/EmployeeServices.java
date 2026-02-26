package com.understanding_userDetail_Services.demo.services;

import com.understanding_userDetail_Services.demo.dto.EmployeeResponseDTO;
import com.understanding_userDetail_Services.demo.dto.EmployeeRegisterDTO;
import com.understanding_userDetail_Services.demo.entity.Employee;
import com.understanding_userDetail_Services.demo.exception.ResourceNotFoundException;
import com.understanding_userDetail_Services.demo.repositry.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeServices implements UserDetailsService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return employeeRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Employee not found with email: " + email));
    }

    public EmployeeResponseDTO register(EmployeeRegisterDTO dto) {
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new BadCredentialsException("User already exists with email " + dto.getEmail());
        }
        Employee employee = modelMapper.map(dto, Employee.class);
        employee.setPassword(passwordEncoder.encode(dto.getPassword()));

        return modelMapper.map(employeeRepository.save(employee), EmployeeResponseDTO.class);
    }

    public EmployeeResponseDTO getEmployeeByEmail(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with email: " + email));

        return modelMapper.map(employee, EmployeeResponseDTO.class);
    }

    public EmployeeResponseDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

        return modelMapper.map(employee, EmployeeResponseDTO.class);
    }
}