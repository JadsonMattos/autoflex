import { useEffect, useState } from 'react';
import {
  Box,
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  IconButton,
  MenuItem,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  TextField,
  Typography,
  Tooltip,
  Snackbar,
  Alert,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import DeleteIcon from '@mui/icons-material/Delete';
import { useAppDispatch, useAppSelector } from '../../../app/hooks';
import {
  fetchProductRawMaterials,
  addProductRawMaterial,
  removeProductRawMaterial,
  clearProductRawMaterials,
} from '../store/productSlice';
import { fetchRawMaterials } from '../../raw-materials/store/rawMaterialSlice';
import { useNotification } from '../../../shared/hooks/useNotification';

interface Props {
  open: boolean;
  onClose: () => void;
}

export default function ProductCompositionDialog({ open, onClose }: Props) {
  const dispatch = useAppDispatch();
  const { selectedProduct, productRawMaterials } = useAppSelector((state) => state.products);
  const { items: rawMaterials } = useAppSelector((state) => state.rawMaterials);
  const { notification, showNotification, closeNotification } = useNotification();

  const [addFormOpen, setAddFormOpen] = useState(false);
  const [form, setForm] = useState({ rawMaterialId: '', quantityNeeded: '' });

  useEffect(() => {
    if (open && selectedProduct) {
      dispatch(fetchProductRawMaterials(selectedProduct.id));
      dispatch(fetchRawMaterials());
    }
    return () => {
      dispatch(clearProductRawMaterials());
    };
  }, [open, selectedProduct, dispatch]);

  const availableRawMaterials = rawMaterials.filter(
    (rm) => !productRawMaterials.some((prm) => prm.rawMaterialId === rm.id)
  );

  const handleAdd = async () => {
    if (!selectedProduct) return;
    try {
      await dispatch(
        addProductRawMaterial({
          productId: selectedProduct.id,
          data: {
            rawMaterialId: parseInt(form.rawMaterialId),
            quantityNeeded: parseFloat(form.quantityNeeded),
          },
        })
      ).unwrap();
      showNotification('Raw material added', 'success');
      setForm({ rawMaterialId: '', quantityNeeded: '' });
      setAddFormOpen(false);
    } catch {
      showNotification('Failed to add raw material', 'error');
    }
  };

  const handleRemove = async (id: number) => {
    if (!selectedProduct) return;
    try {
      await dispatch(removeProductRawMaterial({ productId: selectedProduct.id, id })).unwrap();
      showNotification('Raw material removed', 'success');
    } catch {
      showNotification('Failed to remove raw material', 'error');
    }
  };

  return (
    <>
      <Dialog open={open} onClose={onClose} maxWidth="md" fullWidth>
        <DialogTitle>
          Composition: {selectedProduct?.name}
        </DialogTitle>
        <DialogContent>
          <Box display="flex" justifyContent="space-between" alignItems="center" mb={2} mt={1}>
            <Typography variant="body2" color="text.secondary">
              Raw materials required to produce this product
            </Typography>
            <Button
              size="small"
              startIcon={<AddIcon />}
              onClick={() => setAddFormOpen(true)}
              disabled={availableRawMaterials.length === 0}
            >
              Add Material
            </Button>
          </Box>

          {addFormOpen && (
            <Box display="flex" gap={2} mb={2} alignItems="flex-end">
              <TextField
                select
                label="Raw Material"
                size="small"
                value={form.rawMaterialId}
                onChange={(e) => setForm({ ...form, rawMaterialId: e.target.value })}
                sx={{ minWidth: 200 }}
              >
                {availableRawMaterials.map((rm) => (
                  <MenuItem key={rm.id} value={rm.id}>
                    {rm.name} (stock: {rm.stockQuantity})
                  </MenuItem>
                ))}
              </TextField>
              <TextField
                label="Qty Needed"
                type="number"
                size="small"
                value={form.quantityNeeded}
                onChange={(e) => setForm({ ...form, quantityNeeded: e.target.value })}
                inputProps={{ min: 0.0001, step: 0.01 }}
                sx={{ width: 140 }}
              />
              <Button
                variant="contained"
                size="small"
                onClick={handleAdd}
                disabled={!form.rawMaterialId || !form.quantityNeeded}
              >
                Add
              </Button>
              <Button size="small" onClick={() => setAddFormOpen(false)}>
                Cancel
              </Button>
            </Box>
          )}

          <TableContainer>
            <Table size="small">
              <TableHead>
                <TableRow>
                  <TableCell>Raw Material</TableCell>
                  <TableCell align="right">Quantity Needed</TableCell>
                  <TableCell align="center" width={80}>
                    Actions
                  </TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {productRawMaterials.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={3} align="center" sx={{ py: 3 }}>
                      <Typography color="text.secondary" variant="body2">
                        No raw materials associated
                      </Typography>
                    </TableCell>
                  </TableRow>
                ) : (
                  productRawMaterials.map((prm) => (
                    <TableRow key={prm.id} hover>
                      <TableCell>{prm.rawMaterialName}</TableCell>
                      <TableCell align="right">{prm.quantityNeeded}</TableCell>
                      <TableCell align="center">
                        <Tooltip title="Remove">
                          <IconButton
                            size="small"
                            color="error"
                            onClick={() => handleRemove(prm.id)}
                          >
                            <DeleteIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
            </Table>
          </TableContainer>
        </DialogContent>
        <DialogActions>
          <Button onClick={onClose}>Close</Button>
        </DialogActions>
      </Dialog>

      <Snackbar
        open={notification.open}
        autoHideDuration={3000}
        onClose={closeNotification}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
      >
        <Alert onClose={closeNotification} severity={notification.severity} variant="filled">
          {notification.message}
        </Alert>
      </Snackbar>
    </>
  );
}
