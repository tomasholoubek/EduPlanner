import React, { useEffect, useState } from 'react';
import {
  Box,
  Typography,
  Button,
  Grid,
  Card,
  CardContent,
  Chip,
  Alert,
  CircularProgress,
  Select,
  MenuItem,
  FormControl,
  InputLabel,
} from '@mui/material';
import {
  Add as AddIcon,
  Assignment as AssignmentIcon,
  CalendarToday as CalendarIcon,
} from '@mui/icons-material';

interface SubjectPlan {
  id: string;
  subject: string;
  grade: string;
  schoolYear: number;
  status: 'draft' | 'pending' | 'approved';
  updatedAt: string;
}

const Plans: React.FC = () => {
  const [plans, setPlans] = useState<SubjectPlan[]>([]);
  const [loading, setLoading] = useState(false);
  const [schoolYear, setSchoolYear] = useState<number>(2025);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    // TODO: Fetch plans from API
    setPlans([]);
  }, [schoolYear]);

  const handleCreatePlan = () => {
    // TODO: Open dialog to create new plan
    console.log('Create new plan');
  };

  const getStatusChip = (status: SubjectPlan['status']) => {
    const statusConfig = {
      draft: { label: 'Koncept', color: 'default' as const },
      pending: { label: 'Čeká na schválení', color: 'warning' as const },
      approved: { label: 'Schváleno', color: 'success' as const },
    };

    const config = statusConfig[status];
    return <Chip label={config.label} color={config.color} size="small" />;
  };

  return (
    <Box>
      {/* Header */}
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 4 }}>
        <Box sx={{ flexGrow: 1 }}>
          <Typography variant="h3" sx={{ fontWeight: 600, mb: 1 }}>
            Plány předmětů
          </Typography>
          <Typography variant="body1" color="text.secondary">
            Správa a tvorba učebních plánů pro jednotlivé předměty
          </Typography>
        </Box>
        <Box sx={{ display: 'flex', gap: 2, alignItems: 'center' }}>
          <FormControl sx={{ minWidth: 150 }}>
            <InputLabel>Školní rok</InputLabel>
            <Select
              value={schoolYear}
              label="Školní rok"
              onChange={(e) => setSchoolYear(Number(e.target.value))}
              size="small"
            >
              <MenuItem value={2024}>2024/2025</MenuItem>
              <MenuItem value={2025}>2025/2026</MenuItem>
              <MenuItem value={2026}>2026/2027</MenuItem>
            </Select>
          </FormControl>
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            onClick={handleCreatePlan}
            sx={{
              textTransform: 'none',
              fontWeight: 600,
              px: 3,
            }}
          >
            Nový plán
          </Button>
        </Box>
      </Box>

      {/* Error Alert */}
      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}

      {/* Loading State */}
      {loading && (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
          <CircularProgress />
        </Box>
      )}

      {/* Empty State */}
      {!loading && plans.length === 0 && (
        <Box
          sx={{
            textAlign: 'center',
            py: 8,
            px: 3,
          }}
        >
          <Box
            sx={{
              width: 80,
              height: 80,
              borderRadius: 3,
              bgcolor: 'rgba(20, 184, 166, 0.1)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              mx: 'auto',
              mb: 3,
            }}
          >
            <AssignmentIcon sx={{ fontSize: 48, color: 'text.secondary' }} />
          </Box>
          <Typography variant="h5" sx={{ fontWeight: 600, mb: 1 }}>
            Žádné plány
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
            Vytvořte první plán pro školní rok {schoolYear}/{schoolYear + 1}
          </Typography>
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            onClick={handleCreatePlan}
            sx={{
              textTransform: 'none',
              fontWeight: 600,
            }}
          >
            Vytvořit plán
          </Button>
        </Box>
      )}

      {/* Plans Grid */}
      {!loading && plans.length > 0 && (
        <Grid container spacing={3}>
          {plans.map((plan) => (
            <Grid item key={plan.id} xs={12} sm={6} md={4}>
              <Card
                sx={{
                  height: '100%',
                  cursor: 'pointer',
                  transition: 'all 0.2s',
                  '&:hover': {
                    transform: 'translateY(-4px)',
                    boxShadow: '0 8px 24px rgba(0, 0, 0, 0.12)',
                  },
                }}
              >
                <CardContent>
                  <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 2 }}>
                    <Box
                      sx={{
                        width: 48,
                        height: 48,
                        borderRadius: 2,
                        bgcolor: 'rgba(20, 184, 166, 0.1)',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                      }}
                    >
                      <AssignmentIcon sx={{ color: 'primary.main', fontSize: 28 }} />
                    </Box>
                    {getStatusChip(plan.status)}
                  </Box>
                  <Typography variant="h6" sx={{ fontWeight: 600, mb: 0.5 }}>
                    {plan.subject}
                  </Typography>
                  <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
                    {plan.grade} • {plan.schoolYear}/{plan.schoolYear + 1}
                  </Typography>
                  <Box sx={{ display: 'flex', alignItems: 'center', gap: 0.5 }}>
                    <CalendarIcon sx={{ fontSize: 14, color: 'text.secondary' }} />
                    <Typography variant="caption" color="text.secondary">
                      Aktualizováno {plan.updatedAt}
                    </Typography>
                  </Box>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}
    </Box>
  );
};

export default Plans;
