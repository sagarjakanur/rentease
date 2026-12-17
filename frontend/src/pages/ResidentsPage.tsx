import { useEffect, useState, type FormEvent } from "react"
import { Users } from "lucide-react"
import { Link } from "react-router-dom"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import {
  createResident,
  fetchResidents,
  type ResidentItem,
} from "@/services/residentService"
import { formatInr } from "@/utils/formatCurrency"

export function ResidentsPage() {
  const [residents, setResidents] = useState<ResidentItem[]>([])
  const [search, setSearch] = useState("")
  const [fullName, setFullName] = useState("")
  const [phone, setPhone] = useState("")
  const [email, setEmail] = useState("")
  const [emergencyContact, setEmergencyContact] = useState("")
  const [idProofType, setIdProofType] = useState("AADHAAR_LAST4")
  const [idProofReference, setIdProofReference] = useState("")
  const [createPortalAccount, setCreatePortalAccount] = useState(false)
  const [portalPassword, setPortalPassword] = useState("")
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchResidents()
      .then(setResidents)
      .catch((err) =>
        setError(
          err instanceof Error ? err.message : "Failed to load residents"
        )
      )
  }, [])

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      const created = await createResident({
        fullName,
        phone,
        email: email || undefined,
        emergencyContact: emergencyContact || undefined,
        idProofType: idProofReference ? idProofType : undefined,
        idProofReference: idProofReference || undefined,
        createPortalAccount,
        portalPassword: createPortalAccount ? portalPassword : undefined,
      })
      setResidents((prev) => [created, ...prev])
      setFullName("")
      setPhone("")
      setEmail("")
      setEmergencyContact("")
      setIdProofReference("")
      setCreatePortalAccount(false)
      setPortalPassword("")
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to add resident")
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Residents"
        subtitle="Onboard residents and open a profile to assign a bed or check out."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-1">
          <CardHeader>
            <CardTitle>Add Resident</CardTitle>
          </CardHeader>
          <CardContent>
            <form className="space-y-3" onSubmit={handleCreate}>
              <Input
                placeholder="Full name"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                required
              />
              <Input
                type="tel"
                placeholder="Mobile number"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                minLength={10}
                required
              />
              <Input
                type="email"
                placeholder="Email (optional)"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
              <Input
                placeholder="Emergency contact (optional)"
                value={emergencyContact}
                onChange={(e) => setEmergencyContact(e.target.value)}
              />
              <div className="grid grid-cols-2 gap-2">
                <select
                  className="flex h-11 w-full rounded-lg border border-slate-300 bg-white px-2.5 text-sm text-slate-900"
                  value={idProofType}
                  onChange={(e) => setIdProofType(e.target.value)}
                >
                  <option value="AADHAAR_LAST4">Aadhaar (Last 4)</option>
                  <option value="PAN">PAN</option>
                  <option value="PASSPORT">Passport</option>
                </select>
                <Input
                  placeholder="ID Ref"
                  value={idProofReference}
                  onChange={(e) => setIdProofReference(e.target.value)}
                />
              </div>

              <label className="flex items-center gap-2 text-sm text-slate-700 pt-1">
                <input
                  type="checkbox"
                  checked={createPortalAccount}
                  onChange={(e) => setCreatePortalAccount(e.target.checked)}
                />
                <span>Create resident portal login</span>
              </label>

              {createPortalAccount ? (
                <Input
                  type="password"
                  placeholder="Portal password (min 8 chars)"
                  value={portalPassword}
                  onChange={(e) => setPortalPassword(e.target.value)}
                  minLength={8}
                  required
                />
              ) : null}

              <Button
                type="submit"
                size="lg"
                className="w-full"
                disabled={submitting}
              >
                {submitting ? "Adding..." : "Add Resident"}
              </Button>
            </form>
          </CardContent>
        </Card>

        <div className="lg:col-span-2 space-y-3">
          <Input
            placeholder="Search residents by name or mobile number..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          {residents.length === 0 ? (
            <EmptyState
              icon={Users}
              title="No residents added yet"
              description="Add a resident on the left, then open their profile to assign a bed."
            />
          ) : (
            residents
              .filter(
                (r) =>
                  r.fullName.toLowerCase().includes(search.toLowerCase()) ||
                  r.phone.includes(search)
              )
              .map((resident) => (
                <Card key={resident.id}>
                  <CardContent className="flex flex-col gap-3 p-5 sm:flex-row sm:items-center sm:justify-between">
                    <div>
                      <div className="flex flex-wrap items-center gap-2">
                        <h3 className="text-base font-semibold text-slate-900">
                          {resident.fullName}
                        </h3>
                        <StatusBadge
                          label={resident.status}
                          tone={
                            resident.status === "ACTIVE" ? "paid" : "neutral"
                          }
                        />
                        {resident.expectedCheckoutDate ? (
                          <StatusBadge
                            label={`Notice: ${resident.expectedCheckoutDate}`}
                            tone="pending"
                          />
                        ) : null}
                      </div>
                      <p className="mt-1 text-sm text-slate-600">
                        {resident.phone}
                        {resident.roomNumber
                          ? ` · ${resident.propertyName} · Room ${resident.roomNumber} (${resident.bedCode}) · ${formatInr(resident.monthlyRent || 0)}/mo`
                          : " · No bed assigned yet"}
                      </p>
                    </div>

                    <Link to={`/residents/${resident.id}`}>
                      <Button variant="outline" size="sm">
                        Manage Bed
                      </Button>
                    </Link>
                  </CardContent>
                </Card>
              ))
          )}
        </div>
      </div>
    </div>
  )
}
