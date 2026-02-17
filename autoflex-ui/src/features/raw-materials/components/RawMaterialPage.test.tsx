import { describe, it, expect, vi, beforeEach } from 'vitest';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import RawMaterialPage from './RawMaterialPage';
import { renderWithProviders } from '../../../test/test-utils';
import { rawMaterialService } from '../services/rawMaterialService';
import type { AxiosResponse } from 'axios';

vi.mock('../services/rawMaterialService', () => ({
  rawMaterialService: {
    getAll: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    delete: vi.fn(),
  },
}));

const mockMaterials = [
  { id: 1, name: 'LDPE Resin', stockQuantity: 5000 },
  { id: 2, name: 'Ink Pigment', stockQuantity: 300 },
];

function mockAxiosResponse<T>(data: T): Promise<AxiosResponse<T>> {
  return Promise.resolve({ data, status: 200, statusText: 'OK', headers: {}, config: {} } as AxiosResponse<T>);
}

beforeEach(() => {
  vi.mocked(rawMaterialService.getAll).mockReturnValue(mockAxiosResponse(mockMaterials));
  vi.mocked(rawMaterialService.create).mockImplementation((data) =>
    mockAxiosResponse({ id: 3, ...data })
  );
  vi.mocked(rawMaterialService.delete).mockReturnValue(mockAxiosResponse(undefined));
});

describe('RawMaterialPage', () => {
  it('should render the page title and materials after loading', async () => {
    renderWithProviders(<RawMaterialPage />);

    await waitFor(() => {
      expect(screen.getByText('Raw Materials')).toBeInTheDocument();
      expect(screen.getByText('LDPE Resin')).toBeInTheDocument();
      expect(screen.getByText('Ink Pigment')).toBeInTheDocument();
    });
  });

  it('should render New Raw Material button', async () => {
    renderWithProviders(<RawMaterialPage />);
    await waitFor(() => {
      expect(screen.getByText('New Raw Material')).toBeInTheDocument();
    });
  });

  it('should show empty state when no materials', async () => {
    vi.mocked(rawMaterialService.getAll).mockReturnValue(mockAxiosResponse([]));
    renderWithProviders(<RawMaterialPage />);
    await waitFor(() => {
      expect(screen.getByText('No raw materials found')).toBeInTheDocument();
    });
  });

  it('should render table headers', async () => {
    renderWithProviders(<RawMaterialPage />);
    await waitFor(() => {
      expect(screen.getByText('ID')).toBeInTheDocument();
    });
    expect(screen.getByText('Name')).toBeInTheDocument();
    expect(screen.getByText('Stock Quantity')).toBeInTheDocument();
    expect(screen.getByText('Actions')).toBeInTheDocument();
  });

  it('should show loading spinner initially', () => {
    vi.mocked(rawMaterialService.getAll).mockReturnValue(new Promise(() => {}));
    renderWithProviders(<RawMaterialPage />);
    expect(screen.getByRole('progressbar')).toBeInTheDocument();
  });

  it('should open create dialog when button is clicked', async () => {
    const user = userEvent.setup();
    renderWithProviders(<RawMaterialPage />);

    await waitFor(() => {
      expect(screen.getByText('New Raw Material')).toBeInTheDocument();
    });

    await user.click(screen.getByText('New Raw Material'));

    await waitFor(() => {
      expect(screen.getByLabelText('Name')).toBeInTheDocument();
      expect(screen.getByLabelText('Stock Quantity')).toBeInTheDocument();
    });
  });

  it('should open edit dialog with material data', async () => {
    const user = userEvent.setup();
    renderWithProviders(<RawMaterialPage />);

    await waitFor(() => {
      expect(screen.getByText('LDPE Resin')).toBeInTheDocument();
    });

    const editButtons = screen.getAllByTestId('EditIcon');
    await user.click(editButtons[0].closest('button')!);

    await waitFor(() => {
      expect(screen.getByText('Edit Raw Material')).toBeInTheDocument();
    });
  });

  it('should show delete confirmation dialog', async () => {
    const user = userEvent.setup();
    renderWithProviders(<RawMaterialPage />);

    await waitFor(() => {
      expect(screen.getByText('LDPE Resin')).toBeInTheDocument();
    });

    const deleteButtons = screen.getAllByTestId('DeleteIcon');
    await user.click(deleteButtons[0].closest('button')!);

    await waitFor(() => {
      expect(screen.getByText('Confirm Delete')).toBeInTheDocument();
      expect(screen.getByText('Are you sure you want to delete this raw material?')).toBeInTheDocument();
    });
  });

  it('should format stock quantity with commas', async () => {
    renderWithProviders(<RawMaterialPage />);
    await waitFor(() => {
      expect(screen.getByText('5,000')).toBeInTheDocument();
    });
  });

  it('should save a new raw material', async () => {
    const user = userEvent.setup();
    renderWithProviders(<RawMaterialPage />);

    await waitFor(() => {
      expect(screen.getByText('New Raw Material')).toBeInTheDocument();
    });

    await user.click(screen.getByText('New Raw Material'));

    await waitFor(() => {
      expect(screen.getByLabelText('Name')).toBeInTheDocument();
    });

    await user.type(screen.getByLabelText('Name'), 'New Pigment');
    await user.type(screen.getByLabelText('Stock Quantity'), '100');

    await user.click(screen.getByText('Save'));

    await waitFor(() => {
      expect(rawMaterialService.create).toHaveBeenCalledWith({
        name: 'New Pigment',
        stockQuantity: 100,
      });
    });
  });
});
