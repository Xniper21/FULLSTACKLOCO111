import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Dashboard from '../Dashboard';
import { dashboardAPI } from '../../services/api';

// Mock de la API del dashboard
jest.mock('../../services/api', () => ({
  dashboardAPI: {
    stats: jest.fn(),
  },
}));

describe('Componente Dashboard', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    localStorage.clear();
  });

  test('debe mostrar el estado de carga (skeleton) inicialmente', () => {
    // Arrange
    dashboardAPI.stats.mockReturnValue(new Promise(() => {})); // Nunca resuelve para simular carga
    const { container } = render(
      <MemoryRouter>
        <Dashboard />
      </MemoryRouter>
    );

    // Assert
    expect(screen.queryByText('Bienvenido, Mi Empresa')).not.toBeInTheDocument();
    // Debe mostrar elementos skeletons animados
    expect(container.querySelector('.animate-pulse')).toBeInTheDocument();
    expect(screen.queryByText('Productos')).not.toBeInTheDocument();
  });

  test('debe renderizar métricas y datos estadísticos tras una carga exitosa', async () => {
    // Arrange
    localStorage.setItem('empresa', 'Logística Express');
    const mockStats = {
      data: {
        totalProductos: 150,
        totalPedidos: 75,
        gananciaEstimacion: 1850000,
        totalEntregados: 55,
        totalPendientes: 20,
        pedidosExpress: 30,
        pedidosNormal: 45,
        productosAgotados: 2,
        enviosPendientes: 12,
        enviosEntregados: 53,
        enviosTotales: 65,
      },
    };
    dashboardAPI.stats.mockResolvedValueOnce(mockStats);

    render(
      <MemoryRouter>
        <Dashboard />
      </MemoryRouter>
    );

    // Act & Assert
    await waitFor(() => {
      expect(screen.getByText('Bienvenido, Logística Express')).toBeInTheDocument();
      expect(screen.getByText('150')).toBeInTheDocument(); // totalProductos
      expect(screen.getByText('75')).toBeInTheDocument(); // totalPedidos
      expect(screen.getByText('$1.850.000')).toBeInTheDocument(); // gananciaEstimacion formateado
      expect(screen.getByText('55')).toBeInTheDocument(); // totalEntregados
      expect(screen.getByText('20')).toBeInTheDocument(); // totalPendientes
      expect(screen.getByText('2')).toBeInTheDocument(); // productosAgotados
    });
  });

  test('debe mostrar mensaje de error si falla la llamada a la API', async () => {
    // Arrange
    dashboardAPI.stats.mockRejectedValueOnce(new Error('Fallo de conexión'));

    render(
      <MemoryRouter>
        <Dashboard />
      </MemoryRouter>
    );

    // Act & Assert
    await waitFor(() => {
      expect(
        screen.getByText('No se pudieron cargar las métricas del dashboard. Verifica que el backend esté disponible.')
      ).toBeInTheDocument();
    });
  });
});
