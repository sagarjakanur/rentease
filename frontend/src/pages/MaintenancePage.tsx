import { useEffect, useState, type FormEvent } from "react"
import { Wrench } from "lucide-react"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge, type StatusTone } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import {
  createStaffMaintenance,
  fetchMaintenance,
  updateMaintenanceStatus,
  type MaintenanceItem,
  type MaintenancePriority,
  type MaintenanceStatus,
} from "@/services/operationsService"
import { fetchProperties, type PropertyItem } from "@/services/propertyService"

function statusTone(status: MaintenanceStatus): StatusTone {
  if (status === "RESOLVED" || status === "CLOSED") return "paid"
  if (status === "IN_PROGRESS") return "vacant"
  return "pending"
}

export function MaintenancePage() {
  const [items, setItems] = useState<MaintenanceItem[]>([])
  const [properties, setProperties] = useState<PropertyItem[]>([])
  const [propertyId, setPropertyId] = useState("")
  const [title, setTitle] = useState("")
  const [description, setDescription] = useState("")
  const [priority, setPriority] = useState<MaintenancePriority>("MEDIUM")
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    Promise.all([fetchMaintenance(), fetchProperties()])
      .then(([list, propList]) => {
        setItems(list)
        setProperties(propList)
        if (propList.length > 0) setPropertyId(propList[0].id)
      })
      .catch((err) =>
        setError(
          err instanceof Error ? err.message : "Failed to load complaints"
        )
      )
  }, [])

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!propertyId) return
    setError(null)
    setSubmitting(true)
    try {
      const created = await createStaffMaintenance({
        propertyId,
        title,
        description,
        priority,
      })
      setItems((prev) => [created, ...prev])
      setTitle("")
      setDescription("")
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Unable to record complaint"
      )
    } finally {
      setSubmitting(false)
    }
  }

  async function handleStatusChange(id: string, status: MaintenanceStatus) {
    try {
      const updated = await updateMaintenanceStatus(id, status)
      setItems((prev) => prev.map((m) => (m.id === id ? updated : m)))
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to update status")
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Maintenance Complaints"
        subtitle="Track and resolve resident and property repair requests."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-1">
          <CardHeader>
            <CardTitle>Log New Issue</CardTitle>
          </CardHeader>
          <CardContent>
            {properties.length === 0 ? (
              <p className="text-sm text-slate-600">
                Create a property first before logging maintenance.
              </p>
            ) : (
              <form className="space-y-3" onSubmit={handleCreate}>
                <select
                  className="flex h-11 w-full rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-900"
                  value={propertyId}
                  onChange={(e) => setPropertyId(e.target.value)}
                >
                  {properties.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.name}
                    </option>
                  ))}
                </select>
                <Input
                  placeholder="Issue title (e.g. Water tap leak)"
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  required
                />
                <Input
                  placeholder="Details"
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  required
                />
                <select
                  className="flex h-11 w-full rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-900"
                  value={priority}
                  onChange={(e) =>
                    setPriority(e.target.value as MaintenancePriority)
                  }
                >
                  <option value="LOW">Low priority</option>
                  <option value="MEDIUM">Medium priority</option>
                  <option value="HIGH">High priority</option>
                </select>
                <Button
                  type="submit"
                  size="lg"
                  className="w-full"
                  disabled={submitting}
                >
                  {submitting ? "Saving..." : "Submit Issue"}
                </Button>
              </form>
            )}
          </CardContent>
        </Card>

        <div className="lg:col-span-2 space-y-3">
          {items.length === 0 ? (
            <EmptyState
              icon={Wrench}
              title="No maintenance complaints"
              description="Any issues logged by you or your residents will appear here."
            />
          ) : (
            items.map((item) => (
              <Card key={item.id}>
                <CardContent className="flex flex-col gap-3 p-5 sm:flex-row sm:items-center sm:justify-between">
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <h3 className="text-base font-semibold text-slate-900">
                        {item.title}
                      </h3>
                      <StatusBadge
                        label={item.status}
                        tone={statusTone(item.status)}
                      />
                      <StatusBadge label={item.priority} tone="neutral" />
                    </div>
                    <p className="mt-1 text-sm text-slate-600">
                      {item.description}
                    </p>
                    <p className="mt-1 text-xs text-slate-500">
                      {item.propertyName}
                      {item.roomNumber ? ` · Room ${item.roomNumber}` : ""}
                      {item.residentName ? ` · ${item.residentName}` : ""}
                    </p>
                  </div>

                  <select
                    className="h-9 rounded-lg border border-slate-300 bg-white px-2.5 text-xs font-medium text-slate-800"
                    value={item.status}
                    onChange={(e) =>
                      handleStatusChange(
                        item.id,
                        e.target.value as MaintenanceStatus
                      )
                    }
                  >
                    <option value="OPEN">OPEN</option>
                    <option value="IN_PROGRESS">IN_PROGRESS</option>
                    <option value="RESOLVED">RESOLVED</option>
                    <option value="CLOSED">CLOSED</option>
                  </select>
                </CardContent>
              </Card>
            ))
          )}
        </div>
      </div>
    </div>
  )
}
