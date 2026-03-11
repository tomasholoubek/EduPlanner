import React, { useEffect, useState } from 'react';
import {
  Box,
  Button,
  Checkbox,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Divider,
  FormControl,
  FormControlLabel,
  InputLabel,
  MenuItem,
  Select,
  TextField,
  Typography,
} from '@mui/material';
import { ExportControllerApi } from '../api/apis';
import { ExportSettingsDto } from '../api/models';
import { getApiConfig, getApiConfigSilent } from '../api/apiConfig';
import { t } from '../utils';

interface ExportConfigDialogProps {
  open: boolean;
  onClose: () => void;
}

const DEFAULT_SETTINGS: ExportSettingsDto = {
  includeTitlePage: true,
  includeTableOfContents: true,
  includePageNumbers: true,
  pageOrientation: 'LANDSCAPE',
  titlePageSettings: {
    title: '',
    subtitle: '',
    author: '',
    school: '',
    schoolYear: '',
    additionalInfo: '',
  },
};

const ExportConfigDialog: React.FC<ExportConfigDialogProps> = ({ open, onClose }) => {
  const [settings, setSettings] = useState<ExportSettingsDto>(DEFAULT_SETTINGS);
  const [exists, setExists] = useState(false);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!open) return;
    setLoading(true);
    const api = new ExportControllerApi(getApiConfigSilent());
    api.getExportConfig()
      .then(config => {
        setSettings(config);
        setExists(true);
      })
      .catch(() => {
        // 404 — config doesn't exist yet
        setSettings(DEFAULT_SETTINGS);
        setExists(false);
      })
      .finally(() => setLoading(false));
  }, [open]);

  const handleSave = async () => {
    try {
      setSaving(true);
      const api = new ExportControllerApi(getApiConfig());
      if (exists) {
        await api.updateExportConfig({ exportSettingsDto: settings });
      } else {
        await api.createExportConfig({ exportSettingsDto: settings });
        setExists(true);
      }
      onClose();
    } catch (err) {
      console.error('Failed to save export config:', err);
    } finally {
      setSaving(false);
    }
  };

  const setField = (field: keyof ExportSettingsDto, value: unknown) =>
    setSettings(prev => ({ ...prev, [field]: value }));

  const setTitleField = (field: string, value: string) =>
    setSettings(prev => ({
      ...prev,
      titlePageSettings: { ...prev.titlePageSettings, [field]: value },
    }));

  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth>
      <DialogTitle>
        {exists ? t('exportConfig.titleEdit') : t('exportConfig.titleCreate')}
      </DialogTitle>
      <DialogContent>
        {loading ? (
          <Typography color="text.secondary" sx={{ py: 2 }}>{t('exportConfig.loading')}</Typography>
        ) : (
          <Box sx={{ display: 'flex', flexDirection: 'column', gap: 2, pt: 1 }}>

            {/* Document options */}
            <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0 }}>
              <FormControlLabel
                control={
                  <Checkbox
                    checked={settings.includeTitlePage ?? true}
                    onChange={e => setField('includeTitlePage', e.target.checked)}
                  />
                }
                label={t('exportConfig.includeTitlePage')}
              />
              <FormControlLabel
                control={
                  <Checkbox
                    checked={settings.includeTableOfContents ?? true}
                    onChange={e => setField('includeTableOfContents', e.target.checked)}
                  />
                }
                label={t('exportConfig.includeTableOfContents')}
              />
              <FormControlLabel
                control={
                  <Checkbox
                    checked={settings.includePageNumbers ?? true}
                    onChange={e => setField('includePageNumbers', e.target.checked)}
                  />
                }
                label={t('exportConfig.includePageNumbers')}
              />
            </Box>

            <FormControl size="small" sx={{ maxWidth: 200 }}>
              <InputLabel>{t('exportConfig.pageOrientation')}</InputLabel>
              <Select
                value={settings.pageOrientation ?? 'LANDSCAPE'}
                label={t('exportConfig.pageOrientation')}
                onChange={e => setField('pageOrientation', e.target.value)}
              >
                <MenuItem value="LANDSCAPE">{t('exportConfig.orientationLandscape')}</MenuItem>
                <MenuItem value="PORTRAIT">{t('exportConfig.orientationPortrait')}</MenuItem>
              </Select>
            </FormControl>

            {/* Title page fields — only shown when includeTitlePage is checked */}
            {settings.includeTitlePage && (
              <>
                <Divider />
                <Typography variant="subtitle2" color="text.secondary">
                  {t('exportConfig.titlePageSection')}
                </Typography>
                <TextField
                  label={t('exportConfig.fieldTitle')}
                  size="small"
                  value={settings.titlePageSettings?.title ?? ''}
                  onChange={e => setTitleField('title', e.target.value)}
                />
                <TextField
                  label={t('exportConfig.fieldSubtitle')}
                  size="small"
                  value={settings.titlePageSettings?.subtitle ?? ''}
                  onChange={e => setTitleField('subtitle', e.target.value)}
                />
                <TextField
                  label={t('exportConfig.fieldAuthor')}
                  size="small"
                  value={settings.titlePageSettings?.author ?? ''}
                  onChange={e => setTitleField('author', e.target.value)}
                />
                <TextField
                  label={t('exportConfig.fieldSchool')}
                  size="small"
                  value={settings.titlePageSettings?.school ?? ''}
                  onChange={e => setTitleField('school', e.target.value)}
                />
                <TextField
                  label={t('exportConfig.fieldSchoolYear')}
                  size="small"
                  value={settings.titlePageSettings?.schoolYear ?? ''}
                  onChange={e => setTitleField('schoolYear', e.target.value)}
                />
                <TextField
                  label={t('exportConfig.fieldAdditionalInfo')}
                  size="small"
                  multiline
                  rows={2}
                  value={settings.titlePageSettings?.additionalInfo ?? ''}
                  onChange={e => setTitleField('additionalInfo', e.target.value)}
                />
              </>
            )}
          </Box>
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={onClose} sx={{ textTransform: 'none' }}>{t('common.actions.cancel')}</Button>
        <Button
          variant="contained"
          onClick={handleSave}
          disabled={saving || loading}
          sx={{ textTransform: 'none' }}
        >
          {exists ? t('exportConfig.saveUpdate') : t('exportConfig.saveCreate')}
        </Button>
      </DialogActions>
    </Dialog>
  );
};

export default ExportConfigDialog;
