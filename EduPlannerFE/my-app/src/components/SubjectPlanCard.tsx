import React from 'react';
import Paper from '@mui/material/Paper';
import Typography from '@mui/material/Typography';
import { SubjectPlanDto } from '../api/models/SubjectPlanDto';
import { useNavigate } from 'react-router-dom';

const SubjectPlanCard: React.FC<{ subjectPlan: SubjectPlanDto }> = ({ subjectPlan }) => {
  const navigate = useNavigate();

  const handleClick = () => {
    navigate(`/subject-plan/${subjectPlan.id}/versions`); // Navigate to SubjectPlanVersions with subjectPlan ID
  };

  return (
    <Paper
      elevation={8}
      sx={{
        p: 5,
        textAlign: 'center',
        borderRadius: 5,
        cursor: 'pointer', // Change cursor to pointer on hover
        transition: 'transform 0.2s ease, box-shadow 0.2s ease', // Smooth hover effect
        '&:hover': {
          transform: 'scale(1.03)', // Slightly enlarge the card on hover
          boxShadow: 10, // Increase shadow on hover
        },
      }}
      onClick={handleClick} // Handle click event
    >
      <Typography variant="h4">{subjectPlan.subject.name}</Typography>
      <Typography variant="h4">{subjectPlan.grade}</Typography>
    </Paper>
  );
};

export default SubjectPlanCard;
