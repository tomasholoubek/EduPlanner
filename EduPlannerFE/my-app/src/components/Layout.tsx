import React from "react";
import { AppBar, Toolbar, Typography, Box, Container } from "@mui/material";

import { ReactNode } from "react";
import ButtonAppBar from "./AppBar";

const Layout = ({ children }: { children: ReactNode }) => {
  return (
<Box display="flex" flexDirection="column" minHeight="100vh" bgcolor="lightgreen">
      {/* Horní AppBar */}
      <ButtonAppBar />

      {/* Hlavní obsah */}
      <Box component="main" flexGrow={1} bgcolor="lightblue" sx={{ mx: { lg: 10 } }}>
         {children}
      </Box>

      {/* Footer */}
      <Box component="footer" py={1} textAlign="center" bgcolor="darkgray">
        <Typography variant="body2">&copy; 2025 EduPlanner - Bakalářská práce</Typography>
      </Box>
    </Box>
  );
};

export default Layout;
