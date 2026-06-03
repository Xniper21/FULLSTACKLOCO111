package com.smartlogix.envios.service;

import com.smartlogix.envios.model.Envio;
import com.smartlogix.envios.repository.EnvioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnvioServiceTest {

    @Mock
    private EnvioRepository envioRepository;

    @InjectMocks
    private EnvioService envioService;

    private Envio envioEjemplo;

    @BeforeEach
    void setUp() {
        envioEjemplo = new Envio();
        envioEjemplo.setId(1L);
        envioEjemplo.setPedidoId(42L);
        envioEjemplo.setEstado("PENDIENTE");
        envioEjemplo.setTipo("express");
    }

    @Test
    void crearEnvio_DeberiaGuardarYRetornarEnvio() {
        // Arrange
        when(envioRepository.save(any(Envio.class))).thenReturn(envioEjemplo);

        // Act
        Envio resultado = envioService.crearEnvio(envioEjemplo);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("PENDIENTE", resultado.getEstado());
        verify(envioRepository, times(1)).save(envioEjemplo);
    }

    @Test
    void listarEnvios_DeberiaRetornarListaDeEnvios() {
        // Arrange
        List<Envio> enviosMock = Arrays.asList(envioEjemplo);
        when(envioRepository.findAll()).thenReturn(enviosMock);

        // Act
        List<Envio> resultado = envioService.listarEnvios();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(envioRepository, times(1)).findAll();
    }

    @Test
    void obtenerEnvio_DeberiaRetornarEnvio_CuandoExiste() {
        // Arrange
        when(envioRepository.findById(1L)).thenReturn(Optional.of(envioEjemplo));

        // Act
        Envio resultado = envioService.obtenerEnvio(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void actualizarEstado_DeberiaActualizarEstadoYGuardar_CuandoExiste() {
        // Arrange
        when(envioRepository.findById(1L)).thenReturn(Optional.of(envioEjemplo));
        when(envioRepository.save(any(Envio.class))).thenReturn(envioEjemplo);

        // Act
        Envio resultado = envioService.actualizarEstado(1L, "ENTREGADO");

        // Assert
        assertNotNull(resultado);
        assertEquals("ENTREGADO", resultado.getEstado());
        verify(envioRepository, times(1)).save(envioEjemplo);
    }

    @Test
    void actualizarEstado_DeberiaRetornarNull_CuandoNoExiste() {
        // Arrange
        when(envioRepository.findById(2L)).thenReturn(Optional.empty());

        // Act
        Envio resultado = envioService.actualizarEstado(2L, "ENTREGADO");

        // Assert
        assertNull(resultado);
        verify(envioRepository, never()).save(any(Envio.class));
    }

    @Test
    void eliminarPorPedidoId_DeberiaLlamarDeleteByPedidoId() {
        // Act
        envioService.eliminarPorPedidoId(42L);

        // Assert
        verify(envioRepository, times(1)).deleteByPedidoId(42L);
    }
}
