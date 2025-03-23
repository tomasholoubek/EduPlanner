import React from 'react';
import Grid from '@mui/material/Grid';
import Paper from '@mui/material/Paper';
import Typography from '@mui/material/Typography';
import { Box } from '@mui/material';

interface SubjectDto {
  name: string;
  description: string;
}

interface SubjectCardProps {
  subject: SubjectDto;
}

const SubjectCard: React.FC<SubjectCardProps> = ({ subject }) => {
  return (
    <Paper elevation={3} sx={{ p: 8, textAlign: 'center' }}>
      <Typography variant="h6">{subject.name}</Typography>
      <Typography variant="body2" color="text.secondary">
        {subject.description}
      </Typography>
    </Paper>
  );
};

export default SubjectCard;
