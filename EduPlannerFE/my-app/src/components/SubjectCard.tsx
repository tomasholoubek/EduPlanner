import React from 'react';
import Grid from '@mui/material/Grid';
import Paper from '@mui/material/Paper';
import Typography from '@mui/material/Typography';
import { SubjectDto } from '../api/models/SubjectDto';

const SubjectCard: React.FC<{ subject: SubjectDto }> = ({ subject }) => {
  return (
    <Paper elevation={8} sx={{ p: 8, textAlign: 'center', borderRadius: 2 }}>
      <Typography variant="h4">{subject.name}</Typography>
    </Paper>
  );
};

export default SubjectCard;
