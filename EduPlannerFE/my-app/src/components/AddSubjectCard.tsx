import React from 'react';
import Paper from '@mui/material/Paper';
import AddIcon from '@mui/icons-material/Add';
import { useNavigate } from 'react-router-dom';

const AddSubjectCard: React.FC = () => {
    const navigate = useNavigate();

    const handleAddClick = () => {
        navigate('/subjects/new'); // Navigace na stránku pro přidání předmětu
    };

    return (
        <Paper
            elevation={8}
            sx={{
                p: 5,
                display: 'flex',
                justifyContent: 'center',
                alignItems: 'center',
                borderRadius: 5,
                cursor: 'pointer',
                transition: 'transform 0.2s ease, box-shadow 0.2s ease',
                '&:hover': {
                    transform: 'scale(1.03)',
                    boxShadow: 10,
                },
            }}
            onClick={handleAddClick}
        >
            <AddIcon sx={{ fontSize: 45, color: 'grey.700' }} />
        </Paper>
    );
};

export default AddSubjectCard;
