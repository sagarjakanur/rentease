import { useEffect, useState, type FormEvent } from "react"
import { Wrench } from "lucide-react"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import {
  fetchMyMaintenance,
  submitMyMaintenance,
  type MaintenanceItem,
  type MaintenancePriority,
} from "@/services/operationsService"

export function ResidentComplaintsPage() {
  const [items, setItems] = useState<MaintenanceItem[]>([])
  const [title, setTitle] = useState("")
  const [description, setDescription] = useState("")
  const [priority, setPriority] = useState<MaintenancePriority>("MEDIUM")
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchMyMaintenance()
      .then(setItems)
      .catch((err) =>
        setError(
          err instanceof Error ? err.message : "Failed to load complaints"
        )
      )
  }, [])

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      const created = await submitMyMaintenance({
        title,
        description,
        priority,
      })
      setItems((prev) => [created, ...prev])
      setTitle("")
      setDescription("")
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Unable to submit complaint"
      )
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="My Complaints"
        subtitle="Raise a maintenance request and track its resolution."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-1">
          <CardHeader>
            <CardTitle>New Complaint</CardTitle>
          </CardHeader>
          <CardContent>
            <form className="space-y-3" onSubmit={handleSubmit}>
              <Input
                placeholder="Subject (e.g. Fan not working)"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                required
              />
              <Input
                placeholder="Describe the problem"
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
                {submitting ? "Submitting..." : "Submit Complaint"}
              </Button>
            </form>
          </CardContent>
        </Card>

        <div className="lg:col-span-2 space-y-3">
          {items.length === 0 ? (
            <EmptyState
              icon={Wrench}
              title="No complaints submitted"
              description="Use the form on the left if something in your room needs attention."
            />
          ) : (
            items.map((item) => (
              <Card key={item.id}>
                <CardContent className="flex items-center justify-between p-5">
                  <div>
                    <h3 className="text-base font-semibold text-slate-900">
                      {item.title}
                    </h3>
                    <p className="mt-1 text-sm text-slate-600">
                      {item.description}
                    </p>
                  </div>
                  <StatusBadge
                    label={item.status}
                    tone={
                      item.status === "RESOLVED" || item.status === "CLOSED"
                        ? "paid"
                        : "pending"
                    }
                  />
                </CardContent>
              </Card>
            ))
          )}
        </div>
      </div>
    </div>
  )
}
