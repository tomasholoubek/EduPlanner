import React from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Home from './pages/Home';
import About from './pages/About';
import Subjects from './pages/Subjects';
import SubjectPlans from './pages/SubjectPlans';
import Layout from './components/Layout';

function App() {
  return (
    <BrowserRouter>
      <Layout>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/about" element={<About />} />
          <Route path="/subjects" element={<Subjects />} />
          <Route path="/subjects/:subjectId/plans" element={<SubjectPlans />} />
        </Routes>
      </Layout>
    </BrowserRouter>
  );
}

export default App;