import { describe, it, expect, vi, beforeEach } from 'vitest';
import { screen, waitFor } from '@testing-library/react';
import ProductionPage from './ProductionPage';
import { renderWithProviders } from '../../../test/test-utils';
import { productionService } from '../services/productionService';
import type { AxiosResponse } from 'axios';

vi.mock('../services/productionService', () => ({
  productionService: {
    getSuggestion: vi.fn(),
  },
}));

function mockAxiosResponse<T>(data: T): Promise<AxiosResponse<T>> {
  return Promise.resolve({ data, status: 200, statusText: 'OK', headers: {}, config: {} } as AxiosResponse<T>);
}

const emptySuggestion = { items: [], grandTotal: 0 };

const fullSuggestion = {
  items: [
    {
      productId: 1,
      productName: 'Premium Package',
      productValue: 250,
      quantity: 40,
      totalValue: 10000,
    },
    {
      productId: 2,
      productName: 'Standard Package',
      productValue: 100,
      quantity: 20,
      totalValue: 2000,
    },
  ],
  grandTotal: 12000,
};

beforeEach(() => {
  vi.mocked(productionService.getSuggestion).mockReturnValue(
    mockAxiosResponse(emptySuggestion)
  );
});

describe('ProductionPage', () => {
  it('should render the page title', async () => {
    renderWithProviders(<ProductionPage />);
    await waitFor(() => {
      expect(screen.getByText('Production Suggestion')).toBeInTheDocument();
    });
  });

  it('should render Refresh button', async () => {
    renderWithProviders(<ProductionPage />);
    await waitFor(() => {
      expect(screen.getByText('Refresh')).toBeInTheDocument();
    });
  });

  it('should render description text', async () => {
    renderWithProviders(<ProductionPage />);
    await waitFor(() => {
      expect(
        screen.getByText(/Products that can be produced with the current raw material stock/)
      ).toBeInTheDocument();
    });
  });

  it('should render table headers', async () => {
    renderWithProviders(<ProductionPage />);
    await waitFor(() => {
      expect(screen.getByText('Product')).toBeInTheDocument();
    });
    expect(screen.getByText('Unit Value')).toBeInTheDocument();
    expect(screen.getByText('Quantity')).toBeInTheDocument();
    expect(screen.getByText('Total Value')).toBeInTheDocument();
  });

  it('should show empty state when no items', async () => {
    renderWithProviders(<ProductionPage />);
    await waitFor(() => {
      expect(
        screen.getByText('No products can be produced with the current stock')
      ).toBeInTheDocument();
    });
  });

  it('should render suggestion items with data', async () => {
    vi.mocked(productionService.getSuggestion).mockReturnValue(
      mockAxiosResponse(fullSuggestion)
    );
    renderWithProviders(<ProductionPage />);

    await waitFor(() => {
      expect(screen.getByText('Premium Package')).toBeInTheDocument();
    });
    expect(screen.getByText('Standard Package')).toBeInTheDocument();
    expect(screen.getByText('$10,000.00')).toBeInTheDocument();
    expect(screen.getByText('$2,000.00')).toBeInTheDocument();
    expect(screen.getByText('$12,000.00')).toBeInTheDocument();
    expect(screen.getByText('Total Production Value')).toBeInTheDocument();
  });

  it('should show loading state', () => {
    vi.mocked(productionService.getSuggestion).mockReturnValue(new Promise(() => {}));
    renderWithProviders(<ProductionPage />);
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });

  it('should not show grand total card when no items', async () => {
    renderWithProviders(<ProductionPage />);
    await waitFor(() => {
      expect(
        screen.getByText('No products can be produced with the current stock')
      ).toBeInTheDocument();
    });
    expect(screen.queryByText('Total Production Value')).not.toBeInTheDocument();
  });
});
