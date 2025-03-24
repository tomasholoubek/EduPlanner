import React, { useEffect, useState } from 'react';
import SubjectCard from '../components/SubjectCard';
import Grid from '@mui/material/Grid';
import Box from '@mui/material/Box';
import Typography from '@mui/material/Typography';
import { SubjectControllerApi } from '../api/apis/SubjectControllerApi';
import { SubjectDto } from '../api/models/SubjectDto';

const Subjects: React.FC = () => {
    const [subjects, setSubjects] = useState<SubjectDto[]>([]);

    useEffect(() => {
        // Vytvoření instance SubjectControllerApi
        const subjectApi = new SubjectControllerApi();

        // Načítání dat z API
        subjectApi.getAllSubjects()
            .then((data) => {
                setSubjects(data); // Uložení dat do stavu
            })
            .catch((error) => {
                console.error('Error fetching subjects:', error); // Chyba při načítání dat
            });
    }, []); // Prázdný seznam závislostí znamená, že efekt běží pouze při prvním renderování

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
            </Grid>
        </Box>
    );
};

export default Subjects;
