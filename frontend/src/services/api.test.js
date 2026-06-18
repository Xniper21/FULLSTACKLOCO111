jest.mock('axios');
import axios from 'axios';

describe('productosAPI', () => {
  it('listar llama a apiClient.get y devuelve datos', async () => {
    const mockGet = jest.fn().mockResolvedValue({ data: [{ id: 1, nombre: 'ProductoX' }] });
    // mock axios.create to return an object that includes interceptors.request.use
    axios.create.mockReturnValue({
      get: mockGet,
      interceptors: {
        request: {
          use: jest.fn((handler) => handler),
        },
      },
    });

    // require the module after axios.create is mocked so its initialization uses the mock
    const { productosAPI } = require('./api');

    const resp = await productosAPI.listar();

    expect(mockGet).toHaveBeenCalledWith('/bff/inventario/productos');
    expect(resp.data).toEqual([{ id: 1, nombre: 'ProductoX' }]);
  });
});
