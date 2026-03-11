import React from 'react';
import {
  Box,
  Button,
  CircularProgress,
  Dialog,
  DialogContent,
  DialogTitle,
  IconButton,
  Typography,
} from '@mui/material';
import {Close as CloseIcon, Download as DownloadIcon,} from '@mui/icons-material';
import { t } from '../utils';

interface PdfPreviewDialogProps {
  open: boolean;
  url: string | null;
  onClose: () => void;
  loading: boolean;
  error: string | null;
  title?: string;
}

const PdfPreviewDialog: React.FC<PdfPreviewDialogProps> = ({
                                                             open,
                                                             url,
                                                             onClose,
                                                             loading,
                                                             error,
                                                             title,
                                                           }) => {
  const handleDownload = () => {
    if (url) {
      const link = document.createElement('a');
      link.href = url;
      link.download = 'plan.pdf';
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    }
  };

  return (
      <Dialog
          open={open}
          onClose={onClose}
          fullWidth
          maxWidth="lg"
          PaperProps={{
            sx: {height: '90vh', borderRadius: 2}
          }}
      >
        <DialogTitle sx={{
          m: 0,
          p: 2,
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          borderBottom: 1,
          borderColor: 'divider'
        }}>
          <Typography variant="h6" sx={{fontWeight: 600}}>{title ?? t('pdfPreview.title')}</Typography>
          <Box sx={{display: 'flex', gap: 1}}>
            {url && (
                <Button
                    startIcon={<DownloadIcon/>}
                    onClick={handleDownload}
                    size="small"
                    variant="outlined"
                    sx={{textTransform: 'none'}}
                >
                  {t('common.actions.download')}
                </Button>
            )}
            <IconButton onClick={onClose} size="small">
              <CloseIcon/>
            </IconButton>
          </Box>
        </DialogTitle>
        <DialogContent sx={{p: 0, position: 'relative', bgcolor: 'grey.100', overflow: 'hidden'}}>
          {loading && (
              <Box sx={{
                position: 'absolute',
                top: 0,
                left: 0,
                right: 0,
                bottom: 0,
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                justifyContent: 'center',
                bgcolor: 'rgba(255, 255, 255, 0.7)',
                zIndex: 1
              }}>
                <CircularProgress/>
                <Typography sx={{mt: 2}} variant="body2" color="text.secondary">
                  {t('pdfPreview.generating')}
                </Typography>
              </Box>
          )}
          {url ? (
              <iframe
                  src={`${url}#toolbar=0`}
                  title="PDF Preview"
                  width="100%"
                  height="100%"
                  style={{border: 'none'}}
              />
          ) : !loading && error ? (
              <Box sx={{
                p: 4,
                height: '100%',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                flexDirection: 'column',
                gap: 2
              }}>
                <Typography color="error" variant="h6">{t('pdfPreview.error')}</Typography>
                <Typography color="text.secondary">{error}</Typography>
                <Button onClick={onClose} variant="outlined">{t('common.actions.close')}</Button>
              </Box>
          ) : !url && !loading && (
              <Box sx={{p: 4, textAlign: 'center'}}>
                <Typography color="text.secondary">{t('pdfPreview.noPreview')}</Typography>
              </Box>
          )}
        </DialogContent>
      </Dialog>
  );
};

export default PdfPreviewDialog;
