import React, { useState, useEffect } from 'react';
import { useUsers } from '../hooks/useUsers';
import { t } from '../utils';
import {
  Box,
  Typography,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Paper,
  Chip,
  IconButton,
  Alert,
  CircularProgress,
  TextField,
  InputAdornment,
  Tooltip,
} from '@mui/material';
import {
  Search as SearchIcon,
  Edit as EditIcon,
  School as SchoolIcon,
} from '@mui/icons-material';
import TeacherSubjectsDialog from '../components/TeacherSubjectsDialog';
import { UserControllerApi } from '../api/apis';
import { SubjectControllerApi } from '../api/apis/SubjectControllerApi';
import { getApiConfig } from '../api/apiConfig';
import { UserDto, SubjectDto } from '../api/models';


const Teachers: React.FC = () => {
  const [searchQuery, setSearchQuery] = useState('');
  const { users: teachers, loading, error, refetch } = useUsers({ role: 'TEACHER', searchQuery });
  const [allSubjects, setAllSubjects] = useState<SubjectDto[]>([]);
  const [subjectsError, setSubjectsError] = useState<string | null>(null);
  const [selectedTeacher, setSelectedTeacher] = useState<UserDto | null>(null);
  const [isDialogOpen, setIsDialogOpen] = useState(false);

  useEffect(() => {
    const fetchSubjects = async () => {
      try {
        const subjectApi = new SubjectControllerApi(getApiConfig());
        const data = await subjectApi.getAllSubjects();
        setAllSubjects(data);
      } catch (err) {
        console.error('Error fetching subjects:', err);
        setSubjectsError(t('common.labels.error'));
      }
    };
    fetchSubjects();
  }, []);

  const handleOpenDialog = (teacher: UserDto) => {
    setSelectedTeacher(teacher);
    setIsDialogOpen(true);
  };

  const handleCloseDialog = () => {
    setIsDialogOpen(false);
    setSelectedTeacher(null);
  };

  const handleSave = async (teacherId: string, toAdd: string[], toRemove: string[]) => {
    const api = new UserControllerApi(getApiConfig());
    try {
      if (toAdd.length > 0) {
        await api.addSubjectsToUser({ id: teacherId, userSubjectsUpdateDto: { subjectIds: toAdd } });
      }
      for (const subjectId of toRemove) {
        await api.removeSubjectFromUser({ userId: teacherId, subjectId });
      }
      refetch();
    } catch (err) {
      console.error('Error saving teacher subjects:', err);
      await refetch();
      throw err;
    }
  };

  return (
    <Box>
      {/* Header */}
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', mb: 4 }}>
        <Box sx={{ flexGrow: 1 }}>
          <Typography variant="h3" sx={{ fontWeight: 600, mb: 1 }}>
            {t('teachers.title')}
          </Typography>
          <Typography variant="body1" color="text.secondary">
            {t('teachers.subtitle')}
          </Typography>
        </Box>
      </Box>

      {/* Search */}
      <Box sx={{ mb: 3 }}>
        <TextField
          fullWidth
          placeholder={t('teachers.searchPlaceholder')}
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          InputProps={{
            startAdornment: (
              <InputAdornment position="start">
                <SearchIcon />
              </InputAdornment>
            ),
          }}
          sx={{ maxWidth: 500 }}
        />
      </Box>

      {/* Error Alert */}
      {error && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {error}
        </Alert>
      )}
      {subjectsError && (
        <Alert severity="error" sx={{ mb: 3 }}>
          {subjectsError}
        </Alert>
      )}

      {/* Loading State */}
      {loading && (
        <Box sx={{ display: 'flex', justifyContent: 'center', py: 8 }}>
          <CircularProgress />
        </Box>
      )}

      {/* Empty State */}
      {!loading && teachers.length === 0 && (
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
            <SchoolIcon sx={{ fontSize: 48, color: 'text.secondary' }} />
          </Box>
          <Typography variant="h5" sx={{ fontWeight: 600, mb: 1 }}>
            {t('teachers.emptyState.title')}
          </Typography>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 3 }}>
            {t('teachers.emptyState.subtitle')}
          </Typography>
        </Box>
      )}

      {/* Teachers Table */}
      {!loading && teachers.length > 0 && (
        <TableContainer component={Paper} elevation={0} sx={{ border: '1px solid', borderColor: 'divider' }}>
          <Table>
            <TableHead>
              <TableRow>
                <TableCell sx={{ fontWeight: 600 }}>{t('teachers.table.name')}</TableCell>
                <TableCell sx={{ fontWeight: 600 }}>{t('teachers.table.email')}</TableCell>
                <TableCell sx={{ fontWeight: 600 }}>{t('teachers.table.subjects')}</TableCell>
                <TableCell align="right" sx={{ fontWeight: 600 }}>
                  {t('teachers.table.actions')}
                </TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {teachers.map((teacher) => (
                <TableRow key={teacher.id} hover>
                  <TableCell>{teacher.name}</TableCell>
                  <TableCell>{teacher.email}</TableCell>
                  <TableCell>
                    {teacher.subjects && teacher.subjects.length > 0 ? (
                      <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
                        {teacher.subjects.map((subject) => (
                          <Chip
                            key={subject.id}
                            label={subject.name}
                            size="small"
                            sx={{ height: 22, fontSize: '0.6875rem', fontWeight: 600 }}
                          />
                        ))}
                      </Box>
                    ) : (
                      <Typography variant="body2" color="text.secondary">
                        {t('teachers.noSubjectsAssigned')}
                      </Typography>
                    )}
                  </TableCell>
                  <TableCell align="right">
                    <Tooltip title={t('teachers.assignDialog.title')}>
                      <IconButton size="small" onClick={() => handleOpenDialog(teacher)}>
                        <EditIcon />
                      </IconButton>
                    </Tooltip>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </TableContainer>
      )}

      <TeacherSubjectsDialog
        open={isDialogOpen}
        teacher={selectedTeacher}
        allSubjects={allSubjects}
        onClose={handleCloseDialog}
        onSave={handleSave}
      />
    </Box>
  );
};

export default Teachers;
