import { render } from '@testing-library/react';
import type { RenderOptions } from '@testing-library/react';
import { Provider } from 'react-redux';
import { configureStore } from '@reduxjs/toolkit';
import { MemoryRouter } from 'react-router-dom';
import { ThemeProvider, createTheme } from '@mui/material';
import type { ReactElement, PropsWithChildren } from 'react';
import productReducer from '../features/products/store/productSlice';
import rawMaterialReducer from '../features/raw-materials/store/rawMaterialSlice';
import productionReducer from '../features/production/store/productionSlice';
import type { RootState } from '../app/store';

const theme = createTheme();

interface ExtendedRenderOptions extends Omit<RenderOptions, 'queries'> {
  preloadedState?: Partial<RootState>;
  route?: string;
}

export function renderWithProviders(
  ui: ReactElement,
  {
    preloadedState = {},
    route = '/',
    ...renderOptions
  }: ExtendedRenderOptions = {}
) {
  const store = configureStore({
    reducer: {
      products: productReducer,
      rawMaterials: rawMaterialReducer,
      production: productionReducer,
    },
    preloadedState: preloadedState as RootState,
  });

  function Wrapper({ children }: PropsWithChildren) {
    return (
      <Provider store={store}>
        <ThemeProvider theme={theme}>
          <MemoryRouter initialEntries={[route]}>
            {children}
          </MemoryRouter>
        </ThemeProvider>
      </Provider>
    );
  }

  return { store, ...render(ui, { wrapper: Wrapper, ...renderOptions }) };
}
