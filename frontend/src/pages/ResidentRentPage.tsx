import { useEffect, useState } from "react"
import { Download, IndianRupee } from "lucide-react"
import { QRCodeSVG } from "qrcode.react"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import {
  downloadReceiptPdf,
  fetchMyInvoices,
  fetchMyPayments,
  type PaymentItem,
  type RentInvoiceItem,
} from "@/services/billingService"
import { formatInr } from "@/utils/formatCurrency"

function buildUpiUri(invoice: RentInvoiceItem): string {
  const pa = encodeURIComponent(invoice.organizationUpiId || "")
  const pn = encodeURIComponent(invoice.organizationUpiPayeeName || "RentEase PG")
  const am = invoice.balanceDue.toFixed(2)
  const tn = encodeURIComponent(`Rent ${invoice.billingMonth}`)
  return `upi://pay?pa=${pa}&pn=${pn}&am=${am}&cu=INR&tn=${tn}`
}

export function ResidentRentPage() {
  const [invoices, setInvoices] = useState<RentInvoiceItem[]>([])
  const [payments, setPayments] = useState<PaymentItem[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    Promise.all([fetchMyInvoices(), fetchMyPayments()])
      .then(([invList, payList]) => {
        setInvoices(invList)
        setPayments(payList)
      })
      .catch((err) =>
        setError(err instanceof Error ? err.message : "Failed to load rent info")
      )
  }, [])

  const pendingWithUpi = invoices.find(
    (i) => i.balanceDue > 0 && i.organizationUpiId
  )
  const upiInfo = pendingWithUpi || invoices.find((i) => i.organizationUpiId)

  return (
    <div className="space-y-6">
      <PageHeader
        title="My Rent & Receipts"
        subtitle="Scan UPI QR to pay pending rent and download verified PDF receipts."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      {upiInfo?.organizationUpiId ? (
        <Card className="border-teal-200 bg-teal-50/50">
          <CardHeader>
            <CardTitle>Pay Rent via UPI</CardTitle>
          </CardHeader>
          <CardContent className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <div className="text-sm text-slate-800 space-y-1.5">
              <p>
                <span className="font-medium">UPI ID:</span>{" "}
                <span className="font-semibold">{upiInfo.organizationUpiId}</span>
              </p>
              {upiInfo.organizationUpiPayeeName ? (
                <p>
                  <span className="font-medium">Payee Name:</span>{" "}
                  {upiInfo.organizationUpiPayeeName}
                </p>
              ) : null}
              {pendingWithUpi ? (
                <div className="pt-1 space-y-2">
                  <p className="font-semibold text-[#0D9488]">
                    Pending for {pendingWithUpi.billingMonth}:{" "}
                    {formatInr(pendingWithUpi.balanceDue)}
                  </p>
                  <a
                    href={buildUpiUri(pendingWithUpi)}
                    className="inline-block"
                  >
                    <Button size="sm" type="button">
                      Open UPI App to Pay
                    </Button>
                  </a>
                </div>
              ) : null}
              <p className="text-xs text-slate-600 pt-1">
                After paying via any UPI app, share the UTR/reference with your
                PG owner/manager to verify and unlock your PDF receipt.
              </p>
            </div>

            {pendingWithUpi ? (
              <div className="flex flex-col items-center rounded-xl border border-slate-200 bg-white p-3 shrink-0 self-start">
                <QRCodeSVG value={buildUpiUri(pendingWithUpi)} size={132} />
                <span className="mt-1.5 text-[11px] font-medium text-slate-600">
                  Scan with GPay / PhonePe
                </span>
              </div>
            ) : null}
          </CardContent>
        </Card>
      ) : null}

      <div className="space-y-3">
        <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-500">
          Monthly Invoices
        </h2>
        {invoices.length === 0 ? (
          <EmptyState
            icon={IndianRupee}
            title="No rent invoices yet"
            description="Your monthly rent bills will appear here once generated."
          />
        ) : (
          invoices.map((inv) => (
            <Card key={inv.id}>
              <CardContent className="flex items-center justify-between p-5">
                <div>
                  <p className="text-base font-semibold text-slate-900">
                    {inv.billingMonth} · Room {inv.roomNumber} ({inv.bedCode})
                  </p>
                  <p className="text-sm text-slate-600">
                    Due {inv.dueDate} · Balance: {formatInr(inv.balanceDue)}
                  </p>
                </div>
                <StatusBadge
                  label={inv.status}
                  tone={inv.status === "PAID" ? "paid" : "pending"}
                />
              </CardContent>
            </Card>
          ))
        )}
      </div>

      {payments.length > 0 ? (
        <div className="space-y-3">
          <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-500">
            Payment Receipts
          </h2>
          {payments.map((payment) => (
            <Card key={payment.id}>
              <CardContent className="flex items-center justify-between p-5">
                <div>
                  <p className="text-sm font-semibold text-slate-900">
                    {formatInr(payment.amount)} · {payment.billingMonth}
                  </p>
                  <p className="text-xs text-slate-500">
                    Receipt {payment.receiptNumber} · {payment.paymentDate}
                  </p>
                </div>
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={() =>
                    downloadReceiptPdf(payment.id, payment.receiptNumber)
                  }
                >
                  <Download className="h-4 w-4" />
                  Receipt
                </Button>
              </CardContent>
            </Card>
          ))}
        </div>
      ) : null}
    </div>
  )
}
