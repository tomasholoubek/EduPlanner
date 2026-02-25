import React, { createContext, useContext, useState, useEffect, useCallback, ReactNode } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions,
  Button,
} from '@mui/material';
import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline';
import { errorEventBus } from '../utils/errorEventBus';
import { t } from '../utils/translations';

interface ErrorDialogContextType {
  showError: (message: string) => void;
}

const ErrorDialogContext = createContext<ErrorDialogContextType | undefined>(undefined);

export const useErrorDialog = () => {
  const context = useContext(ErrorDialogContext);
  if (!context) {
    throw new Error('useErrorDialog must be used within ErrorDialogProvider');
  }
  return context;
};

interface ErrorDialogProviderProps {
  children: ReactNode;
}

export const ErrorDialogProvider: React.FC<ErrorDialogProviderProps> = ({ children }) => {
  const [open, setOpen] = useState(false);
  const [message, setMessage] = useState('');

  const showError = useCallback((msg: string) => {
    setMessage(msg);
    setOpen(true);
  }, []);

  const handleClose = () => {
    setOpen(false);
  };

  useEffect(() => {
    const unsubscribe = errorEventBus.subscribe(showError);
    return unsubscribe;
  }, [showError]);

  return (
    <ErrorDialogContext.Provider value={{ showError }}>
      {children}
      <Dialog
        open={open}
        onClose={handleClose}
        maxWidth="sm"
        fullWidth
      >
        <DialogTitle sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
          <ErrorOutlineIcon color="error" />
          {t('common.labels.error')}
        </DialogTitle>
        <DialogContent>
          <DialogContentText>{message}</DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleClose} variant="contained" autoFocus>
            {t('common.actions.close')}
          </Button>
        </DialogActions>
      </Dialog>
    </ErrorDialogContext.Provider>
  );
};
