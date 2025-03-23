import React from 'react';
import Grid from '@mui/material/Grid';
import Paper from '@mui/material/Paper';
import Typography from '@mui/material/Typography';

interface SubjectDto {
  name: string;
  description: string;
}

interface SubjectCardProps {
  subject: SubjectDto;
}

const SubjectCard: React.FC<SubjectCardProps> = ({ subject }) => {
  return (
    <Grid item xs={12} sm={6} md={4} lg={3}>
      <Paper elevation={4} style={{ padding: 20 }}>
        <Typography variant="h4">{subject.name}</Typography>
        <Typography variant="subtitle1">{subject.description}</Typography>
      </Paper>
    </Grid>
  );
};

export default SubjectCard;