import { useEffect } from 'react';
import {
  Box,
  Button,
  Card,
  CardContent,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Typography,
  CircularProgress,
  Chip,
  Paper,
} from '@mui/material';
import RefreshIcon from '@mui/icons-material/Refresh';
import FactoryIcon from '@mui/icons-material/Factory';
import { useAppDispatch, useAppSelector } from '../../../app/hooks';
import { fetchProductionSuggestion } from '../store/productionSlice';

export default function ProductionPage() {
  const dispatch = useAppDispatch();
  const { suggestion, loading, error } = useAppSelector((state) => state.production);

  useEffect(() => {
    dispatch(fetchProductionSuggestion());
  }, [dispatch]);

  const formatCurrency = (value: number) =>
    new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(value);

  return (
    <Box>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={3}>
        <Typography variant="h5">Production Suggestion</Typography>
        <Button
          variant="contained"
          startIcon={<RefreshIcon />}
          onClick={() => dispatch(fetchProductionSuggestion())}
          disabled={loading}
        >
          Refresh
        </Button>
      </Box>

      <Typography variant="body2" color="text.secondary" mb={3}>
        Products that can be produced with the current raw material stock, prioritized by highest
        value.
      </Typography>

      {loading ? (
        <Box display="flex" justifyContent="center" mt={4}>
          <CircularProgress />
        </Box>
      ) : error ? (
        <Typography color="error">{error}</Typography>
      ) : (
        <>
          <Card sx={{ mb: 3 }}>
            <CardContent sx={{ p: 0, '&:last-child': { pb: 0 } }}>
              <TableContainer>
                <Table>
                  <TableHead>
                    <TableRow>
                      <TableCell>Product</TableCell>
                      <TableCell align="right">Unit Value</TableCell>
                      <TableCell align="right">Quantity</TableCell>
                      <TableCell align="right">Total Value</TableCell>
                    </TableRow>
                  </TableHead>
                  <TableBody>
                    {!suggestion || suggestion.items.length === 0 ? (
                      <TableRow>
                        <TableCell colSpan={4} align="center" sx={{ py: 4 }}>
                          <Box display="flex" flexDirection="column" alignItems="center" gap={1}>
                            <FactoryIcon sx={{ fontSize: 48, color: 'text.disabled' }} />
                            <Typography color="text.secondary">
                              No products can be produced with the current stock
                            </Typography>
                          </Box>
                        </TableCell>
                      </TableRow>
                    ) : (
                      suggestion.items.map((item) => (
                        <TableRow key={item.productId} hover>
                          <TableCell>
                            <Box display="flex" alignItems="center" gap={1}>
                              {item.productName}
                              <Chip
                                label={`ID: ${item.productId}`}
                                size="small"
                                variant="outlined"
                              />
                            </Box>
                          </TableCell>
                          <TableCell align="right">
                            {formatCurrency(item.productValue)}
                          </TableCell>
                          <TableCell align="right">
                            <Chip
                              label={item.quantity}
                              color="primary"
                              size="small"
                            />
                          </TableCell>
                          <TableCell align="right" sx={{ fontWeight: 600 }}>
                            {formatCurrency(item.totalValue)}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </TableContainer>
            </CardContent>
          </Card>

          {suggestion && suggestion.items.length > 0 && (
            <Paper
              sx={{
                p: 3,
                background: 'linear-gradient(135deg, #1565c0 0%, #00897b 100%)',
                color: 'white',
              }}
            >
              <Box display="flex" justifyContent="space-between" alignItems="center">
                <Typography variant="h6">Total Production Value</Typography>
                <Typography variant="h4" fontWeight={700}>
                  {formatCurrency(suggestion.grandTotal)}
                </Typography>
              </Box>
            </Paper>
          )}
        </>
      )}
    </Box>
  );
}
