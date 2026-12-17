import { useEffect, useState } from "react"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import {
  fetchAdminOrganizations,
  updateAdminOrganizationStatus,
  type AdminOrganization,
} from "@/services/organizationService"

export function AdminPage() {
  const [orgs, setOrgs] = useState<AdminOrganization[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchAdminOrganizations()
      .then(setOrgs)
      .catch((err) =>
        setError(
          err instanceof Error ? err.message : "Failed to load organizations"
        )
      )
  }, [])

  async function toggleStatus(org: AdminOrganization) {
    const nextStatus = org.status === "ACTIVE" ? "SUSPENDED" : "ACTIVE"
    try {
      const updated = await updateAdminOrganizationStatus(org.id, nextStatus)
      setOrgs((prev) => prev.map((o) => (o.id === org.id ? updated : o)))
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Unable to update organization"
      )
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Platform Administration"
        subtitle="Review onboarded PG businesses and manage account status."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      <Card>
        <CardHeader>
          <CardTitle>Organizations ({orgs.length})</CardTitle>
        </CardHeader>
        <CardContent className="divide-y divide-slate-100">
          {orgs.map((org) => (
            <div
              key={org.id}
              className="flex flex-col gap-3 py-3 first:pt-0 last:pb-0 sm:flex-row sm:items-center sm:justify-between"
            >
              <div>
                <p className="text-sm font-semibold text-slate-900">
                  {org.name}
                </p>
                <p className="text-xs text-slate-500">
                  {org.email || "No email"} · {org.phone || "No phone"}
                </p>
              </div>
              <div className="flex items-center gap-2.5">
                <StatusBadge
                  label={org.status}
                  tone={org.status === "ACTIVE" ? "paid" : "pending"}
                />
                <Button
                  variant="outline"
                  size="sm"
                  type="button"
                  onClick={() => toggleStatus(org)}
                >
                  {org.status === "ACTIVE" ? "Suspend" : "Activate"}
                </Button>
              </div>
            </div>
          ))}
        </CardContent>
      </Card>
    </div>
  )
}
