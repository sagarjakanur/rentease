import { apiRequest } from "@/services/apiClient"

export interface OrganizationSettings {
  id: string
  name: string
  slug: string
  phone: string | null
  email: string | null
  upiId: string | null
  upiPayeeName: string | null
  status: "ACTIVE" | "SUSPENDED"
}

export interface StaffMember {
  memberId: string
  userId: string
  fullName: string
  email: string
  phone: string
  role: "OWNER" | "MANAGER" | "RESIDENT"
  active: boolean
}

export interface AdminOrganization {
  id: string
  name: string
  slug: string
  phone: string | null
  email: string | null
  status: "ACTIVE" | "SUSPENDED"
  createdAt: string
}

export interface AuditLogItem {
  id: string
  actorName: string
  action: string
  entityType: string
  entityId: string
  summary: string
  createdAt: string
}

export async function fetchOrganizationSettings(): Promise<OrganizationSettings> {
  const res = await apiRequest<OrganizationSettings>("/organization/settings")
  return res.data
}

export async function updateOrganizationSettings(payload: {
  name: string
  phone: string
  email: string
  upiId: string
  upiPayeeName: string
}): Promise<OrganizationSettings> {
  const res = await apiRequest<OrganizationSettings>("/organization/settings", {
    method: "PUT",
    body: JSON.stringify(payload),
  })
  return res.data
}

export async function fetchStaffMembers(): Promise<StaffMember[]> {
  const res = await apiRequest<StaffMember[]>("/organization/staff")
  return res.data
}

export async function createStaffManager(payload: {
  fullName: string
  phone: string
  email: string
  password: string
}): Promise<StaffMember> {
  const res = await apiRequest<StaffMember>("/organization/staff", {
    method: "POST",
    body: JSON.stringify(payload),
  })
  return res.data
}

export async function toggleStaffActive(memberId: string): Promise<StaffMember> {
  const res = await apiRequest<StaffMember>(
    `/organization/staff/${memberId}/toggle-active`,
    { method: "PATCH" }
  )
  return res.data
}

export async function fetchAdminOrganizations(): Promise<AdminOrganization[]> {
  const res = await apiRequest<AdminOrganization[]>("/admin/organizations")
  return res.data
}

export async function updateAdminOrganizationStatus(
  organizationId: string,
  status: "ACTIVE" | "SUSPENDED"
): Promise<AdminOrganization> {
  const res = await apiRequest<AdminOrganization>(
    `/admin/organizations/${organizationId}/status`,
    {
      method: "PATCH",
      body: JSON.stringify({ status }),
    }
  )
  return res.data
}

export async function fetchAuditLogs(): Promise<AuditLogItem[]> {
  const res = await apiRequest<AuditLogItem[]>("/organization/audit-logs")
  return res.data
}
