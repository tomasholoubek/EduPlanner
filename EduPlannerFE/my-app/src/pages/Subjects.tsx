import React from 'react';
import SubjectCard from '../components/SubjectCard';
import Grid from '@mui/material/Grid';
import Box from '@mui/material/Box';
import Typography from '@mui/material/Typography';

const subjects = [
    { id: 1, name: 'Mathematics', description: 'Learn about numbers and equations.' },
    { id: 2, name: 'Science', description: 'Explore the wonders of the natural world.' },
    { id: 3, name: 'History', description: 'Dive into the past and learn about historical events.' },
    { id: 4, name: 'Geography', description: 'Understand the physical features of the Earth.' },
    { id: 5, name: 'Art', description: 'Express creativity through various forms of art.' },
    { id: 6, name: 'Music', description: 'Learn about rhythm, melody, and harmony.' },
    { id: 7, name: 'Physical Education', description: 'Stay active and learn about physical fitness.' },
    { id: 8, name: 'Computer Science', description: 'Explore programming and computational thinking.' },
    { id: 9, name: 'Economics', description: 'Understand the principles of markets and economies.' },
    { id: 10, name: 'Philosophy', description: 'Dive into the study of knowledge, reality, and existence.' },
];

const Subjects: React.FC = () => {
    return (
        <Box sx={{ px: 4, mt: 4 }}>
            <Typography variant="h4" gutterBottom>
                Předměty
            </Typography>
            <Grid container spacing={3}>
                {subjects.map((subject) => (
                    <Grid item key={subject.id} xs={12} sm={6} md={4} lg={3}>
                        <SubjectCard subject={subject} />
                    </Grid>
                ))}
            </Grid>
        </Box>
    );
};

export default Subjects;
