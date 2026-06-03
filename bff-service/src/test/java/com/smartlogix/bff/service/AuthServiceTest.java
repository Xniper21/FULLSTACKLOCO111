package com.smartlogix.bff.service;

import com.smartlogix.bff.dto.AuthResponse;
import com.smartlogix.bff.dto.LoginRequest;
import com.smartlogix.bff.dto.RegisterRequest;
import com.smartlogix.bff.model.Usuario;
import com.smartlogix.bff.repository.UsuarioRepository;
import com.smartlogix.bff.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private BCryptPasswordEncoder encoder;
    private Usuario usuarioEjemplo;

    @BeforeEach
    void setUp() {
        encoder = new BCryptPasswordEncoder();
        usuarioEjemplo = new Usuario();
        usuarioEjemplo.setId(1L);
        usuarioEjemplo.setEmail("dylan@smartlogix.cl");
        usuarioEjemplo.setPassword(encoder.encode("smartlogix123"));
        usuarioEjemplo.setEmpresa("Logix Corp");
        usuarioEjemplo.setRol("ADMIN");
    }

    @Test
    void login_DeberiaRetornarAuthResponse_CuandoCredencialesSonCorrectas() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("dylan@smartlogix.cl");
        request.setPassword("smartlogix123");

        when(usuarioRepository.findByEmail("dylan@smartlogix.cl")).thenReturn(Optional.of(usuarioEjemplo));
        when(jwtUtil.generateToken("dylan@smartlogix.cl", "Logix Corp", "ADMIN")).thenReturn("mock-token-abc");

        // Act
        AuthResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals("mock-token-abc", response.getToken());
        assertEquals("dylan@smartlogix.cl", response.getEmail());
        assertEquals("Logix Corp", response.getEmpresa());
        verify(usuarioRepository, times(1)).findByEmail("dylan@smartlogix.cl");
        verify(jwtUtil, times(1)).generateToken("dylan@smartlogix.cl", "Logix Corp", "ADMIN");
    }

    @Test
    void login_DeberiaLanzarExcepcion_CuandoUsuarioNoExiste() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("desconocido@smartlogix.cl");
        request.setPassword("smartlogix123");

        when(usuarioRepository.findByEmail("desconocido@smartlogix.cl")).thenReturn(Optional.empty());

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> authService.login(request));
        assertEquals("Usuario no encontrado", exception.getMessage());
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyString());
    }

    @Test
    void login_DeberiaLanzarExcepcion_CuandoContrasenaEsIncorrecta() {
        // Arrange
        LoginRequest request = new LoginRequest();
        request.setEmail("dylan@smartlogix.cl");
        request.setPassword("wrongpassword");

        when(usuarioRepository.findByEmail("dylan@smartlogix.cl")).thenReturn(Optional.of(usuarioEjemplo));

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> authService.login(request));
        assertEquals("Contraseña incorrecta", exception.getMessage());
        verify(jwtUtil, never()).generateToken(anyString(), anyString(), anyString());
    }

    @Test
    void register_DeberiaRegistrarUsuario_CuandoEmailEstaDisponible() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setEmail("nuevo@smartlogix.cl");
        request.setPassword("password123");
        request.setEmpresa("Nueva Pyme");

        when(usuarioRepository.findByEmail("nuevo@smartlogix.cl")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtUtil.generateToken("nuevo@smartlogix.cl", "Nueva Pyme", "ADMIN")).thenReturn("token-nuevo-usuario");

        // Act
        AuthResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals("token-nuevo-usuario", response.getToken());
        assertEquals("nuevo@smartlogix.cl", response.getEmail());
        assertEquals("Nueva Pyme", response.getEmpresa());
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    void register_DeberiaLanzarExcepcion_CuandoEmailYaExiste() {
        // Arrange
        RegisterRequest request = new RegisterRequest();
        request.setEmail("dylan@smartlogix.cl");
        request.setPassword("password123");
        request.setEmpresa("Logix Corp");

        when(usuarioRepository.findByEmail("dylan@smartlogix.cl")).thenReturn(Optional.of(usuarioEjemplo));

        // Act & Assert
        Exception exception = assertThrows(RuntimeException.class, () -> authService.register(request));
        assertEquals("Email ya registrado", exception.getMessage());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }
}
