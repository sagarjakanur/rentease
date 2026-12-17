import { useEffect, useState } from "react"
import { CreditCard, Download } from "lucide-react"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent } from "@/components/ui/card"
import {
  downloadReceiptPdf,
  fetchPayments,
  type PaymentItem,
} from "@/services/billingService"
import { formatInr } from "@/utils/formatCurrency"

export function PaymentsPage() {
  const [payments, setPayments] = useState<PaymentItem[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchPayments()
      .then(setPayments)
      .catch((err) =>
        setError(
          err instanceof Error ? err.message : "Failed to load payments"
        )
      )
  }, [])

  async function handleDownload(payment: PaymentItem) {
    setError(null)
    try {
      await downloadReceiptPdf(payment.id, payment.receiptNumber)
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to download receipt"
      )
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Verified Payments"
        subtitle="View recorded rent payments and download PDF receipts."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      {payments.length === 0 ? (
        <EmptyState
          icon={CreditCard}
          title="No payments recorded yet"
          description="Collect rent from the Rent Management page to generate verified receipts."
        />
      ) : (
        <div className="space-y-3">
          {payments.map((payment) => (
            <Card key={payment.id}>
              <CardContent className="flex flex-col gap-3 p-5 sm:flex-row sm:items-center sm:justify-between">
                <div>
                  <div className="flex flex-wrap items-center gap-2">
                    <h3 className="text-base font-semibold text-slate-900">
                      {payment.residentName}
                    </h3>
                    <StatusBadge label={payment.paymentMethod} tone="paid" />
                  </div>
                  <p className="mt-1 text-sm text-slate-600">
                    {formatInr(payment.amount)} · Month {payment.billingMonth} ·
                    Receipt {payment.receiptNumber}
                  </p>
                  <p className="mt-0.5 text-xs text-slate-500">
                    Paid on {payment.paymentDate}
                    {payment.referenceNumber
                      ? ` · Ref: ${payment.referenceNumber}`
                      : ""}
                  </p>
                </div>

                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={() => handleDownload(payment)}
                >
                  <Download className="h-4 w-4" />
                  PDF Receipt
                </Button>
              </CardContent>
            </Card>
          ))}
        </div>
      )}
    </div>
  )
}
