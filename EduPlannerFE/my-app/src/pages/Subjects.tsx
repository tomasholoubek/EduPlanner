import React, { useEffect, useState } from 'react';
import {
  Box,
  Typography,
  Button,
  Grid,
  Card,
  CardContent,
  Alert,
  CircularProgress,
} from '@mui/material';
import {
  Add as AddIcon,
  MenuBook as MenuBookIcon,
} from '@mui/icons-material';
import { SubjectControllerApi } from '../api/generated/src/apis';
import { SubjectDto } from '../api/generated/src/models';
import { getApiConfig } from '../api/apiConfig';

const Subjects: React.FC = () => {
  const [subjects, setSubjects] = useState<SubjectDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const fetchSubjects = async () => {
      try {
        setLoading(true);
        const subjectApi = new SubjectControllerApi(getApiConfig());
        const data = await subjectApi.getAllSubjects();
        setSubjects(data);
        setError(null);
      } catch (err) {
        console.error('Error fetching subjects:', err);
        setError('Nepodařilo se načíst předměty');
      } finally {
        setLoading(false);
      }
    };

    fetchSubjects();
  }, []);

  const handleCreateSubject = () => {
    // TODO: Open dialog to create new subject
    console.log('Create new subject');
  };

  return (
    <Box>
      {/* Header */}
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 4 }}>
        <Box>
          <Typography variant="h3" sx={{ fontWeight: 600, mb: 1 }}>
            Předměty
          </Typography>
          <Typography variant="body1" color="text.secondary">
            Správa školních předmětů a ročníků
          </Typography>
        </Box>
        <Button
          variant="contained"
          startIcon={<AddIcon />}
          onClick={handleCreateSubject}
          sx={{
            textTransform: 'none',
            fontWeight: 600,
            px: 3,
          }}
        >
          Nový předmět
        </Button>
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
      {!loading && subjects.length === 0 && (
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
            <MenuBookIcon sx={{ fontSize: 48, color: 'text.secondary' }} />
          </Box>
          <Typography variant="h5" sx={{ fontWeight: 600, mb: 1 }}>
            Žádné předměty
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
            Vytvořte první předmět pro začátek
          </Typography>
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            onClick={handleCreateSubject}
            sx={{
              textTransform: 'none',
              fontWeight: 600,
            }}
          >
            Vytvořit předmět
          </Button>
        </Box>
      )}

      {/* Subjects Grid */}
      {!loading && subjects.length > 0 && (
        <Grid container spacing={3}>
          {subjects.map((subject) => (
            <Grid item key={subject.id} xs={12} sm={6} md={4} lg={3}>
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
                  <Box
                    sx={{
                      width: 48,
                      height: 48,
                      borderRadius: 2,
                      bgcolor: 'rgba(20, 184, 166, 0.1)',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      mb: 2,
                    }}
                  >
                    <MenuBookIcon sx={{ color: 'primary.main', fontSize: 28 }} />
                  </Box>
                  <Typography variant="h6" sx={{ fontWeight: 600, mb: 1 }}>
                    {subject.name}
                  </Typography>
                  <Typography variant="body2" color="text.secondary">
                    {subject.grades ? `Ročníky: ${subject.grades.join(', ')}` : 'Bez ročníků'}
                  </Typography>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      )}
    </Box>
  );
};

export default Subjects;
