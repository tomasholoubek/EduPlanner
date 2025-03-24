import React, { useEffect, useState } from 'react';
import { Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Paper, Typography } from '@mui/material';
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

    return (
        <div>
            <Typography variant="h4" my={5} textAlign="center">
                Výukové plány pro předmět
            </Typography>
            <TableContainer component={Paper}>
                <Table>
                    <TableHead>
                        <TableRow>
                            <TableCell>Schváleno</TableCell>
                            <TableCell>Datum</TableCell>
                            <TableCell>Poznámka</TableCell>
                            <TableCell>Stav</TableCell>
                        </TableRow>
                    </TableHead>
                    <TableBody>
                        {subjectPlanVersionDtos.map((dto) => (
                            <TableRow key={dto.id}>
                                <TableCell>{dto.approved ? 'Ano' : 'Ne'}</TableCell>
                                <TableCell>{dto.createdAt ? new Date(dto.createdAt).toLocaleDateString() : 'null'}</TableCell>
                                <TableCell>{dto.label || 'Bez poznámky'}</TableCell>
                                <TableCell>{dto.status}</TableCell>
                            </TableRow>
                        ))}
                    </TableBody>
                </Table>
            </TableContainer>
        </div>
    );
};

export default SubjectPlanVersions;