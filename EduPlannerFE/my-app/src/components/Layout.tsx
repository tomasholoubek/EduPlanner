import React from 'react';
import { Box, CssBaseline, Grid, Container, Typography } from '@mui/material';
import MyAppBar from './MyAppBar';

interface LayoutProps {
  children: React.ReactNode;
}

const Layout: React.FC<LayoutProps> = ({ children }) => {
  return (
    <Box sx={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <CssBaseline />
      
      {/* AppBar */}
      <MyAppBar />

      {/* Main Content */}
      <Container sx={{ flexGrow: 1, mt: 10 }}>
            {children}
      </Container>

      {/* Footer */}
      <Box component="footer" sx={{ py: 2, textAlign: 'center', backgroundColor: '#aaaaaa' }}>
        <Typography variant="body1">
          © 2025 EduPlanner. Všechna práva vyhrazena.
        </Typography>
      </Box>
    </Box>
  );
};

export default Layout;
