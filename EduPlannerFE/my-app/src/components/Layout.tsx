import React from "react";
import { Box, Typography } from "@mui/material";
import { ReactNode } from "react";
import Sidebar from "./Sidebar";
import { t } from "../utils";

const DRAWER_WIDTH = 260;

const Layout = ({ children }: { children: ReactNode }) => {
  return (
    <Box sx={{ display: 'flex', minHeight: '100vh', bgcolor: 'background.default' }}>
      {/* Sidebar */}
      <Sidebar />

      {/* Main Content */}
      <Box
        component="main"
        sx={{
          flexGrow: 1,
          width: `calc(100% - ${DRAWER_WIDTH}px)`,
          minHeight: '100vh',
          display: 'flex',
          flexDirection: 'column',
        }}
      >
        {/* Content Area */}
        <Box sx={{ flexGrow: 1, p: 4 }}>
          {children}
        </Box>

        {/* Footer */}
        <Box
          component="footer"
          sx={{
            py: 2,
            textAlign: 'center',
            bgcolor: 'background.paper',
            borderTop: '1px solid',
            borderColor: 'divider',
          }}
        >
          <Typography variant="body2" color="text.secondary">
            &copy; {t('layout.footer')}
          </Typography>
        </Box>
      </Box>
    </Box>
  );
};

export default Layout;
