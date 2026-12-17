import { useEffect, useState } from "react"
import {
  BedDouble,
  CheckCircle2,
  DoorOpen,
  IndianRupee,
  UserPlus,
  Wrench,
} from "lucide-react"
import { Link } from "react-router-dom"
import { KpiCard } from "@/components/KpiCard"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { useAuth } from "@/hooks/useAuth"
import {
  fetchDashboardSummary,
  type DashboardSummary,
} from "@/services/operationsService"
import { formatInr } from "@/utils/formatCurrency"

const quickActions = [
  { label: "Add resident", to: "/residents", icon: UserPlus },
  { label: "Collect rent", to: "/rent", icon: IndianRupee },
  { label: "Assign bed", to: "/rooms", icon: BedDouble },
  { label: "Complaint", to: "/maintenance", icon: Wrench },
]

export function DashboardPage() {
  const { user } = useAuth()
  const [summary, setSummary] = useState<DashboardSummary | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchDashboardSummary()
      .then(setSummary)
      .catch((err) =>
        setError(
          err instanceof Error ? err.message : "Failed to load dashboard"
        )
      )
  }, [])

  return (
    <div className="space-y-6">
      <PageHeader
        title={`Good morning, ${user?.fullName || "Owner"}`}
        subtitle="Here's your live property overview."
        actions={
          <StatusBadge
            label={user?.organizationName || "All properties"}
            tone="neutral"
          />
        }
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      {/* Top KPI Grid */}
      <section className="grid grid-cols-2 gap-3 sm:gap-4 lg:grid-cols-4">
        <KpiCard
          title="Total beds"
          value={summary ? summary.totalBeds : "—"}
          icon={BedDouble}
        />
        <KpiCard
          title="Occupied"
          value={summary ? summary.occupiedBeds : "—"}
          icon={CheckCircle2}
          tone="paid"
        />
        <KpiCard
          title="Available"
          value={summary ? summary.availableBeds : "—"}
          icon={DoorOpen}
          tone="vacant"
        />
        <KpiCard
          title="Pending rent"
          value={summary ? formatInr(summary.totalPendingRent) : "—"}
          icon={IndianRupee}
          tone="pending"
        />
      </section>

      {/* Quick Actions */}
      <section className="space-y-3">
        <h2 className="text-sm font-semibold uppercase tracking-wide text-slate-500">
          Quick actions
        </h2>
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
          {quickActions.map((action) => {
            const Icon = action.icon
            return (
              <Link key={action.label} to={action.to}>
                <Button
                  variant="outline"
                  size="lg"
                  className="w-full justify-start gap-2.5 bg-white shadow-sm"
                >
                  <Icon className="h-4 w-4 text-[#0D9488]" />
                  <span>{action.label}</span>
                </Button>
              </Link>
            )
          })}
        </div>
      </section>

      {/* Collection Progress + Pending Payments */}
      <section className="grid gap-4 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>
              Monthly rent collection ({summary?.currentMonth || "Current"})
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-3">
            <div className="flex items-baseline justify-between">
              <p className="text-2xl font-bold text-slate-900">
                {summary ? formatInr(summary.currentMonthCollected) : "—"}
              </p>
              <StatusBadge
                label={`${summary?.collectionPercentage ?? 0}% collected`}
                tone="paid"
              />
            </div>
            <div className="h-3 w-full overflow-hidden rounded-full bg-slate-100">
              <div
                className="h-full rounded-full bg-[#0D9488] transition-all"
                style={{ width: `${summary?.collectionPercentage ?? 0}%` }}
              />
            </div>
            <p className="text-xs text-slate-500">
              Billed this month:{" "}
              {summary ? formatInr(summary.currentMonthBilled) : "—"} · Open
              complaints: {summary?.openComplaints ?? 0}
            </p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex-row items-center justify-between space-y-0">
            <CardTitle>Pending payments</CardTitle>
            <Link
              to="/rent"
              className="text-xs font-medium text-[#0D9488] hover:underline"
            >
              View all
            </Link>
          </CardHeader>
          <CardContent className="divide-y divide-slate-100">
            {!summary || summary.pendingPayments.length === 0 ? (
              <p className="text-sm text-slate-500">
                No pending rent payments right now.
              </p>
            ) : (
              summary.pendingPayments.map((item) => (
                <div
                  key={item.invoiceId}
                  className="flex items-center justify-between py-3 first:pt-0 last:pb-0"
                >
                  <div>
                    <p className="text-sm font-semibold text-slate-900">
                      {item.residentName}
                    </p>
                    <p className="text-xs text-slate-500">
                      {item.roomNumber} · {item.billingMonth}
                    </p>
                  </div>
                  <div className="flex items-center gap-2.5">
                    <span className="text-sm font-semibold text-slate-900">
                      {formatInr(item.balanceDue)}
                    </span>
                    <StatusBadge label="Pending" tone="pending" />
                  </div>
                </div>
              ))
            )}
          </CardContent>
        </Card>
      </section>
    </div>
  )
}
