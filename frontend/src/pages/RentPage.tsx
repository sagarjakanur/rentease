import { useEffect, useState, type FormEvent } from "react"
import { Download, IndianRupee, MessageCircle } from "lucide-react"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge, type StatusTone } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import {
  buildWhatsAppReminderUrl,
  fetchInvoices,
  generateInvoices,
  recordPayment,
  type InvoiceStatus,
  type PaymentMethod,
  type RentInvoiceItem,
} from "@/services/billingService"
import { exportToCsv } from "@/utils/csvExport"
import { formatInr } from "@/utils/formatCurrency"

function invoiceTone(status: InvoiceStatus): StatusTone {
  if (status === "PAID") return "paid"
  if (status === "PARTIAL") return "vacant"
  return "pending"
}

export function RentPage() {
  const today = new Date()
  const defaultMonth = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, "0")}`
  const defaultDue = `${defaultMonth}-05`

  const [billingMonth, setBillingMonth] = useState(defaultMonth)
  const [dueDate, setDueDate] = useState(defaultDue)
  const [invoices, setInvoices] = useState<RentInvoiceItem[]>([])
  const [statusFilter, setStatusFilter] = useState<string>("ALL")
  const [monthFilter, setMonthFilter] = useState<string>("")
  const [selectedInvoice, setSelectedInvoice] =
    useState<RentInvoiceItem | null>(null)
  const [amount, setAmount] = useState("")
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>("UPI")
  const [referenceNumber, setReferenceNumber] = useState("")
  const [paymentDate, setPaymentDate] = useState(
    () => new Date().toISOString().split("T")[0]
  )
  const [statusMessage, setStatusMessage] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  async function loadInvoices() {
    try {
      const data = await fetchInvoices()
      setInvoices(data)
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to load rent invoices"
      )
    }
  }

  useEffect(() => {
    loadInvoices()
  }, [])

  async function handleGenerate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setStatusMessage(null)
    setBusy(true)
    try {
      const result = await generateInvoices(billingMonth, dueDate)
      setStatusMessage(
        `Processed ${result.billingMonth}: ${result.createdCount} created, ${result.skippedCount} already existed.`
      )
      await loadInvoices()
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to generate invoices"
      )
    } finally {
      setBusy(false)
    }
  }

  async function handleCollectSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!selectedInvoice) return
    setError(null)
    setBusy(true)
    try {
      const payment = await recordPayment({
        rentInvoiceId: selectedInvoice.id,
        amount: Number(amount),
        paymentMethod,
        referenceNumber: referenceNumber || undefined,
        paymentDate,
      })
      setStatusMessage(`Verified payment! Receipt: ${payment.receiptNumber}`)
      setSelectedInvoice(null)
      setReferenceNumber("")
      await loadInvoices()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to record payment")
    } finally {
      setBusy(false)
    }
  }

  const filteredInvoices = invoices.filter((inv) => {
    const matchesStatus =
      statusFilter === "ALL" || inv.status === statusFilter
    const matchesMonth =
      !monthFilter || inv.billingMonth.includes(monthFilter)
    return matchesStatus && matchesMonth
  })

  function handleExportCsv() {
    exportToCsv(
      "rentease-invoices.csv",
      [
        "Resident",
        "Phone",
        "Property",
        "Room",
        "Bed",
        "Month",
        "Due Date",
        "Amount Due",
        "Amount Paid",
        "Balance",
        "Status",
      ],
      filteredInvoices.map((i) => [
        i.residentName,
        i.residentPhone,
        i.propertyName,
        i.roomNumber,
        i.bedCode,
        i.billingMonth,
        i.dueDate,
        i.amountDue,
        i.amountPaid,
        i.balanceDue,
        i.status,
      ])
    )
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Rent Management"
        subtitle="Generate monthly rent invoices, send WhatsApp reminders, and record payments."
        actions={
          invoices.length > 0 ? (
            <Button variant="outline" size="sm" onClick={handleExportCsv}>
              <Download className="h-4 w-4" />
              Export CSV
            </Button>
          ) : undefined
        }
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}
      {statusMessage ? (
        <div className="rounded-lg border border-emerald-200 bg-emerald-50 px-3 py-2 text-sm text-emerald-700">
          {statusMessage}
        </div>
      ) : null}

      <Card>
        <CardHeader>
          <CardTitle>Generate Monthly Rent Invoices</CardTitle>
        </CardHeader>
        <CardContent>
          <form
            className="flex flex-col gap-3 sm:flex-row sm:items-end"
            onSubmit={handleGenerate}
          >
            <div className="flex-1 space-y-1">
              <label className="text-xs font-medium text-slate-600">
                Billing Month (YYYY-MM)
              </label>
              <Input
                type="month"
                value={billingMonth}
                onChange={(e) => setBillingMonth(e.target.value)}
                required
              />
            </div>
            <div className="flex-1 space-y-1">
              <label className="text-xs font-medium text-slate-600">
                Due Date
              </label>
              <Input
                type="date"
                value={dueDate}
                onChange={(e) => setDueDate(e.target.value)}
                required
              />
            </div>
            <Button type="submit" size="lg" disabled={busy}>
              {busy ? "Processing..." : "Generate Invoices"}
            </Button>
          </form>
        </CardContent>
      </Card>

      {selectedInvoice ? (
        <Card className="border-2 border-[#0D9488]">
          <CardHeader>
            <CardTitle>
              Collect Rent — {selectedInvoice.residentName} (
              {selectedInvoice.billingMonth})
            </CardTitle>
          </CardHeader>
          <CardContent>
            <form className="grid gap-3 sm:grid-cols-4" onSubmit={handleCollectSubmit}>
              <Input
                type="number"
                min={1}
                step="0.01"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                placeholder="Amount (₹)"
                required
              />
              <select
                className="flex h-11 w-full rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-900"
                value={paymentMethod}
                onChange={(e) =>
                  setPaymentMethod(e.target.value as PaymentMethod)
                }
              >
                <option value="UPI">UPI</option>
                <option value="CASH">Cash</option>
                <option value="BANK_TRANSFER">Bank Transfer</option>
              </select>
              <Input
                placeholder="UTR / Reference (optional)"
                value={referenceNumber}
                onChange={(e) => setReferenceNumber(e.target.value)}
              />
              <Input
                type="date"
                value={paymentDate}
                onChange={(e) => setPaymentDate(e.target.value)}
                required
              />
              <div className="sm:col-span-4 flex gap-2">
                <Button type="submit" disabled={busy}>
                  Verify &amp; Save Payment
                </Button>
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => setSelectedInvoice(null)}
                >
                  Cancel
                </Button>
              </div>
            </form>
          </CardContent>
        </Card>
      ) : null}

      {invoices.length > 0 ? (
        <div className="flex flex-col gap-3 sm:flex-row">
          <Input
            type="month"
            value={monthFilter}
            onChange={(e) => setMonthFilter(e.target.value)}
            className="sm:max-w-xs"
          />
          <select
            className="flex h-11 rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-900 sm:w-48"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
          >
            <option value="ALL">All statuses</option>
            <option value="PENDING">Pending</option>
            <option value="PARTIAL">Partial</option>
            <option value="OVERDUE">Overdue</option>
            <option value="PAID">Paid</option>
          </select>
        </div>
      ) : null}

      {filteredInvoices.length === 0 ? (
        <EmptyState
          icon={IndianRupee}
          title="No rent invoices yet"
          description="Assign beds to residents first, then click Generate Invoices above."
        />
      ) : (
        <div className="space-y-3">
          {filteredInvoices.map((invoice) => (
            <Card key={invoice.id}>
              <CardContent className="flex flex-col gap-3 p-5 sm:flex-row sm:items-center sm:justify-between">
                <div>
                  <div className="flex flex-wrap items-center gap-2">
                    <h3 className="text-base font-semibold text-slate-900">
                      {invoice.residentName}
                    </h3>
                    <StatusBadge
                      label={invoice.status}
                      tone={invoiceTone(invoice.status)}
                    />
                  </div>
                  <p className="mt-1 text-sm text-slate-600">
                    {invoice.billingMonth} · Room {invoice.roomNumber} (
                    {invoice.bedCode}) · Due {invoice.dueDate}
                  </p>
                  <p className="mt-0.5 text-xs text-slate-500">
                    Due: {formatInr(invoice.amountDue)} · Paid:{" "}
                    {formatInr(invoice.amountPaid)} · Balance:{" "}
                    {formatInr(invoice.balanceDue)}
                  </p>
                </div>

                {invoice.balanceDue > 0 ? (
                  <div className="flex flex-wrap gap-2">
                    <a
                      href={buildWhatsAppReminderUrl(invoice)}
                      target="_blank"
                      rel="noreferrer"
                    >
                      <Button type="button" variant="outline" size="sm">
                        <MessageCircle className="h-4 w-4 text-emerald-600" />
                        Remind
                      </Button>
                    </a>
                    <Button
                      type="button"
                      size="sm"
                      onClick={() => {
                        setSelectedInvoice(invoice)
                        setAmount(String(invoice.balanceDue))
                      }}
                    >
                      Collect Rent
                    </Button>
                  </div>
                ) : null}
              </CardContent>
            </Card>
          ))}
        </div>
      )}
    </div>
  )
}
