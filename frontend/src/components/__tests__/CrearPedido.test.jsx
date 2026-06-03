import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import CrearPedido from '../CrearPedido';
import { pedidosAPI } from '../../services/api';

// Mock de la API de pedidos
jest.mock('../../services/api', () => ({
  pedidosAPI: {
    crear: jest.fn(),
  },
}));

describe('Componente CrearPedido', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  test('debe renderizar todos los campos del formulario y el botón de submit', () => {
    // Arrange
    render(
      <MemoryRouter>
        <CrearPedido />
      </MemoryRouter>
    );

    // Assert
    expect(screen.getByLabelText(/ID Producto/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Cantidad/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Tipo de Envío/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Dirección de entrega/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Región/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Comuna/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Crear Pedido/i })).toBeInTheDocument();
  });

  test('debe cargar las comunas correspondientes al cambiar de región', () => {
    // Arrange
    render(
      <MemoryRouter>
        <CrearPedido />
      </MemoryRouter>
    );

    // Act & Assert (comunas vacías al inicio)
    const regionSelect = screen.getByLabelText(/Región/i);
    const comunaSelect = screen.getByLabelText(/Comuna/i);

    expect(screen.queryByText('Santiago')).not.toBeInTheDocument();

    // Cambiar a región Metropolitana
    fireEvent.change(regionSelect, { target: { value: 'Metropolitana' } });
    expect(screen.getByText('Santiago')).toBeInTheDocument();
    expect(screen.getByText('Las Condes')).toBeInTheDocument();

    // Cambiar a región Valparaíso
    fireEvent.change(regionSelect, { target: { value: 'Valparaíso' } });
    expect(screen.queryByText('Santiago')).not.toBeInTheDocument();
    expect(screen.getByText('Viña del Mar')).toBeInTheDocument();
  });

  test('debe crear un pedido con éxito y mostrar mensaje de confirmación', async () => {
    // Arrange
    pedidosAPI.crear.mockResolvedValueOnce({ data: 'Pedido #42 creado y enviado para procesamiento de envío' });

    render(
      <MemoryRouter>
        <CrearPedido />
      </MemoryRouter>
    );

    // Act
    fireEvent.change(screen.getByLabelText(/ID Producto/i), { target: { value: '15' } });
    fireEvent.change(screen.getByLabelText(/Cantidad/i), { target: { value: '3' } });
    fireEvent.change(screen.getByLabelText(/Dirección de entrega/i), { target: { value: 'Av. Libertador 123' } });
    fireEvent.change(screen.getByLabelText(/Región/i), { target: { value: 'Metropolitana' } });
    fireEvent.change(screen.getByLabelText(/Comuna/i), { target: { value: 'Santiago' } });
    fireEvent.change(screen.getByLabelText(/Tipo de Envío/i), { target: { value: 'express' } });

    fireEvent.click(screen.getByRole('button', { name: /Crear Pedido/i }));

    // Assert
    await waitFor(() => {
      expect(pedidosAPI.crear).toHaveBeenCalledWith({
        productoId: 15,
        cantidad: 3,
        tipoEnvio: 'express',
        direccion: 'Av. Libertador 123',
        region: 'Metropolitana',
        comuna: 'Santiago',
      });
      expect(screen.getByText('Pedido #42 creado y enviado para procesamiento de envío')).toBeInTheDocument();
    });
  });

  test('debe mostrar mensaje de error si falla la creación del pedido', async () => {
    // Arrange
    pedidosAPI.crear.mockRejectedValueOnce(new Error('Servicio de inventario no responde'));

    render(
      <MemoryRouter>
        <CrearPedido />
      </MemoryRouter>
    );

    // Act
    fireEvent.change(screen.getByLabelText(/ID Producto/i), { target: { value: '15' } });
    fireEvent.change(screen.getByLabelText(/Cantidad/i), { target: { value: '3' } });
    fireEvent.change(screen.getByLabelText(/Dirección de entrega/i), { target: { value: 'Av. Libertador 123' } });
    fireEvent.change(screen.getByLabelText(/Región/i), { target: { value: 'Metropolitana' } });
    fireEvent.change(screen.getByLabelText(/Comuna/i), { target: { value: 'Santiago' } });

    fireEvent.click(screen.getByRole('button', { name: /Crear Pedido/i }));

    // Assert
    await waitFor(() => {
      expect(screen.getByText(/Error al crear pedido: Servicio de inventario no responde/i)).toBeInTheDocument();
    });
  });
});
