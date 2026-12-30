import { lazy, Suspense } from 'react'
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { ProfileProvider } from './context/ProfileContext'
import { WorkspaceProvider } from './context/WorkspaceContext'
import Landing from './pages/Landing'
import Login from './pages/Login'
import Signup from './pages/Signup'
import OAuthCallback from './pages/OAuthCallback'
import ForgotPassword from './pages/ForgotPassword'
import ResetPassword from './pages/ResetPassword'

// Public sign-in does not need charts or the private workspace pages.
const ChangePassword = lazy(() => import('./pages/ChangePassword'))
const Dashboard = lazy(() => import('./pages/Dashboard'))
const Profile = lazy(() => import('./pages/Profile'))
const Workspaces = lazy(() => import('./pages/Workspaces'))
const Companies = lazy(() => import('./pages/Companies'))
const Applications = lazy(() => import('./pages/Applications'))
const Contacts = lazy(() => import('./pages/Contacts'))
const FollowUps = lazy(() => import('./pages/FollowUps'))
const Referrals = lazy(() => import('./pages/Referrals'))
const ActionItems = lazy(() => import('./pages/ActionItems'))
const Timeline = lazy(() => import('./pages/Timeline'))
const Deadlines = lazy(() => import('./pages/Deadlines'))
const FollowUpRules = lazy(() => import('./pages/FollowUpRules'))
const Today = lazy(() => import('./pages/Today'))
const Goals = lazy(() => import('./pages/Goals'))
const ResumeLibrary = lazy(() => import('./pages/ResumeLibrary'))
const CoverLetterLibrary = lazy(() => import('./pages/CoverLetterLibrary'))
const Opportunities = lazy(() => import('./pages/Opportunities'))
const AdminDashboard = lazy(() => import('./pages/AdminDashboard'))
const Activity = lazy(() => import('./pages/Activity'))

function SignedInPage({ children }) {
  return (
    <ProfileProvider>
      <Suspense fallback={<p role="status" className="p-8 text-center text-white/70">Loading page…</p>}>
        {children}
      </Suspense>
    </ProfileProvider>
  )
}

function PrivateRoute({ children }) {
  const token = localStorage.getItem('token')
  return token ? <SignedInPage>{children}</SignedInPage> : <Navigate to="/login" replace />
}

function AdminRoute({ children }) {
  const token = localStorage.getItem('token')
  if (!token) return <Navigate to="/login" replace />
  return localStorage.getItem('role') === 'ADMIN' ? <SignedInPage>{children}</SignedInPage> : <Navigate to="/dashboard" replace />
}

function RootRoute() {
  const token = localStorage.getItem('token')
  return token ? <Navigate to="/dashboard" replace /> : <Landing />
}

export default function App() {
  return (
    <BrowserRouter>
      <WorkspaceProvider>
      <Routes>
        <Route path="/" element={<RootRoute />} />
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/oauth-callback" element={<OAuthCallback />} />
        <Route path="/forgot-password" element={<ForgotPassword />} />
        <Route path="/reset-password" element={<ResetPassword />} />
        <Route
          path="/today"
          element={
            <PrivateRoute>
              <Today />
            </PrivateRoute>
          }
        />
        <Route
          path="/dashboard"
          element={
            <PrivateRoute>
              <Dashboard />
            </PrivateRoute>
          }
        />
        <Route
          path="/profile"
          element={
            <PrivateRoute>
              <Profile />
            </PrivateRoute>
          }
        />
        <Route
          path="/workspaces"
          element={
            <PrivateRoute>
              <Workspaces />
            </PrivateRoute>
          }
        />
        <Route
          path="/companies"
          element={
            <PrivateRoute>
              <Companies />
            </PrivateRoute>
          }
        />
        <Route
          path="/applications"
          element={
            <PrivateRoute>
              <Applications />
            </PrivateRoute>
          }
        />
        <Route
          path="/opportunities"
          element={
            <PrivateRoute>
              <Opportunities />
            </PrivateRoute>
          }
        />
        <Route
          path="/contacts"
          element={
            <PrivateRoute>
              <Contacts />
            </PrivateRoute>
          }
        />
        <Route
          path="/follow-ups"
          element={
            <PrivateRoute>
              <FollowUps />
            </PrivateRoute>
          }
        />
        <Route
          path="/referrals"
          element={
            <PrivateRoute>
              <Referrals />
            </PrivateRoute>
          }
        />
        <Route
          path="/action-items"
          element={
            <PrivateRoute>
              <ActionItems />
            </PrivateRoute>
          }
        />
        <Route
          path="/timeline"
          element={
            <PrivateRoute>
              <Timeline />
            </PrivateRoute>
          }
        />
        <Route
          path="/deadlines"
          element={
            <PrivateRoute>
              <Deadlines />
            </PrivateRoute>
          }
        />
        <Route
          path="/follow-up-rules"
          element={
            <PrivateRoute>
              <FollowUpRules />
            </PrivateRoute>
          }
        />
        <Route
          path="/goals"
          element={
            <PrivateRoute>
              <Goals />
            </PrivateRoute>
          }
        />
        <Route
          path="/resumes"
          element={
            <PrivateRoute>
              <ResumeLibrary />
            </PrivateRoute>
          }
        />
        <Route
          path="/cover-letters"
          element={
            <PrivateRoute>
              <CoverLetterLibrary />
            </PrivateRoute>
          }
        />
        <Route
          path="/change-password"
          element={
            <PrivateRoute>
              <ChangePassword />
            </PrivateRoute>
          }
        />
        <Route
          path="/admin"
          element={
            <AdminRoute>
              <AdminDashboard />
            </AdminRoute>
          }
        />
        <Route
          path="/activity"
          element={
            <PrivateRoute>
              <Activity />
            </PrivateRoute>
          }
        />
      </Routes>
      </WorkspaceProvider>
    </BrowserRouter>
  )
}
