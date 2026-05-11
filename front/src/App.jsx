import { BrowserRouter, Routes, Route } from 'react-router-dom'
import { GoogleOAuthProvider } from '@react-oauth/google'
import { AuthProvider } from './context/AuthContext'
import RequireRole from './components/route/RequireRole'
import AuthPage from './pages/AuthPage'
import UserPage from './pages/UserPage'
import AdminPage from './pages/AdminPage'
import TaxesPage from './pages/TaxesPage'
import AnalyticsPage from './pages/AnalyticsPage'
import ExpenseCategoriesPage from './pages/ExpenseCategoriesPage'
import CounterpartiesPage from './pages/CounterpartiesPage'
import SettingsPage from './pages/SettingsPage'
import EditCompanyPage from './pages/EditCompanyPage'
import EditUnifiedTaxPage from './pages/EditUnifiedTaxPage'
import EditIncomeTaxPage from './pages/EditIncomeTaxPage'

const googleClientId = import.meta.env.VITE_GOOGLE_CLIENT_ID || ''

function App() {
  const tree = (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<AuthPage />} />
          <Route path="/user" element={
            <RequireRole allow={["User"]}>
              <UserPage />
            </RequireRole>
          } />
          <Route path="/user/taxes" element={
            <RequireRole allow={["User"]}>
              <TaxesPage />
            </RequireRole>
          } />
          <Route path="/user/taxes/edit-company" element={
            <RequireRole allow={["User"]}>
              <EditCompanyPage />
            </RequireRole>
          } />
          <Route path="/user/analytics" element={
            <RequireRole allow={["User"]}>
              <AnalyticsPage />
            </RequireRole>
          } />
          <Route path="/user/categories" element={
            <RequireRole allow={["User"]}>
              <ExpenseCategoriesPage />
            </RequireRole>
          } />
          <Route path="/user/counterparties" element={
            <RequireRole allow={["User"]}>
              <CounterpartiesPage />
            </RequireRole>
          } />
          <Route path="/user/settings" element={
            <RequireRole allow={["User"]}>
              <SettingsPage />
            </RequireRole>
          } />
          <Route path="/admin" element={
            <RequireRole allow={["Admin"]}>
              <AdminPage />
            </RequireRole>
          } />
          <Route path="/admin/edit-unified-tax" element={
            <RequireRole allow={["Admin"]}>
              <EditUnifiedTaxPage />
            </RequireRole>
          } />
          <Route path="/admin/edit-income-tax" element={
            <RequireRole allow={["Admin"]}>
              <EditIncomeTaxPage />
            </RequireRole>
          } />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )

  if (googleClientId) {
    return <GoogleOAuthProvider clientId={googleClientId}>{tree}</GoogleOAuthProvider>
  }
  return tree
}

export default App
