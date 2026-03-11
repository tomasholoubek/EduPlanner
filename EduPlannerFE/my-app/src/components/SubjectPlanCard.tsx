import React from 'react';
import {Box, Card, CardContent, Typography} from '@mui/material';
import {Assignment as AssignmentIcon} from '@mui/icons-material';
import {SubjectPlanDto} from '../api';
import {useNavigate} from 'react-router-dom';
import {formatSchoolYear, t, translateEnum} from '../utils';

const SubjectPlanCard: React.FC<{ subjectPlan: SubjectPlanDto }> = ({subjectPlan}) => {
  const navigate = useNavigate();

  const handleClick = () => {
    navigate(`/subject-plan/${subjectPlan.id}/versions`); // Navigate to SubjectPlanVersions with subjectPlan ID
  };

  return (
      <Card
          onClick={handleClick}
          sx={{
            height: '100%',
            cursor: 'pointer',
            position: 'relative',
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
            <AssignmentIcon sx={{color: 'primary.main', fontSize: 28}}/>
          </Box>
          <Typography variant="h6" sx={{fontWeight: 600, mb: 0.5}}>
            {subjectPlan.subject.name}
          </Typography>
          <Typography variant="body2" color="primary" sx={{fontWeight: 600, mb: 1}}>
            {translateEnum.grade(subjectPlan.grade)}
          </Typography>
          <Typography variant="caption" color="text.secondary" sx={{display: 'block'}}>
            {t('subjectPlanCard.schoolYearLabel')} {formatSchoolYear(subjectPlan.schoolYear)}
          </Typography>
        </CardContent>
      </Card>
  );
};

export default SubjectPlanCard;
