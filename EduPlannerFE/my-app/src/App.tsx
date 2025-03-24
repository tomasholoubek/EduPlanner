import React from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import Home from './pages/Home';
import About from './pages/About';
import Subjects from './pages/Subjects';
import SubjectPlans from './pages/SubjectPlans';
import SubjectPlanVersions from './pages/SubjectPlanVersions';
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
          <Route path="/subject-plan/:subjectPlanId/versions" element={<SubjectPlanVersions/>} />
          <Route path="*" element={<div>404 Not Found</div>} />
        </Routes>
      </Layout>
    </BrowserRouter>
  );
}

export default App;