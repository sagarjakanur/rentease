import { useEffect, useState } from "react"
import { BedDouble, IndianRupee, Wrench } from "lucide-react"
import { Link } from "react-router-dom"
import { KpiCard } from "@/components/KpiCard"
import { PageHeader } from "@/components/PageHeader"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { fetchMyInvoices, type RentInvoiceItem } from "@/services/billingService"
import {
  fetchMyMaintenance,
  type MaintenanceItem,
} from "@/services/operationsService"
import {
  fetchMyResidentProfile,
  type ResidentItem,
} from "@/services/residentService"
import { formatInr } from "@/utils/formatCurrency"

export function ResidentDashboardPage() {
  const [profile, setProfile] = useState<ResidentItem | null>(null)
  const [invoices, setInvoices] = useState<RentInvoiceItem[]>([])
  const [complaints, setComplaints] = useState<MaintenanceItem[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    Promise.all([
      fetchMyResidentProfile(),
      fetchMyInvoices(),
      fetchMyMaintenance(),
    ])
      .then(([prof, invList, compList]) => {
        setProfile(prof)
        setInvoices(invList)
        setComplaints(compList)
      })
      .catch((err) =>
        setError(
          err instanceof Error ? err.message : "Failed to load resident portal"
        )
      )
  }, [])

  const totalPending = invoices.reduce((sum, inv) => sum + inv.balanceDue, 0)
  const openComplaints = complaints.filter(
    (c) => c.status === "OPEN" || c.status === "IN_PROGRESS"
  ).length

  return (
    <div className="space-y-6">
      <PageHeader
        title={`Welcome${profile ? `, ${profile.fullName}` : ""}`}
        subtitle="Your room allocation, monthly rent, and complaint status."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      <div className="grid gap-4 sm:grid-cols-3">
        <KpiCard
          title="Assigned Bed"
          value={
            profile?.roomNumber
              ? `Room ${profile.roomNumber} (${profile.bedCode})`
              : "Unassigned"
          }
          subtitle={profile?.propertyName || undefined}
          icon={BedDouble}
        />
        <KpiCard
          title="Pending Rent"
          value={formatInr(totalPending)}
          icon={IndianRupee}
          tone={totalPending > 0 ? "pending" : "paid"}
        />
        <KpiCard
          title="Open Complaints"
          value={openComplaints}
          icon={Wrench}
        />
      </div>

      <Card>
        <CardHeader>
          <CardTitle>Quick Links</CardTitle>
        </CardHeader>
        <CardContent className="flex flex-wrap gap-3">
          <Link to="/resident/rent">
            <Button size="lg">View Rent &amp; Receipts</Button>
          </Link>
          <Link to="/resident/complaints">
            <Button variant="outline" size="lg">
              Raise a Complaint
            </Button>
          </Link>
        </CardContent>
      </Card>
    </div>
  )
}
