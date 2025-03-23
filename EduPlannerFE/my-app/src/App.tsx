import React from 'react';
import './App.css';
import Layout from './components/Layout';
import Grid from '@mui/material/Grid';
import SubjectCard from './components/SubjectCard';

const subject = {
  name: 'Math',
  description: 'Math is the study of numbers, quantities, and shapes.',
};

function App() {
  return (
    <Layout>
      <Grid container spacing={5}>
        <SubjectCard subject={subject} />
        <SubjectCard subject={subject} />
        <SubjectCard subject={subject} />
        <SubjectCard subject={subject} />
        <SubjectCard subject={subject} />
        <SubjectCard subject={subject} />
        <SubjectCard subject={subject} />
        <SubjectCard subject={subject} />
      </Grid>
    </Layout>
  );
}

export default App;
