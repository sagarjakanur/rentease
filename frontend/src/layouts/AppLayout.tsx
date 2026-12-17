import { useState } from "react"
import {
  BarChart3,
  BedDouble,
  Building,
  Building2,
  CreditCard,
  History,
  Home,
  IndianRupee,
  LogOut,
  Menu,
  Receipt,
  Settings,
  ShieldCheck,
  Users,
  UserCog,
  Wrench,
  X,
  type LucideIcon,
} from "lucide-react"
import { Link, NavLink, Outlet, useNavigate } from "react-router-dom"
import { NotificationBell } from "@/components/NotificationBell"
import { useAuth } from "@/hooks/useAuth"
import { cn } from "@/lib/utils"

interface NavItem {
  label: string
  to: string
  icon: LucideIcon
  ownerOnly?: boolean
}

const ownerPrimaryNav: NavItem[] = [
  { label: "Home", to: "/dashboard", icon: Home },
  { label: "Properties", to: "/properties", icon: Building },
  { label: "Rooms", to: "/rooms", icon: BedDouble },
  { label: "Residents", to: "/residents", icon: Users },
  { label: "Rent", to: "/rent", icon: IndianRupee },
  { label: "Payments", to: "/payments", icon: CreditCard },
  { label: "Expenses", to: "/expenses", icon: Receipt },
  { label: "Maintenance", to: "/maintenance", icon: Wrench },
  { label: "Reports", to: "/reports", icon: BarChart3, ownerOnly: true },
  { label: "Audit Logs", to: "/audit-logs", icon: History, ownerOnly: true },
  { label: "Staff", to: "/staff", icon: UserCog, ownerOnly: true },
  { label: "Settings", to: "/settings", icon: Settings, ownerOnly: true },
]

const ownerMobileBottomNav: NavItem[] = [
  { label: "Home", to: "/dashboard", icon: Home },
  { label: "Rooms", to: "/rooms", icon: BedDouble },
  { label: "Residents", to: "/residents", icon: Users },
  { label: "Rent", to: "/rent", icon: IndianRupee },
]

const ownerMobileMoreNav: NavItem[] = [
  { label: "Properties", to: "/properties", icon: Building },
  { label: "Payments", to: "/payments", icon: CreditCard },
  { label: "Expenses", to: "/expenses", icon: Receipt },
  { label: "Maintenance", to: "/maintenance", icon: Wrench },
  { label: "Reports", to: "/reports", icon: BarChart3, ownerOnly: true },
  { label: "Audit Logs", to: "/audit-logs", icon: History, ownerOnly: true },
  { label: "Staff", to: "/staff", icon: UserCog, ownerOnly: true },
  { label: "Settings", to: "/settings", icon: Settings, ownerOnly: true },
]

const residentNav: NavItem[] = [
  { label: "Home", to: "/resident/dashboard", icon: Home },
  { label: "My Rent", to: "/resident/rent", icon: IndianRupee },
  { label: "Complaints", to: "/resident/complaints", icon: Wrench },
]

const adminNav: NavItem[] = [
  { label: "Platform Admin", to: "/admin", icon: ShieldCheck },
]

interface AppLayoutProps {
  variant?: "owner" | "resident" | "admin"
}

