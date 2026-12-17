import { useEffect, useState, type FormEvent } from "react"
import { ArrowLeft } from "lucide-react"
import { Link, useParams } from "react-router-dom"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { fetchRooms, type RoomItem } from "@/services/propertyService"
import {
  allocateBed,
  checkoutAllocation,
  fetchResidentById,
  giveNotice,
  type ResidentItem,
} from "@/services/residentService"
import { formatInr } from "@/utils/formatCurrency"

export function ResidentDetailPage() {
  const { id } = useParams<{ id: string }>()
  const [resident, setResident] = useState<ResidentItem | null>(null)
  const [rooms, setRooms] = useState<RoomItem[]>([])
  const [bedId, setBedId] = useState("")
  const [monthlyRent, setMonthlyRent] = useState("8000")
  const [securityDeposit, setSecurityDeposit] = useState("10000")
  const [checkInDate, setCheckInDate] = useState(
    () => new Date().toISOString().split("T")[0]
  )
  const [expectedOutDate, setExpectedOutDate] = useState(
    () => new Date().toISOString().split("T")[0]
  )
  const [checkOutDate, setCheckOutDate] = useState(
    () => new Date().toISOString().split("T")[0]
  )
  const [deductionAmount, setDeductionAmount] = useState("0")
  const [settlementNotes, setSettlementNotes] = useState("")
  const [error, setError] = useState<string | null>(null)
  const [message, setMessage] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  async function loadData() {
    if (!id) return
    try {
      const [resData, roomData] = await Promise.all([
        fetchResidentById(id),
        fetchRooms(),
      ])
      setResident(resData)
      setRooms(roomData)

      const firstAvailable = roomData
        .flatMap((r) => r.beds.map((b) => ({ ...b, baseRent: r.baseRent })))
        .find((b) => b.status === "AVAILABLE")
      if (firstAvailable) {
        setBedId(firstAvailable.id)
        setMonthlyRent(String(firstAvailable.baseRent))
      } else {
        setBedId("")
      }
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Failed to load resident details"
      )
    }
  }

  useEffect(() => {
    loadData()
  }, [id])

  async function handleAllocate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!resident || !bedId) return
    setError(null)
    setMessage(null)
    setSubmitting(true)
    try {
      await allocateBed({
        residentId: resident.id,
        bedId,
        monthlyRent: Number(monthlyRent),
        securityDeposit: Number(securityDeposit),
        checkInDate,
      })
      setMessage("Bed allocated successfully.")
      await loadData()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to assign bed")
    } finally {
      setSubmitting(false)
    }
  }

  async function handleNotice() {
    if (!resident?.activeAllocationId) return
    setError(null)
    setMessage(null)
    setSubmitting(true)
    try {
      await giveNotice(resident.activeAllocationId, expectedOutDate)
      setMessage("Move-out notice recorded.")
      await loadData()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to record notice")
    } finally {
      setSubmitting(false)
    }
  }

  async function handleCheckout() {
    if (!resident?.activeAllocationId) return
    setError(null)
    setMessage(null)
    setSubmitting(true)
    try {
      await checkoutAllocation(
        resident.activeAllocationId,
        checkOutDate,
        Number(deductionAmount || 0),
        settlementNotes
      )
      setMessage("Resident checked out and deposit settled.")
      await loadData()
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to check out")
    } finally {
      setSubmitting(false)
    }
  }

  if (!resident) {
    return (
      <div className="space-y-4">
        <Link
          to="/residents"
          className="inline-flex items-center gap-1.5 text-sm font-medium text-[#0D9488]"
        >
          <ArrowLeft className="h-4 w-4" /> Back to Residents
        </Link>
        {error ? (
          <p className="text-sm text-red-600">{error}</p>
        ) : (
          <p className="text-sm text-slate-500">Loading resident...</p>
        )}
      </div>
    )
  }

  const availableBeds = rooms.flatMap((room) =>
    room.beds
      .filter((bed) => bed.status === "AVAILABLE")
      .map((bed) => ({
        id: bed.id,
        label: `${room.propertyName} · Room ${room.roomNumber} · Bed ${bed.bedCode} (${formatInr(room.baseRent)})`,
        baseRent: room.baseRent,
      }))
  )

  const depositVal = resident.securityDeposit || 0
  const deductionVal = Number(deductionAmount || 0)
  const previewRefund = Math.max(0, depositVal - deductionVal)

  return (
    <div className="space-y-6">
      <Link
        to="/residents"
        className="inline-flex items-center gap-1.5 text-sm font-medium text-[#0D9488]"
      >
        <ArrowLeft className="h-4 w-4" /> Back to Residents
      </Link>

      <PageHeader
        title={resident.fullName}
        subtitle={`${resident.phone}${resident.email ? ` · ${resident.email}` : ""}`}
        actions={
          <StatusBadge
            label={resident.status}
            tone={resident.status === "ACTIVE" ? "paid" : "neutral"}
          />
        }
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}
      {message ? (
        <div className="rounded-lg border border-emerald-200 bg-emerald-50 px-3 py-2 text-sm text-emerald-700">
          {message}
        </div>
      ) : null}

      <div className="grid gap-6 lg:grid-cols-2">
        <Card>
          <CardHeader>
            <CardTitle>Resident Details</CardTitle>
          </CardHeader>
          <CardContent className="space-y-2 text-sm text-slate-700">
            <p>
              <span className="font-medium">Emergency Contact:</span>{" "}
              {resident.emergencyContact || "Not provided"}
            </p>
            <p>
              <span className="font-medium">ID Proof:</span>{" "}
              {resident.idProofReference
                ? `${resident.idProofType}: ${resident.idProofReference}`
                : "Not provided"}
            </p>
            <p>
              <span className="font-medium">Resident Portal Login:</span>{" "}
              {resident.hasPortalLogin ? "Enabled" : "Not enabled"}
            </p>
            {resident.lastCheckOutDate ? (
              <div className="mt-3 rounded-lg bg-slate-50 p-3 text-xs text-slate-700">
                Last check-out: {resident.lastCheckOutDate} · Deposit refunded:{" "}
                <span className="font-semibold">
                  {formatInr(resident.lastRefundAmount || 0)}
                </span>
              </div>
            ) : null}
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle>
              {resident.activeAllocationId
                ? "Active Bed, Notice & Settlement"
                : "Assign a Bed"}
            </CardTitle>
          </CardHeader>
          <CardContent>
            {resident.activeAllocationId ? (
              <div className="space-y-5">
                <div className="rounded-xl bg-teal-50 p-4 text-sm text-slate-800 space-y-1">
                  <p className="font-semibold">
                    {resident.propertyName} · Room {resident.roomNumber} · Bed{" "}
                    {resident.bedCode}
                  </p>
                  <p>
                    Rent: {formatInr(resident.monthlyRent || 0)} · Deposit:{" "}
                    {formatInr(depositVal)} · Check-in: {resident.checkInDate}
                  </p>
                  {resident.expectedCheckoutDate ? (
                    <p className="font-medium text-amber-800">
                      Serving notice (expected checkout:{" "}
                      {resident.expectedCheckoutDate})
                    </p>
                  ) : null}
                </div>

                {/* Notice Period */}
                <div className="space-y-2 border-t border-slate-100 pt-3">
                  <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">
                    Move-out Notice
                  </p>
                  <div className="flex flex-col sm:flex-row gap-2.5">
                    <Input
                      type="date"
                      value={expectedOutDate}
                      onChange={(e) => setExpectedOutDate(e.target.value)}
                    />
                    <Button
                      type="button"
                      variant="outline"
                      disabled={submitting}
                      onClick={handleNotice}
                    >
                      Mark Notice
                    </Button>
                  </div>
                </div>

                {/* Checkout + Deposit Settlement */}
                <div className="space-y-2.5 border-t border-slate-100 pt-3">
                  <p className="text-xs font-semibold uppercase tracking-wide text-slate-500">
                    Check Out &amp; Deposit Settlement
                  </p>
                  <div className="grid grid-cols-2 gap-2.5">
                    <Input
                      type="date"
                      value={checkOutDate}
                      onChange={(e) => setCheckOutDate(e.target.value)}
                    />
                    <Input
                      type="number"
                      min={0}
                      max={depositVal}
                      placeholder="Deduction (₹)"
                      value={deductionAmount}
                      onChange={(e) => setDeductionAmount(e.target.value)}
                    />
                  </div>
                  <Input
                    placeholder="Settlement notes (optional)"
                    value={settlementNotes}
                    onChange={(e) => setSettlementNotes(e.target.value)}
                  />
                  <div className="flex items-center justify-between pt-1">
                    <span className="text-xs text-slate-600">
                      Net Deposit Refund:{" "}
                      <strong className="text-slate-900">
                        {formatInr(previewRefund)}
                      </strong>
                    </span>
                    <Button
                      type="button"
                      disabled={submitting}
                      onClick={handleCheckout}
                    >
                      {submitting ? "Processing..." : "Confirm Check Out"}
                    </Button>
                  </div>
                </div>
              </div>
            ) : availableBeds.length === 0 ? (
              <p className="text-sm text-slate-600">
                No vacant beds available right now. Add rooms/beds on the{" "}
                <Link to="/rooms" className="text-[#0D9488] underline">
                  Rooms page
                </Link>
                .
              </p>
            ) : (
              <form className="space-y-3" onSubmit={handleAllocate}>
                <select
                  className="flex h-11 w-full rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-900"
                  value={bedId}
                  onChange={(e) => {
                    setBedId(e.target.value)
                    const match = availableBeds.find(
                      (b) => b.id === e.target.value
                    )
                    if (match) setMonthlyRent(String(match.baseRent))
                  }}
                >
                  {availableBeds.map((b) => (
                    <option key={b.id} value={b.id}>
                      {b.label}
                    </option>
                  ))}
                </select>
                <div className="grid grid-cols-2 gap-3">
                  <Input
                    type="number"
                    min={0}
                    placeholder="Monthly rent (₹)"
                    value={monthlyRent}
                    onChange={(e) => setMonthlyRent(e.target.value)}
                    required
                  />
                  <Input
                    type="number"
                    min={0}
                    placeholder="Deposit (₹)"
                    value={securityDeposit}
                    onChange={(e) => setSecurityDeposit(e.target.value)}
                    required
                  />
                </div>
                <Input
                  type="date"
                  value={checkInDate}
                  onChange={(e) => setCheckInDate(e.target.value)}
                  required
                />
                <Button
                  type="submit"
                  size="lg"
                  className="w-full"
                  disabled={submitting}
                >
                  {submitting ? "Assigning..." : "Assign Bed"}
                </Button>
              </form>
            )}
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
