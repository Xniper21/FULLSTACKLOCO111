import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import Login from '../Login';
import { authAPI } from '../../services/api';

// Mock de la API de autenticación
jest.mock('../../services/api', () => ({
  authAPI: {
    login: jest.fn(),
  },
}));

describe('Componente Login', () => {
  const mockOnLogin = jest.fn();

  beforeEach(() => {
    jest.clearAllMocks();
    localStorage.clear();
  });

  test('debe renderizar los campos del formulario y el botón de inicio de sesión', () => {
    // Arrange
    render(
      <MemoryRouter>
        <Login onLogin={mockOnLogin} />
      </MemoryRouter>
    );

    // Assert
    expect(screen.getByLabelText(/Correo Electrónico/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/Contraseña/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /Iniciar Sesión/i })).toBeInTheDocument();
  });

  test('debe iniciar sesión con éxito y guardar el token en localStorage', async () => {
    // Arrange
    const mockResponse = { data: { token: 'jwt-token-123', email: 'test@smartlogix.cl', empresa: 'Pyme Logix' } };
    authAPI.login.mockResolvedValueOnce(mockResponse);

    render(
      <MemoryRouter>
        <Login onLogin={mockOnLogin} />
      </MemoryRouter>
    );

    // Act
    fireEvent.change(screen.getByLabelText(/Correo Electrónico/i), { target: { value: 'test@smartlogix.cl' } });
    fireEvent.change(screen.getByLabelText(/Contraseña/i), { target: { value: 'smartlogix123' } });
    fireEvent.click(screen.getByRole('button', { name: /Iniciar Sesión/i }));

    // Assert
    await waitFor(() => {
      expect(authAPI.login).toHaveBeenCalledWith({ email: 'test@smartlogix.cl', password: 'smartlogix123' });
      expect(localStorage.getItem('token')).toBe('jwt-token-123');
      expect(mockOnLogin).toHaveBeenCalledWith(mockResponse.data);
    });
  });

  test('debe mostrar un mensaje de error si las credenciales son incorrectas', async () => {
    // Arrange
    authAPI.login.mockRejectedValueOnce(new Error('Credenciales incorrectas'));

    render(
      <MemoryRouter>
        <Login onLogin={mockOnLogin} />
      </MemoryRouter>
    );

    // Act
    fireEvent.change(screen.getByLabelText(/Correo Electrónico/i), { target: { value: 'wrong@smartlogix.cl' } });
    fireEvent.change(screen.getByLabelText(/Contraseña/i), { target: { value: 'wrongpass' } });
    fireEvent.click(screen.getByRole('button', { name: /Iniciar Sesión/i }));

    // Assert
    await waitFor(() => {
      expect(screen.getByText('Credenciales incorrectas')).toBeInTheDocument();
      expect(localStorage.getItem('token')).toBeNull();
      expect(mockOnLogin).not.toHaveBeenCalled();
    });
  });
});
