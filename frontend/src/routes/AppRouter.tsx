import { BrowserRouter, Navigate, Outlet, Route, Routes } from "react-router-dom"
import { AuthProvider, getDefaultRouteForRole, useAuth } from "@/hooks/useAuth"
import { AppLayout } from "@/layouts/AppLayout"
import { PublicLayout } from "@/layouts/PublicLayout"
import { AdminPage } from "@/pages/AdminPage"
import { AuditLogsPage } from "@/pages/AuditLogsPage"
import { DashboardPage } from "@/pages/DashboardPage"
import { ExpensesPage } from "@/pages/ExpensesPage"
import { LandingPage } from "@/pages/LandingPage"
import { LoginPage } from "@/pages/LoginPage"
import { MaintenancePage } from "@/pages/MaintenancePage"
import { PaymentsPage } from "@/pages/PaymentsPage"
import { PricingPage } from "@/pages/PricingPage"
import { PropertiesPage } from "@/pages/PropertiesPage"
import { RegisterPage } from "@/pages/RegisterPage"
import { RentPage } from "@/pages/RentPage"
import { ReportsPage } from "@/pages/ReportsPage"
import { ResidentComplaintsPage } from "@/pages/ResidentComplaintsPage"
import { ResidentDashboardPage } from "@/pages/ResidentDashboardPage"
import { ResidentDetailPage } from "@/pages/ResidentDetailPage"
import { ResidentRentPage } from "@/pages/ResidentRentPage"
import { ResidentsPage } from "@/pages/ResidentsPage"
import { RoomsPage } from "@/pages/RoomsPage"
import { SettingsPage } from "@/pages/SettingsPage"
import { StaffPage } from "@/pages/StaffPage"

function RequireAuth({ allowedRoles }: { allowedRoles: string[] }) {
  const { user, loading } = useAuth()

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-[#F8FAFC] text-sm text-slate-600">
        Loading your workspace...
      </div>
    )
  }

  if (!user) {
    return <Navigate to="/login" replace />
  }

  if (!allowedRoles.includes(user.role)) {
    return <Navigate to={getDefaultRouteForRole(user.role)} replace />
  }

  return <Outlet />
}

export function AppRouter() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          {/* Public Routes */}
          <Route element={<PublicLayout />}>
            <Route path="/" element={<LandingPage />} />
            <Route path="/pricing" element={<PricingPage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
          </Route>

          {/* Owner & Manager Routes */}
          <Route element={<RequireAuth allowedRoles={["OWNER", "MANAGER"]} />}>
            <Route element={<AppLayout variant="owner" />}>
              <Route path="/dashboard" element={<DashboardPage />} />
              <Route path="/properties" element={<PropertiesPage />} />
              <Route path="/rooms" element={<RoomsPage />} />
              <Route path="/residents" element={<ResidentsPage />} />
              <Route path="/residents/:id" element={<ResidentDetailPage />} />
              <Route path="/rent" element={<RentPage />} />
              <Route path="/payments" element={<PaymentsPage />} />
              <Route path="/expenses" element={<ExpensesPage />} />
              <Route path="/maintenance" element={<MaintenancePage />} />
            </Route>
          </Route>

          {/* Owner-Only Routes */}
          <Route element={<RequireAuth allowedRoles={["OWNER"]} />}>
            <Route element={<AppLayout variant="owner" />}>
              <Route path="/reports" element={<ReportsPage />} />
              <Route path="/audit-logs" element={<AuditLogsPage />} />
              <Route path="/staff" element={<StaffPage />} />
              <Route path="/settings" element={<SettingsPage />} />
            </Route>
          </Route>

          {/* Resident Portal Routes */}
          <Route element={<RequireAuth allowedRoles={["RESIDENT"]} />}>
            <Route element={<AppLayout variant="resident" />}>
              <Route
                path="/resident/dashboard"
                element={<ResidentDashboardPage />}
              />
              <Route path="/resident/rent" element={<ResidentRentPage />} />
              <Route
                path="/resident/complaints"
                element={<ResidentComplaintsPage />}
              />
            </Route>
          </Route>

          {/* Super Admin Route */}
          <Route element={<RequireAuth allowedRoles={["SUPER_ADMIN"]} />}>
            <Route element={<AppLayout variant="admin" />}>
              <Route path="/admin" element={<AdminPage />} />
            </Route>
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  )
}
