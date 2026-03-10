import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import Subjects from './pages/Subjects';
import Approval from './pages/Approval';
import Users from './pages/Users';
import Teachers from './pages/Teachers';
import Curriculum from './pages/Curriculum';
import SubjectPlans from './pages/SubjectPlans';
import SubjectPlanVersions from './pages/SubjectPlanVersions';
import Profile from './pages/Profile';
import Login from './pages/Login';
import Layout from './components/Layout';
import ProtectedRoute from './components/ProtectedRoute';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Public routes */}
        <Route path="/login" element={<Login />} />

        {/* Protected routes with layout */}
        <Route
          path="/"
          element={
            <ProtectedRoute>
              <Layout>
                <Dashboard />
              </Layout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/subjects"
          element={
            <ProtectedRoute>
              <Layout>
                <Subjects />
              </Layout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/subjects/:subjectId/plans"
          element={
            <ProtectedRoute>
              <Layout>
                <SubjectPlans />
              </Layout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/plans"
          element={
            <ProtectedRoute>
              <Layout>
                <SubjectPlans />
              </Layout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/subject-plan/:subjectPlanId/versions"
          element={
            <ProtectedRoute>
              <Layout>
                <SubjectPlanVersions />
              </Layout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/approval"
          element={
            <ProtectedRoute allowedRoles={['HEADMASTER', 'ADMIN']}>
              <Layout>
                <Approval />
              </Layout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/teachers"
          element={
            <ProtectedRoute allowedRoles={['HEADMASTER', 'ADMIN']}>
              <Layout>
                <Teachers />
              </Layout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/curriculum"
          element={
            <ProtectedRoute allowedRoles={['HEADMASTER', 'ADMIN']}>
              <Layout>
                <Curriculum />
              </Layout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/users"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <Layout>
                <Users />
              </Layout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/profile"
          element={
            <ProtectedRoute>
              <Layout>
                <Profile />
              </Layout>
            </ProtectedRoute>
          }
        />

        {/* Fallback route */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;