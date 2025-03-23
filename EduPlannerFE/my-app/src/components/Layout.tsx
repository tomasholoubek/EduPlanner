import React from 'react';
import { Box, CssBaseline, Grid, Container, Typography } from '@mui/material';
import MyAppBar from './MyAppBar';

interface LayoutProps {
  children: React.ReactNode;
}

const Layout: React.FC<LayoutProps> = ({ children }) => {
  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', height: '100vh', bgcolor: 'background.default' }}>
      
      {/* AppBar */}
      <MyAppBar />

      {/* Main Content */}
      <Container sx={{height: '100%', mt: 10, bgcolor: 'primary.main'}}>
            {children}
      </Container>

      {/* Footer */}
      <Box component="footer" sx={{ py: 2, textAlign: 'center', backgroundColor: 'secondary.main' }}>
        <Typography variant="body2">
          © 2025 EduPlanner. Všechna práva vyhrazena.
        </Typography>
      </Box>
    </Box>
  );
};

export default Layout;
