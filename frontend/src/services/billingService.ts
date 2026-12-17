import { apiRequest, getAuthToken } from "@/services/apiClient"

export type InvoiceStatus = "PENDING" | "PARTIAL" | "PAID" | "OVERDUE"
export type PaymentMethod = "UPI" | "CASH" | "BANK_TRANSFER"

export interface RentInvoiceItem {
  id: string
  allocationId: string
  residentId: string
  residentName: string
  residentPhone: string
  propertyName: string
  roomNumber: string
  bedCode: string
  billingMonth: string
  dueDate: string
  amountDue: number
  amountPaid: number
  balanceDue: number
  status: InvoiceStatus
  organizationUpiId: string | null
  organizationUpiPayeeName: string | null
}

export interface PaymentItem {
  id: string
  rentInvoiceId: string
  residentId: string
  residentName: string
  billingMonth: string
  amount: number
  paymentMethod: PaymentMethod
  referenceNumber: string | null
  receiptNumber: string
  paymentDate: string
  notes: string | null
}

export async function fetchInvoices(
  billingMonth?: string
): Promise<RentInvoiceItem[]> {
  const query = billingMonth
    ? `?billingMonth=${encodeURIComponent(billingMonth)}`
    : ""
  const res = await apiRequest<RentInvoiceItem[]>(`/rent/invoices${query}`)
  return res.data
}

export async function generateInvoices(
  billingMonth: string,
  dueDate: string
): Promise<{
  billingMonth: string
  createdCount: number
  skippedCount: number
  invoices: RentInvoiceItem[]
}> {
  const res = await apiRequest<{
    billingMonth: string
    createdCount: number
    skippedCount: number
    invoices: RentInvoiceItem[]
  }>("/rent/invoices/generate", {
    method: "POST",
    body: JSON.stringify({ billingMonth, dueDate }),
  })
  return res.data
}

export async function fetchMyInvoices(): Promise<RentInvoiceItem[]> {
  const res = await apiRequest<RentInvoiceItem[]>("/rent/my-invoices")
  return res.data
}

export async function fetchPayments(): Promise<PaymentItem[]> {
  const res = await apiRequest<PaymentItem[]>("/payments")
  return res.data
}

export async function fetchMyPayments(): Promise<PaymentItem[]> {
  const res = await apiRequest<PaymentItem[]>("/payments/my")
  return res.data
}

export async function recordPayment(payload: {
  rentInvoiceId: string
  amount: number
  paymentMethod: PaymentMethod
  referenceNumber?: string
  paymentDate: string
  notes?: string
}): Promise<PaymentItem> {
  const res = await apiRequest<PaymentItem>("/payments", {
    method: "POST",
    body: JSON.stringify(payload),
  })
  return res.data
}

export async function downloadReceiptPdf(
  paymentId: string,
  receiptNumber: string
): Promise<void> {
  const baseUrl = import.meta.env.VITE_API_BASE_URL || "/api"
  const token = getAuthToken()
  const response = await fetch(`${baseUrl}/payments/${paymentId}/receipt`, {
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  })
  if (!response.ok) {
    throw new Error("Unable to download receipt")
  }
  const blob = await response.blob()
  const url = URL.createObjectURL(blob)
  const link = document.createElement("a")
  link.href = url
  link.download = `${receiptNumber}.pdf`
  document.body.appendChild(link)
  link.click()
  link.remove()
  URL.revokeObjectURL(url)
}

export function buildWhatsAppReminderUrl(invoice: RentInvoiceItem): string {
  const cleanPhone = invoice.residentPhone.replace(/\D/g, "")
  const phoneWithCountry =
    cleanPhone.length === 10 ? `91${cleanPhone}` : cleanPhone
  const upiText = invoice.organizationUpiId
    ? ` via UPI (${invoice.organizationUpiId})`
    : ""
  const message = `Hi ${invoice.residentName}, your PG rent of Rs.${invoice.balanceDue} for ${invoice.billingMonth} (Room ${invoice.roomNumber}) is pending. Please pay${upiText}. Thank you!`
  return `https://wa.me/${phoneWithCountry}?text=${encodeURIComponent(message)}`
}
