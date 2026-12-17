import { useEffect, useState } from "react"
import { History } from "lucide-react"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Card, CardContent } from "@/components/ui/card"
import {
  fetchAuditLogs,
  type AuditLogItem,
} from "@/services/organizationService"

export function AuditLogsPage() {
  const [logs, setLogs] = useState<AuditLogItem[]>([])
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchAuditLogs()
      .then(setLogs)
      .catch((err) =>
        setError(
          err instanceof Error ? err.message : "Failed to load audit logs"
        )
      )
  }, [])

  return (
    <div className="space-y-6">
      <PageHeader
        title="Audit Activity Logs"
        subtitle="Recent changes across properties, allocations, payments, and staff."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      {logs.length === 0 ? (
        <EmptyState
          icon={History}
          title="No audit activity yet"
          description="Important business actions will appear here automatically."
        />
      ) : (
        <Card>
          <CardContent className="divide-y divide-slate-100 p-5">
            {logs.map((log) => (
              <div
                key={log.id}
                className="flex flex-col gap-1.5 py-3 first:pt-0 last:pb-0 sm:flex-row sm:items-center sm:justify-between"
              >
                <div>
                  <div className="flex flex-wrap items-center gap-2">
                    <StatusBadge label={log.action} tone="neutral" />
                    <span className="text-xs font-medium text-slate-700">
                      by {log.actorName}
                    </span>
                  </div>
                  <p className="mt-1 text-sm text-slate-800">{log.summary}</p>
                </div>
                <span className="text-xs text-slate-500 shrink-0">
                  {new Date(log.createdAt).toLocaleString("en-IN")}
                </span>
              </div>
            ))}
          </CardContent>
        </Card>
      )}
    </div>
  )
}
