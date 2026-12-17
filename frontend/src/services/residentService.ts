import { apiRequest } from "@/services/apiClient"

export interface ResidentItem {
  id: string
  fullName: string
  phone: string
  email: string | null
  emergencyContact: string | null
  idProofType: string | null
  idProofReference: string | null
  status: "ACTIVE" | "CHECKED_OUT"
  hasPortalLogin: boolean
  activeAllocationId: string | null
  activeBedId: string | null
  propertyName: string | null
  roomNumber: string | null
  bedCode: string | null
  monthlyRent: number | null
  securityDeposit: number | null
  checkInDate: string | null
  noticeDate: string | null
  expectedCheckoutDate: string | null
  lastRefundAmount: number | null
  lastCheckOutDate: string | null
}

export async function fetchResidents(): Promise<ResidentItem[]> {
  const res = await apiRequest<ResidentItem[]>("/residents")
  return res.data
}

export async function fetchResidentById(id: string): Promise<ResidentItem> {
  const res = await apiRequest<ResidentItem>(`/residents/${id}`)
  return res.data
}

export async function fetchMyResidentProfile(): Promise<ResidentItem> {
  const res = await apiRequest<ResidentItem>("/residents/me")
  return res.data
}

export async function createResident(payload: {
  fullName: string
  phone: string
  email?: string
  emergencyContact?: string
  idProofType?: string
  idProofReference?: string
  createPortalAccount: boolean
  portalPassword?: string
}): Promise<ResidentItem> {
  const res = await apiRequest<ResidentItem>("/residents", {
    method: "POST",
    body: JSON.stringify(payload),
  })
  return res.data
}

export async function allocateBed(payload: {
  residentId: string
  bedId: string
  monthlyRent: number
  securityDeposit: number
  checkInDate: string
}): Promise<void> {
  await apiRequest("/allocations", {
    method: "POST",
    body: JSON.stringify(payload),
  })
}

export async function giveNotice(
  allocationId: string,
  expectedCheckoutDate: string
): Promise<void> {
  await apiRequest(`/allocations/${allocationId}/notice`, {
    method: "POST",
    body: JSON.stringify({ expectedCheckoutDate }),
  })
}

export async function checkoutAllocation(
  allocationId: string,
  checkOutDate: string,
  deductionAmount = 0,
  settlementNotes?: string
): Promise<void> {
  await apiRequest(`/allocations/${allocationId}/checkout`, {
    method: "POST",
    body: JSON.stringify({
      checkOutDate,
      deductionAmount,
      settlementNotes: settlementNotes || undefined,
    }),
  })
}
