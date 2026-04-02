package com.svalero.cinemas.controller;

import com.svalero.cinemas.domain.User;
import com.svalero.cinemas.domain.dto.JwtResponse;
import com.svalero.cinemas.domain.dto.LoginDto;
import com.svalero.cinemas.domain.dto.SignupDto;
import com.svalero.cinemas.repository.UserRepository;
import com.svalero.cinemas.security.JwtUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtils jwtUtils;

    // ENDPOINT 1: REGISTRO (Crear un usuario nuevo)
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupDto signUpDto) {
        // Comprobamos si el nombre de usuario ya existe
        if (userRepository.existsByUsername(signUpDto.getUsername())) {
            return ResponseEntity.badRequest().body("Error: ¡El nombre de usuario ya está en uso!");
        }

        // Creamos la cuenta del usuario, encriptando la contraseña antes de guardarla
        User user = new User();
        user.setUsername(signUpDto.getUsername());
        user.setPassword(encoder.encode(signUpDto.getPassword()));
        user.setRoles(Set.of("ROLE_USER")); // Le damos el rol básico por defecto

        userRepository.save(user);

        return ResponseEntity.ok("¡Usuario registrado con éxito!");
    }

    // ENDPOINT 2: LOGIN (Entrar y conseguir el Token)
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginDto loginDto) {

        // 1. El mánager comprueba si el usuario y contraseña son correctos
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.getUsername(), loginDto.getPassword()));

        // 2. Si es correcto, lo apuntamos en el registro de visitantes oficial
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. Fabricamos la pulsera (Token JWT)
        String jwt = jwtUtils.generateJwtToken(authentication);

        // 4. Sacamos los datos del usuario autenticado
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Extraemos sus roles para meterlos en la respuesta
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        // 5. Entregamos el sobre con la pulsera y los datos al cliente (Postman)
        return ResponseEntity.ok(new JwtResponse(jwt, userDetails.getUsername(), roles));
    }
}
