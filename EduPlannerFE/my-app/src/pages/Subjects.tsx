import React, { useEffect, useState } from 'react';
import SubjectCard from '../components/SubjectCard';
import AddCard from '../components/AddSubjectCard';
import Grid from '@mui/material/Grid';
import Box from '@mui/material/Box';
import Typography from '@mui/material/Typography';
import { SubjectControllerApi } from '../api/apis/SubjectControllerApi';
import { SubjectDto } from '../api/models/SubjectDto';

const Subjects: React.FC = () => {
    const [subjects, setSubjects] = useState<SubjectDto[]>([]);

    useEffect(() => {
        const subjectApi = new SubjectControllerApi();
        subjectApi.getAllSubjects()
            .then((data) => setSubjects(data))
            .catch((error) => console.error('Error fetching subjects:', error));
    }, []);

    return (
        <Box sx={{ px: 4, mt: 4 }}>
            <Typography variant="h3" my={5} textAlign={'center'}>
                Předměty
            </Typography>
            <Grid container spacing={5}>
                {subjects.map((subject) => (
                    <Grid item key={subject.id} xs={12} sm={6} md={4} lg={3}>
                        <SubjectCard subject={subject} />
                    </Grid>
                ))}
                <Grid item xs={12} sm={6} md={4} lg={3}>
                    <AddCard />
                </Grid>
            </Grid>
        </Box>
    );
};

export default Subjects;
