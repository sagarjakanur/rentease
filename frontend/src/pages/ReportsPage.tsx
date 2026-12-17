import { useEffect, useState } from "react"
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts"
import { KpiCard } from "@/components/KpiCard"
import { PageHeader } from "@/components/PageHeader"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { fetchReports, type ReportsData } from "@/services/operationsService"
import { formatInr } from "@/utils/formatCurrency"

export function ReportsPage() {
  const [reports, setReports] = useState<ReportsData | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchReports()
      .then(setReports)
      .catch((err) =>
        setError(err instanceof Error ? err.message : "Failed to load reports")
      )
  }, [])

  return (
    <div className="space-y-6">
      <PageHeader
        title="Financial & Occupancy Reports"
        subtitle="Track collected rent against property expenses."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      <div className="grid grid-cols-2 gap-3 sm:gap-4 lg:grid-cols-4">
        <KpiCard
          title="Total Collected"
          value={reports ? formatInr(reports.totalCollectedAllTime) : "—"}
          tone="paid"
        />
        <KpiCard
          title="Total Expenses"
          value={reports ? formatInr(reports.totalExpensesAllTime) : "—"}
          tone="pending"
        />
        <KpiCard
          title="Net Operating Income"
          value={reports ? formatInr(reports.netOperatingIncome) : "—"}
        />
        <KpiCard
          title="Occupancy Rate"
          value={reports ? `${reports.occupancyRatePercent}%` : "—"}
          tone="vacant"
        />
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Monthly Rent Collected vs. Expenses</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="h-72 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={reports?.monthlySeries || []}>
                <CartesianGrid strokeDasharray="3 3" stroke="#E2E8F0" />
                <XAxis dataKey="month" fontSize={12} />
                <YAxis fontSize={12} />
                <Tooltip />
                <Legend />
                <Bar
                  dataKey="collected"
                  name="Rent Collected (₹)"
                  fill="#0D9488"
                  radius={[6, 6, 0, 0]}
                />
                <Bar
                  dataKey="expenses"
                  name="Expenses (₹)"
                  fill="#EF4444"
                  radius={[6, 6, 0, 0]}
                />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
