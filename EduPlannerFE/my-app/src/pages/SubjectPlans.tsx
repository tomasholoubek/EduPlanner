import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { SelectChangeEvent } from '@mui/material/Select';
import Grid from '@mui/material/Grid';
import Box from '@mui/material/Box';
import Typography from '@mui/material/Typography';
import MenuItem from '@mui/material/MenuItem';
import Select from '@mui/material/Select';
import { SubjectPlanDto } from '../api/models/SubjectPlanDto';
import { SubjectPlanControllerApi } from '../api/apis/SubjectPlanControllerApi';
import SubjectPlanCard from '../components/SubjectPlanCard';


const SubjectPlans: React.FC = () => {
    const { subjectId } = useParams<{ subjectId: string }>(); // Get subjectId from the URL
    const [schoolYear, setSchoolYear] = useState<number>(new Date().getFullYear()); // Default to current year
    const [subjectPlans, setSubjectPlans] = useState<SubjectPlanDto[]>([]);

    useEffect(() => {
        if (!subjectId) return;

        const subjectPlanApi = new SubjectPlanControllerApi();

        // Fetch subject plans based on subjectId and schoolYear
        subjectPlanApi.getAllSubjectPlansBySubjectIdAndSchoolYear({ subjectId, schoolYear })
            .then((data) => {
                setSubjectPlans(data);
            })
            .catch((error) => {
                console.error('Error fetching subject plans:', error);
            });
    }, [subjectId, schoolYear]); // Re-fetch when subjectId or schoolYear changes
    
    const handleYearChange = (event: SelectChangeEvent<number>) => {
        setSchoolYear(Number(event.target.value));
    };

    return (
        <Box sx={{ px: 4, mt: 4 }}>
            <Typography variant="h3" my={5} textAlign="center">
                Plány předmětu
            </Typography>

            {/* Year Filter */}
            <Box sx={{ display: 'flex', justifyContent: 'center', mb: 4 }}>
                <Select
                    value={schoolYear}
                    onChange={handleYearChange}
                    displayEmpty
                    sx={{ minWidth: 200 }}
                >
                    {[...Array(5)].map((_, index) => {
                        const year = new Date().getFullYear() - index;
                        return (
                            <MenuItem key={year} value={year}>
                                {year}
                            </MenuItem>
                        );
                    })}
                </Select>
            </Box>
            <Grid container spacing={5}>
                {subjectPlans.map((subjectPlan) => (
                    <Grid item key={subjectPlan.id} xs={12} sm={6} md={4} lg={3}>
                        <SubjectPlanCard subjectPlan={subjectPlan} />
                    </Grid>
                ))}
            </Grid>
        </Box>
    );
};

export default SubjectPlans;