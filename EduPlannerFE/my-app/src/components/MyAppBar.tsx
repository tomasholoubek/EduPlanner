import React, { useState } from 'react';
import { AppBar, Toolbar, IconButton, Typography, Drawer, Box, List, ListItemButton, ListItemText } from '@mui/material';
import MenuIcon from '@mui/icons-material/Menu';
import { Link } from 'react-router-dom';

const drawerWidth = 240;

const MyAppBar: React.FC = () => {
  const [open, setOpen] = useState(false);

  const toggleDrawer = () => {
    setOpen(!open);
  };

  return (
    <>
      {/* AppBar */}
      <AppBar position="fixed">
        <Toolbar>
          <IconButton edge="start" color="inherit" aria-label="menu" onClick={toggleDrawer}>
            <MenuIcon />
          </IconButton>
          <Typography variant="h3" sx={{ flexGrow: 1, textAlign: 'center' }}>
            EduPlanner
          </Typography>
        </Toolbar>
      </AppBar>

      {/* Drawer Menu */}
      <Drawer open={open} onClose={toggleDrawer} variant="temporary">
        <Box 
          sx={{
            width: drawerWidth, 
            p: 2, 
            display: 'flex', 
            flexDirection: 'column', 
            height: '100%' // Celková výška Draweru
          }}
        >
          {/* Nadpis (horizontálně vycentrovaný) */}
          <Typography variant="h4" sx={{ mb: 2, textAlign: 'center' }}>
            Menu
          </Typography>

          {/* Seznam odkazů (horizontálně vycentrovaný text v odkazu) */}
          <List>
            <ListItemButton component={Link} to="/" sx={{ justifyContent: 'center' }}>
              <ListItemText primary="Home" sx={{ textAlign: 'center' }} />
            </ListItemButton>
            <ListItemButton component={Link} to="/about" sx={{ justifyContent: 'center' }}>
              <ListItemText primary="About" sx={{ textAlign: 'center' }} />
            </ListItemButton>
            <ListItemButton component={Link} to="/subjects" sx={{ justifyContent: 'center' }}>
              <ListItemText primary="Subjects" sx={{ textAlign: 'center' }} />
            </ListItemButton>
          </List>
        </Box>
      </Drawer>
    </>
  );
};

export default MyAppBar;
