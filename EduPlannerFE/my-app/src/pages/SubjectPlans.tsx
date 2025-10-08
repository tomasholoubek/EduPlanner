import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { SelectChangeEvent } from '@mui/material/Select';
import Grid from '@mui/material/Grid';
import Box from '@mui/material/Box';
import Typography from '@mui/material/Typography';
import MenuItem from '@mui/material/MenuItem';
import Select from '@mui/material/Select';
import { SubjectPlanDto } from '../api/models/SubjectPlanDto';
import { SubjectDto } from '../api/models/SubjectDto';
import { SubjectPlanControllerApi } from '../api/apis/SubjectPlanControllerApi';
import { SubjectControllerApi } from '../api/apis/SubjectControllerApi';
import SubjectPlanCard from '../components/SubjectPlanCard';

const SubjectPlans: React.FC = () => {
    const [schoolYear, setSchoolYear] = useState<number>(() => {
        // Load the year from localStorage or default to the current year
        const savedYear = localStorage.getItem('selectedSchoolYear');
        return savedYear ? Number(savedYear) : new Date().getFullYear();
    });
    const [selectedSubject, setSelectedSubject] = useState<string>(() => {
        // Load the subjectId from localStorage or default to an empty string
        return localStorage.getItem('selectedSubjectId') || '';
    });
    const [subjects, setSubjects] = useState<SubjectDto[]>([]);
    const [subjectPlans, setSubjectPlans] = useState<SubjectPlanDto[]>([]);

    useEffect(() => {
        const subjectApi = new SubjectControllerApi();

        // Fetch all subjects
        subjectApi.getAllSubjects()
            .then((data) => {
                setSubjects(data);
                // Set the default subject to the first one if none is selected
                if (!selectedSubject && data.length > 0) {
                    const defaultSubjectId = data[0].id;
                    if (defaultSubjectId) {
                        setSelectedSubject(defaultSubjectId);
                        localStorage.setItem('selectedSubjectId', defaultSubjectId);
                    }
                }
            })
            .catch((error) => {
                console.error('Error fetching subjects:', error);
            });
    }, []); // Fetch subjects only once on component mount

    useEffect(() => {
        if (!selectedSubject) return;

        const subjectPlanApi = new SubjectPlanControllerApi();

        // Fetch subject plans based on selectedSubject and schoolYear
        subjectPlanApi.getAllSubjectPlansBySubjectIdAndSchoolYear({ subjectId: selectedSubject, schoolYear })
            .then((data) => {
                setSubjectPlans(data);
            })
            .catch((error) => {
                console.error('Error fetching subject plans:', error);
            });
    }, [selectedSubject, schoolYear]); // Re-fetch when selectedSubject or schoolYear changes

    const handleYearChange = (event: SelectChangeEvent<number>) => {
        const selectedYear = Number(event.target.value);
        setSchoolYear(selectedYear);
        localStorage.setItem('selectedSchoolYear', selectedYear.toString()); // Save the selected year to localStorage
    };

    const handleSubjectChange = (event: SelectChangeEvent<string>) => {
        const selectedSubjectId = event.target.value;
        setSelectedSubject(selectedSubjectId);
        localStorage.setItem('selectedSubjectId', selectedSubjectId); // Save the selected subject to localStorage
    };

    const years = [2024, 2025, 2026, 2027, 2028]; // Explicitly define the years

    return (
        <Box sx={{ px: 4, mt: 4 }}>
            <Typography variant="h3" my={5} textAlign="center">
                Plány předmětu
            </Typography>

            {/* Filters */}
            <Box sx={{ display: 'flex', justifyContent: 'center', gap: 2, mb: 4 }}>
                {/* Subject Filter */}
                <Select
                    value={selectedSubject}
                    onChange={handleSubjectChange}
                    displayEmpty
                    sx={{ minWidth: 200 }}
                >
                    {subjects.map((subject) => (
                        <MenuItem key={subject.id} value={subject.id}>
                            {subject.name}
                        </MenuItem>
                    ))}
                </Select>

                {/* Year Filter */}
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

            {/* Subject Plans */}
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