import { describe, it, expect, vi, beforeEach } from 'vitest';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import ProductPage from './ProductPage';
import { renderWithProviders } from '../../../test/test-utils';
import { productService } from '../services/productService';
import type { AxiosResponse } from 'axios';

vi.mock('../services/productService', () => ({
  productService: {
    getAll: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    delete: vi.fn(),
    getRawMaterials: vi.fn(),
    addRawMaterial: vi.fn(),
    removeRawMaterial: vi.fn(),
  },
}));

const mockProducts = [
  { id: 1, name: 'Premium Package', value: 250 },
  { id: 2, name: 'Standard Package', value: 100 },
];

function mockAxiosResponse<T>(data: T): Promise<AxiosResponse<T>> {
  return Promise.resolve({ data, status: 200, statusText: 'OK', headers: {}, config: {} } as AxiosResponse<T>);
}

beforeEach(() => {
  vi.mocked(productService.getAll).mockReturnValue(mockAxiosResponse(mockProducts));
  vi.mocked(productService.create).mockImplementation((data) =>
    mockAxiosResponse({ id: 3, ...data })
  );
  vi.mocked(productService.delete).mockReturnValue(mockAxiosResponse(undefined));
});

describe('ProductPage', () => {
  it('should render the page title and products after loading', async () => {
    renderWithProviders(<ProductPage />);

    await waitFor(() => {
      expect(screen.getByText('Products')).toBeInTheDocument();
      expect(screen.getByText('Premium Package')).toBeInTheDocument();
      expect(screen.getByText('Standard Package')).toBeInTheDocument();
    });
  });

  it('should render New Product button', async () => {
    renderWithProviders(<ProductPage />);
    await waitFor(() => {
      expect(screen.getByText('New Product')).toBeInTheDocument();
    });
  });

  it('should show empty state when no products', async () => {
    vi.mocked(productService.getAll).mockReturnValue(mockAxiosResponse([]));
    renderWithProviders(<ProductPage />);
    await waitFor(() => {
      expect(screen.getByText('No products found')).toBeInTheDocument();
    });
  });

  it('should render table headers', async () => {
    renderWithProviders(<ProductPage />);
    await waitFor(() => {
      expect(screen.getByText('ID')).toBeInTheDocument();
    });
    expect(screen.getByText('Name')).toBeInTheDocument();
    expect(screen.getByText('Value')).toBeInTheDocument();
    expect(screen.getByText('Actions')).toBeInTheDocument();
  });

  it('should show loading spinner initially', () => {
    // Make the promise never resolve to keep loading
    vi.mocked(productService.getAll).mockReturnValue(new Promise(() => {}));
    renderWithProviders(<ProductPage />);
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });

  it('should open create dialog when New Product is clicked', async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPage />);

    await waitFor(() => {
      expect(screen.getByText('New Product')).toBeInTheDocument();
    });

    await user.click(screen.getByText('New Product'));

    await waitFor(() => {
      expect(screen.getByLabelText('Name')).toBeInTheDocument();
      expect(screen.getByLabelText('Value')).toBeInTheDocument();
    });
  });

  it('should open edit dialog with product data', async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPage />);

    await waitFor(() => {
      expect(screen.getByText('Premium Package')).toBeInTheDocument();
    });

    const editButtons = screen.getAllByTestId('EditIcon');
    await user.click(editButtons[0].closest('button')!);

    await waitFor(() => {
      expect(screen.getByText('Edit Product')).toBeInTheDocument();
    });
  });

  it('should show delete confirmation dialog', async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPage />);

    await waitFor(() => {
      expect(screen.getByText('Premium Package')).toBeInTheDocument();
    });

    const deleteButtons = screen.getAllByTestId('DeleteIcon');
    await user.click(deleteButtons[0].closest('button')!);

    await waitFor(() => {
      expect(screen.getByText('Confirm Delete')).toBeInTheDocument();
      expect(screen.getByText('Are you sure you want to delete this product?')).toBeInTheDocument();
    });
  });

  it('should format currency values correctly', async () => {
    vi.mocked(productService.getAll).mockReturnValue(
      mockAxiosResponse([{ id: 1, name: 'Expensive', value: 1234.56 }])
    );
    renderWithProviders(<ProductPage />);

    await waitFor(() => {
      expect(screen.getByText('$1,234.56')).toBeInTheDocument();
    });
  });

  it('should save a new product', async () => {
    const user = userEvent.setup();
    renderWithProviders(<ProductPage />);

    await waitFor(() => {
      expect(screen.getByText('New Product')).toBeInTheDocument();
    });

    await user.click(screen.getByText('New Product'));

    await waitFor(() => {
      expect(screen.getByLabelText('Name')).toBeInTheDocument();
    });

    await user.type(screen.getByLabelText('Name'), 'Economy Package');
    await user.type(screen.getByLabelText('Value'), '50');

    await user.click(screen.getByText('Save'));

    await waitFor(() => {
      expect(productService.create).toHaveBeenCalledWith({
        name: 'Economy Package',
        value: 50,
      });
    });
  });
});
