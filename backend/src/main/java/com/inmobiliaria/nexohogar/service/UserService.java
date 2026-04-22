package com.inmobiliaria.nexohogar.service;

import org.springframework.stereotype.Service;

import com.inmobiliaria.nexohogar.dto.ChangeRoleRequestDTO;
import com.inmobiliaria.nexohogar.dto.MessageResponseDTO;
import com.inmobiliaria.nexohogar.entity.Users;
import com.inmobiliaria.nexohogar.repository.UsersRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UsersRepository usersRepository;

    public MessageResponseDTO changeRole(ChangeRoleRequestDTO dto) {
        Users user = usersRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("No se encontró ningún usuario con el email " + dto.getEmail()));

        user.setRole(dto.getRole());
        usersRepository.save(user);

        MessageResponseDTO response = new MessageResponseDTO();
        response.setMessage("Rol de " + user.getUsername() + " cambiado a " + dto.getRole() + " correctamente");
        return response;
    }
}
