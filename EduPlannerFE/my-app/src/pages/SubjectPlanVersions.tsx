import React, { useEffect, useState } from 'react';
import { Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Paper, Typography, Button, IconButton } from '@mui/material';
import EditIcon from '@mui/icons-material/Edit'; // Import Edit icon
import { SubjectPlanVersionDto } from '../api/models/SubjectPlanVersionDto';
import { SubjectPlanVersionControllerApi } from '../api/apis/SubjectPlanVersionControllerApi';
import { useParams } from 'react-router-dom';

const SubjectPlanVersions: React.FC = () => {
    const { subjectPlanId } = useParams<{ subjectPlanId: string }>(); // Get subjectPlanId from the URL
    const [subjectPlanVersionDtos, setSubjectPlanVersionDtos] = useState<SubjectPlanVersionDto[]>([]);

    useEffect(() => {
        if (!subjectPlanId) return;

        const subjectPlanVersionApi = new SubjectPlanVersionControllerApi();

        // Fetch versions of the subject plan
        subjectPlanVersionApi.getAllSubjectPlanVersionsBySubjectPlanId({ subjectPlanId })
            .then((data) => {
                setSubjectPlanVersionDtos(data);
            })
            .catch((error) => {
                console.error('Error fetching subject plan versions:', error);
            });
    }, [subjectPlanId]); // Re-fetch if subjectPlanId changes

    const handleEdit = (id: string) => {
        console.log(`Edit version with ID: ${id}`);
        // Add your edit logic here (e.g., navigate to an edit page or open a modal)
    };

    const handleCreate = () => {
        console.log('Create a new version');
        // Add your logic here to create a new version (e.g., open a modal or navigate to a form)
    };

    return (
        <div>
            <Typography variant="h4" my={5} textAlign="center">
                Výukové plány pro předmět
            </Typography>

            {subjectPlanVersionDtos.length === 0 ? (
                // Show a message and a button to create a new version if the list is empty
                <div style={{ textAlign: 'center', marginTop: '20px' }}>
                    <Typography variant="h6" gutterBottom>
                        Žádné verze nejsou k dispozici.
                    </Typography>
                    <Button variant="contained" color="primary" onClick={handleCreate}>
                        Vytvořit novou verzi
                    </Button>
                </div>
            ) : (
                // Show the table if there are versions
                <TableContainer component={Paper} sx={{ boxShadow: 5, borderRadius: 2, backgroundColor: 'white' }}>
                    <Table>
                        <TableHead>
                            <TableRow sx={{ backgroundColor: 'gray' }}>
                                <TableCell align="center" sx={{ width: '5%' }}><strong>Datum</strong></TableCell>
                                <TableCell align="center" sx={{ width: '10%' }}><strong>Uživatel</strong></TableCell>
                                <TableCell align="center" sx={{ width: '50%' }}><strong>Poznámka</strong></TableCell>
                                <TableCell align="center" sx={{ width: '10%' }}><strong>Stav</strong></TableCell>
                                <TableCell align="center" sx={{ width: '10%' }}><strong>Schváleno</strong></TableCell>
                                <TableCell align="center" sx={{ width: '5%' }}><strong>Akce</strong></TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {subjectPlanVersionDtos.map((dto) => (
                                <TableRow key={dto.id} hover sx={{ '&:hover': { backgroundColor: '#f9f9f9' } }}>
                                    <TableCell align="center">{dto.createdAt ? new Date(dto.createdAt).toLocaleDateString() : 'null'}</TableCell>
                                    <TableCell align="center">{dto.createdBy ?? 'null'}</TableCell>
                                    <TableCell align="center">{dto.label || 'Bez poznámky'}</TableCell>
                                    <TableCell align="center">{dto.status}</TableCell>
                                    <TableCell align="center">{dto.approved ? 'Ano' : 'Ne'}</TableCell>
                                    <TableCell align="center">
                                        {!dto.approved && ( // Render Edit button only if approved is false
                                            <IconButton color="primary" onClick={() => handleEdit(dto.id ?? '')}>
                                                <EditIcon />
                                            </IconButton>
                                        )}
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </TableContainer>
            )}
        </div>
    );
};

export default SubjectPlanVersions;