export function AppLayout({ variant = "owner" }: AppLayoutProps) {
  const [moreOpen, setMoreOpen] = useState(false)
  const navigate = useNavigate()
  const { user, logout } = useAuth()

  function handleLogout() {
    logout()
    navigate("/login", { replace: true })
  }

  const isOwner = user?.role === "OWNER"
  const sidebarItems =
    variant === "resident"
      ? residentNav
      : variant === "admin"
        ? adminNav
        : ownerPrimaryNav.filter((item) => !item.ownerOnly || isOwner)

  const filteredMoreItems = ownerMobileMoreNav.filter(
    (item) => !item.ownerOnly || isOwner
  )

  const mobileItems =
    variant === "resident"
      ? residentNav
      : variant === "admin"
        ? adminNav
        : ownerMobileBottomNav

  return (
    <div className="min-h-screen bg-[#F8FAFC] flex">
      {/* Desktop Sidebar */}
      <aside className="hidden md:flex md:w-64 md:flex-col md:fixed md:inset-y-0 border-r border-slate-200 bg-white">
        <div className="flex items-center gap-2.5 px-5 py-5 border-b border-slate-100">
          <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-[#0D9488] text-white">
            <Building2 className="h-5 w-5" />
          </div>
          <div>
            <p className="text-base font-bold leading-none text-slate-900">
              RentEase
            </p>
            <p className="mt-1 text-xs text-slate-500">
              Property management made simple
            </p>
          </div>
        </div>

        <nav className="flex-1 overflow-y-auto px-3 py-4 space-y-1">
          {sidebarItems.map((item) => {
            const Icon = item.icon
            return (
              <NavLink
                key={item.to}
                to={item.to}
                className={({ isActive }) =>
                  cn(
                    "flex items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium transition-colors",
                    isActive
                      ? "bg-teal-50 text-[#0D9488]"
                      : "text-slate-700 hover:bg-slate-100"
                  )
                }
              >
                <Icon className="h-4 w-4 shrink-0" />
                <span>{item.label}</span>
              </NavLink>
            )
          })}
        </nav>

        <div className="border-t border-slate-100 p-3 space-y-2">
          {user ? (
            <div className="px-3.5 py-1">
              <p className="truncate text-xs font-semibold text-slate-900">
                {user.fullName}
              </p>
              <p className="truncate text-xs text-slate-500">
                {user.organizationName || user.role}
              </p>
            </div>
          ) : null}
          <button
            type="button"
            onClick={handleLogout}
            className="flex w-full items-center gap-3 rounded-xl px-3.5 py-2.5 text-sm font-medium text-slate-600 hover:bg-slate-100"
          >
            <LogOut className="h-4 w-4 shrink-0" />
            <span>Sign out</span>
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="flex-1 md:pl-64 flex flex-col min-w-0">
        {/* Mobile Top Bar */}
        <header className="sticky top-0 z-20 flex h-14 items-center justify-between border-b border-slate-200 bg-white px-4 md:hidden">
          <Link to="/dashboard" className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-[#0D9488] text-white">
              <Building2 className="h-4 w-4" />
            </div>
            <span className="text-base font-bold text-slate-900">RentEase</span>
          </Link>
          <div className="flex items-center gap-3">
            <NotificationBell />
            <button
              type="button"
              onClick={handleLogout}
              className="text-xs font-medium text-slate-600 hover:text-slate-900"
            >
              Sign out
            </button>
          </div>
        </header>

        {/* Desktop Top Notification Bar */}
        <div className="hidden md:flex items-center justify-end px-6 pt-4 max-w-6xl w-full mx-auto">
          <NotificationBell />
        </div>

        <main className="flex-1 px-4 py-5 pb-24 sm:px-6 md:pb-8 max-w-6xl w-full mx-auto">
          <Outlet />
        </main>
      </div>

      {/* Mobile Bottom Navigation */}
      <nav
        aria-label="Mobile Navigation"
        className="fixed bottom-0 inset-x-0 z-30 border-t border-slate-200 bg-white md:hidden"
      >
        <div className="flex h-16 items-center justify-around px-1">
          {mobileItems.map((item) => {
            const Icon = item.icon
            return (
              <NavLink
                key={item.to}
                to={item.to}
                onClick={() => setMoreOpen(false)}
                className={({ isActive }) =>
                  cn(
                    "flex flex-col items-center justify-center gap-1 rounded-lg px-3 py-1.5 text-xs font-medium",
                    isActive ? "text-[#0D9488]" : "text-slate-600"
                  )
                }
              >
                <Icon className="h-5 w-5" />
                <span>{item.label}</span>
              </NavLink>
            )
          })}

          {variant === "owner" ? (
            <button
              type="button"
              onClick={() => setMoreOpen((prev) => !prev)}
              className={cn(
                "flex flex-col items-center justify-center gap-1 rounded-lg px-3 py-1.5 text-xs font-medium",
                moreOpen ? "text-[#0D9488]" : "text-slate-600"
              )}
            >
              {moreOpen ? (
                <X className="h-5 w-5" />
              ) : (
                <Menu className="h-5 w-5" />
              )}
              <span>More</span>
            </button>
          ) : null}
        </div>
      </nav>

      {/* Mobile More Menu Drawer */}
      {moreOpen && variant === "owner" ? (
        <div
          className="fixed inset-0 z-20 bg-slate-900/30 md:hidden"
          onClick={() => setMoreOpen(false)}
        >
          <div
            className="fixed bottom-16 inset-x-0 rounded-t-2xl border-t border-slate-200 bg-white p-4 shadow-lg"
            onClick={(e) => e.stopPropagation()}
          >
            <p className="mb-3 text-xs font-semibold uppercase tracking-wide text-slate-500">
              More Options
            </p>
            <div className="grid grid-cols-3 gap-2">
              {filteredMoreItems.map((item) => {
                const Icon = item.icon
                return (
                  <NavLink
                    key={item.to}
                    to={item.to}
                    onClick={() => setMoreOpen(false)}
                    className={({ isActive }) =>
                      cn(
                        "flex flex-col items-center gap-1.5 rounded-xl border p-3 text-center text-xs font-medium",
                        isActive
                          ? "border-[#0D9488] bg-teal-50 text-[#0D9488]"
                          : "border-slate-200 bg-white text-slate-700"
                      )
                    }
                  >
                    <Icon className="h-5 w-5" />
                    <span>{item.label}</span>
                  </NavLink>
                )
              })}
            </div>
          </div>
        </div>
      ) : null}
    </div>
  )
}
