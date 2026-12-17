import { apiRequest } from "@/services/apiClient"

export type ExpenseCategory =
  | "ELECTRICITY"
  | "WATER"
  | "INTERNET"
  | "SALARY"
  | "MAINTENANCE"
  | "OTHER"

export type MaintenancePriority = "LOW" | "MEDIUM" | "HIGH"
export type MaintenanceStatus = "OPEN" | "IN_PROGRESS" | "RESOLVED" | "CLOSED"

export interface ExpenseItem {
  id: string
  propertyId: string | null
  propertyName: string
  category: ExpenseCategory
  amount: number
  expenseDate: string
  description: string
}

export interface MaintenanceItem {
  id: string
  propertyId: string
  propertyName: string
  roomId: string | null
  roomNumber: string | null
  residentId: string | null
  residentName: string | null
  title: string
  description: string
  priority: MaintenancePriority
  status: MaintenanceStatus
  createdAt: string
}

export interface DashboardSummary {
  totalBeds: number
  occupiedBeds: number
  availableBeds: number
  openComplaints: number
  currentMonth: string
  currentMonthBilled: number
  currentMonthCollected: number
  collectionPercentage: number
  totalPendingRent: number
  pendingPayments: Array<{
    invoiceId: string
    residentId: string
    residentName: string
    roomNumber: string
    billingMonth: string
    balanceDue: number
  }>
}

export interface ReportsData {
  totalCollectedAllTime: number
  totalExpensesAllTime: number
  netOperatingIncome: number
  occupancyRatePercent: number
  monthlySeries: Array<{
    month: string
    collected: number
    expenses: number
  }>
}

export interface NotificationItem {
  id: string
  title: string
  message: string
  read: boolean
  createdAt: string
}

export async function fetchExpenses(): Promise<ExpenseItem[]> {
  const res = await apiRequest<ExpenseItem[]>("/expenses")
  return res.data
}

export async function createExpense(payload: {
  propertyId?: string
  category: ExpenseCategory
  amount: number
  expenseDate: string
  description: string
}): Promise<ExpenseItem> {
  const res = await apiRequest<ExpenseItem>("/expenses", {
    method: "POST",
    body: JSON.stringify(payload),
  })
  return res.data
}

export async function fetchMaintenance(): Promise<MaintenanceItem[]> {
  const res = await apiRequest<MaintenanceItem[]>("/maintenance")
  return res.data
}

export async function createStaffMaintenance(payload: {
  propertyId: string
  title: string
  description: string
  priority: MaintenancePriority
}): Promise<MaintenanceItem> {
  const res = await apiRequest<MaintenanceItem>("/maintenance", {
    method: "POST",
    body: JSON.stringify(payload),
  })
  return res.data
}

export async function updateMaintenanceStatus(
  id: string,
  status: MaintenanceStatus
): Promise<MaintenanceItem> {
  const res = await apiRequest<MaintenanceItem>(`/maintenance/${id}/status`, {
    method: "PATCH",
    body: JSON.stringify({ status }),
  })
  return res.data
}

export async function fetchMyMaintenance(): Promise<MaintenanceItem[]> {
  const res = await apiRequest<MaintenanceItem[]>("/maintenance/my")
  return res.data
}

export async function submitMyMaintenance(payload: {
  title: string
  description: string
  priority: MaintenancePriority
}): Promise<MaintenanceItem> {
  const res = await apiRequest<MaintenanceItem>("/maintenance/my", {
    method: "POST",
    body: JSON.stringify(payload),
  })
  return res.data
}

export async function fetchDashboardSummary(): Promise<DashboardSummary> {
  const res = await apiRequest<DashboardSummary>("/dashboard/summary")
  return res.data
}

export async function fetchReports(): Promise<ReportsData> {
  const res = await apiRequest<ReportsData>("/dashboard/reports")
  return res.data
}

export async function fetchNotifications(): Promise<NotificationItem[]> {
  const res = await apiRequest<NotificationItem[]>("/notifications")
  return res.data
}

export async function markNotificationRead(
  id: string
): Promise<NotificationItem> {
  const res = await apiRequest<NotificationItem>(`/notifications/${id}/read`, {
    method: "PATCH",
  })
  return res.data
}

export async function markAllNotificationsRead(): Promise<void> {
  await apiRequest("/notifications/read-all", { method: "PATCH" })
}
