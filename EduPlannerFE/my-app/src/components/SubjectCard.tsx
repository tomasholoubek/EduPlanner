import React from 'react';
import Paper from '@mui/material/Paper';
import Typography from '@mui/material/Typography';
import { SubjectDto } from '../api/models/SubjectDto';
import { useNavigate } from 'react-router-dom';

const SubjectCard: React.FC<{ subject: SubjectDto }> = ({ subject }) => {
  const navigate = useNavigate();

  const handleClick = () => {
    navigate(`/subjects/${subject.id}/plans`); // Navigate to a dynamic route based on subject ID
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
      <Typography variant="h4">{subject.name}</Typography>
    </Paper>
  );
};

export default SubjectCard;
