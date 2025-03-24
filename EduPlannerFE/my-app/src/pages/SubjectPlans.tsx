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
    const [schoolYear, setSchoolYear] = useState<number>(() => {
        // Load the year from localStorage or default to 2024
        const savedYear = localStorage.getItem('selectedSchoolYear');
        return savedYear ? Number(savedYear) : new Date().getFullYear();
    });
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
    }, [schoolYear]); // Re-fetch when schoolYear changes

    const handleYearChange = (event: SelectChangeEvent<number>) => {
        const selectedYear = Number(event.target.value);
        setSchoolYear(selectedYear);
        localStorage.setItem('selectedSchoolYear', selectedYear.toString()); // Save the selected year to localStorage
    };

    const years = [2024, 2025, 2026, 2027, 2028]; // Explicitly define the years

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
                    {years.map((year) => (
                        <MenuItem key={year} value={year}>
                            {year}
                        </MenuItem>
                    ))}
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