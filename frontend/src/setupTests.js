import '@testing-library/jest-dom';
import React from 'react';

// Mock de recharts para evitar problemas con ResponsiveContainer y SVGs en JSDOM
jest.mock('recharts', () => {
  const original = jest.requireActual('recharts');
  return {
    ...original,
    ResponsiveContainer: ({ children }) => (
      <div style={{ width: '800px', height: '400px' }} data-testid="responsive-container">
        {children}
      </div>
    ),
  };
});
