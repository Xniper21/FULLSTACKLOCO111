package com.smartlogix.pedidos.service;

import com.smartlogix.pedidos.client.InventarioClient;
import com.smartlogix.pedidos.dto.PedidoDTO;
import com.smartlogix.pedidos.model.Pedido;
import com.smartlogix.pedidos.repository.PedidoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private InventarioClient inventarioClient;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private PedidoService pedidoService;

    private Pedido pedidoEjemplo;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(pedidoService, "pedidosQueue", "pedidos.queue.test");
        
        pedidoEjemplo = new Pedido();
        pedidoEjemplo.setId(1L);
        pedidoEjemplo.setProductoId(10L);
        pedidoEjemplo.setCantidad(5);
        pedidoEjemplo.setTipoEnvio("express");
        pedidoEjemplo.setDireccion("Calle Falsa 123");
        pedidoEjemplo.setRegion("Metropolitana");
        pedidoEjemplo.setComuna("Santiago");
    }

    @Test
    void crearPedido_DeberiaConfirmarYEnviarMensaje_CuandoHayStock() {
        // Arrange
        when(inventarioClient.verificarStock(10L, 5)).thenReturn(true);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> {
            Pedido p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });

        // Act
        String resultado = pedidoService.crearPedido(pedidoEjemplo);

        // Assert
        assertNotNull(resultado);
        assertTrue(resultado.contains("creado y enviado"));
        assertEquals("CONFIRMADO", pedidoEjemplo.getEstado());
        verify(pedidoRepository, times(1)).save(pedidoEjemplo);
        verify(rabbitTemplate, times(1)).convertAndSend(eq("pedidos.queue.test"), any(PedidoDTO.class));
    }

    @Test
    void crearPedido_DeberiaRechazar_CuandoNoHayStock() {
        // Arrange
        when(inventarioClient.verificarStock(10L, 5)).thenReturn(false);
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(pedidoEjemplo);

        // Act
        String resultado = pedidoService.crearPedido(pedidoEjemplo);

        // Assert
        assertNotNull(resultado);
        assertEquals("No hay stock disponible", resultado);
        assertEquals("RECHAZADO", pedidoEjemplo.getEstado());
        verify(pedidoRepository, times(1)).save(pedidoEjemplo);
        verify(rabbitTemplate, never()).convertAndSend(anyString(), any(PedidoDTO.class));
    }

    @Test
    void listarPedidos_DeberiaRetornarListaDePedidos() {
        // Arrange
        List<Pedido> pedidosMock = Arrays.asList(pedidoEjemplo);
        when(pedidoRepository.findAll()).thenReturn(pedidosMock);

        // Act
        List<Pedido> resultado = pedidoService.listarPedidos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(pedidoRepository, times(1)).findAll();
    }

    @Test
    void obtenerPedido_DeberiaRetornarPedido_CuandoExiste() {
        // Arrange
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoEjemplo));

        // Act
        Pedido resultado = pedidoService.obtenerPedido(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void actualizarPedido_DeberiaActualizarCampos_CuandoExiste() {
        // Arrange
        Pedido pedidoActualizado = new Pedido();
        pedidoActualizado.setProductoId(20L);
        pedidoActualizado.setCantidad(10);
        pedidoActualizado.setTipoEnvio("normal");
        pedidoActualizado.setEstado("CONFIRMADO");
        pedidoActualizado.setDireccion("Nueva Calle 456");
        pedidoActualizado.setRegion("Valparaíso");
        pedidoActualizado.setComuna("Viña del Mar");

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoEjemplo));
        when(pedidoRepository.save(any(Pedido.class))).thenReturn(pedidoEjemplo);

        // Act
        Pedido resultado = pedidoService.actualizarPedido(1L, pedidoActualizado);

        // Assert
        assertNotNull(resultado);
        assertEquals(20L, resultado.getProductoId());
        assertEquals(10, resultado.getCantidad());
        assertEquals("normal", resultado.getTipoEnvio());
        assertEquals("Nueva Calle 456", resultado.getDireccion());
        verify(pedidoRepository, times(1)).save(pedidoEjemplo);
    }

    @Test
    void eliminarPedido_DeberiaLlamarDeleteById() {
        // Act
        pedidoService.eliminarPedido(1L);

        // Assert
        verify(pedidoRepository, times(1)).deleteById(1L);
    }
}
