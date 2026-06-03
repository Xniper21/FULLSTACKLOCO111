package com.smartlogix.inventario.service;

import com.smartlogix.inventario.model.Producto;
import com.smartlogix.inventario.repository.ProductoRepository;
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
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto productoEjemplo;

    @BeforeEach
    void setUp() {
        productoEjemplo = new Producto();
        productoEjemplo.setId(1L);
        productoEjemplo.setNombre("Laptop Gamer");
        productoEjemplo.setStock(10);
    }

    @Test
    void listarProductos_DeberiaRetornarListaDeProductos() {
        // Arrange
        List<Producto> productosMock = Arrays.asList(productoEjemplo);
        when(productoRepository.findAll()).thenReturn(productosMock);

        // Act
        List<Producto> resultado = productoService.listarProductos();

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Laptop Gamer", resultado.get(0).getNombre());
        verify(productoRepository, times(1)).findAll();
    }

    @Test
    void guardarProducto_DeberiaRetornarProductoGuardado() {
        // Arrange
        when(productoRepository.save(any(Producto.class))).thenReturn(productoEjemplo);

        // Act
        Producto resultado = productoService.guardarProducto(productoEjemplo);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Laptop Gamer", resultado.getNombre());
        verify(productoRepository, times(1)).save(productoEjemplo);
    }

    @Test
    void verificarStock_DeberiaRetornarTrue_CuandoHayStockSuficiente() {
        // Arrange
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoEjemplo));

        // Act
        boolean resultado = productoService.verificarStock(1L, 5);

        // Assert
        assertTrue(resultado);
        verify(productoRepository, times(1)).findById(1L);
    }

    @Test
    void verificarStock_DeberiaRetornarFalse_CuandoStockInsuficiente() {
        // Arrange
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoEjemplo));

        // Act
        boolean resultado = productoService.verificarStock(1L, 15);

        // Assert
        falseValueCheck(resultado);
        verify(productoRepository, times(1)).findById(1L);
    }

    @Test
    void verificarStock_DeberiaRetornarFalse_CuandoProductoNoExiste() {
        // Arrange
        when(productoRepository.findById(2L)).thenReturn(Optional.empty());

        // Act
        boolean resultado = productoService.verificarStock(2L, 5);

        // Assert
        falseValueCheck(resultado);
        verify(productoRepository, times(1)).findById(2L);
    }

    private void falseValueCheck(boolean value) {
        assertFalse(value);
    }
}
