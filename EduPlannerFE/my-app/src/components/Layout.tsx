import React from "react";
import { AppBar, Toolbar, Typography, Box, Container } from "@mui/material";

import { ReactNode } from "react";
import ButtonAppBar from "./AppBar";

const Layout = ({ children }: { children: ReactNode }) => {
  return (
    <Box display="flex" flexDirection="column" minHeight="100vh">
      {/* Horní AppBar */}
      <ButtonAppBar />

      {/* Hlavní obsah */}
      <Box component="main" flexGrow={1}>
        <Container sx={{ mt: 2 }}>{children}</Container>
      </Box>

      {/* Spodní footer */}
      <Box component="footer" py={2} textAlign="center" bgcolor="grey.200">
        <Typography variant="body2">&copy; 2024 My App</Typography>
      </Box>
    </Box>
  );
};

export default Layout;
