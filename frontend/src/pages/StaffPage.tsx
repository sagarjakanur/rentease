import { useEffect, useState, type FormEvent } from "react"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import {
  createStaffManager,
  fetchStaffMembers,
  toggleStaffActive,
  type StaffMember,
} from "@/services/organizationService"

export function StaffPage() {
  const [staff, setStaff] = useState<StaffMember[]>([])
  const [fullName, setFullName] = useState("")
  const [phone, setPhone] = useState("")
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    fetchStaffMembers()
      .then(setStaff)
      .catch((err) =>
        setError(err instanceof Error ? err.message : "Failed to load staff")
      )
  }, [])

  async function handleAddManager(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      const created = await createStaffManager({
        fullName,
        phone,
        email,
        password,
      })
      setStaff((prev) => [...prev, created])
      setFullName("")
      setPhone("")
      setEmail("")
      setPassword("")
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to add manager")
    } finally {
      setSubmitting(false)
    }
  }

  async function handleToggle(memberId: string) {
    setError(null)
    try {
      const updated = await toggleStaffActive(memberId)
      setStaff((prev) =>
        prev.map((m) => (m.memberId === memberId ? updated : m))
      )
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to update status")
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Staff & Managers"
        subtitle="Add property managers to handle rooms, residents, and rent collection."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      <div className="grid gap-6 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>Add Manager Account</CardTitle>
          </CardHeader>
          <CardContent>
            <form className="space-y-3.5" onSubmit={handleAddManager}>
              <Input
                placeholder="Manager full name"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
              />
              <Input
                placeholder="Mobile number"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                minLength={10}
                required
              />
              <Input
                type="email"
                placeholder="Manager email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
              <Input
                type="password"
                placeholder="Password (min 8 characters)"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                minLength={8}
                required
              />
              <Button type="submit" size="lg" className="w-full" disabled={submitting}>
                {submitting ? "Adding manager..." : "Create Manager Login"}
              </Button>
            </form>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>Team Members ({staff.length})</CardTitle>
          </CardHeader>
          <CardContent className="divide-y divide-slate-100">
            {staff.map((member) => (
              <div
                key={member.memberId}
                className="flex items-center justify-between gap-3 py-3 first:pt-0 last:pb-0"
              >
                <div className="min-w-0">
                  <p className="truncate text-sm font-semibold text-slate-900">
                    {member.fullName}
                  </p>
                  <p className="truncate text-xs text-slate-500">
                    {member.email} · {member.phone}
                  </p>
                </div>
                <div className="flex items-center gap-2 shrink-0">
                  <StatusBadge
                    label={member.role}
                    tone={member.active ? "paid" : "pending"}
                  />
                  {member.role !== "OWNER" ? (
                    <Button
                      variant="outline"
                      size="sm"
                      type="button"
                      onClick={() => handleToggle(member.memberId)}
                    >
                      {member.active ? "Disable" : "Enable"}
                    </Button>
                  ) : null}
                </div>
              </div>
            ))}
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
