import { useEffect, useState, type FormEvent } from "react"
import { BedDouble } from "lucide-react"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge, type StatusTone } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import {
  createRoom,
  fetchProperties,
  fetchRooms,
  updateBedStatus,
  type BedStatus,
  type PropertyItem,
  type RoomItem,
} from "@/services/propertyService"
import { formatInr } from "@/utils/formatCurrency"

function bedTone(status: BedStatus): StatusTone {
  if (status === "AVAILABLE") return "vacant"
  if (status === "OCCUPIED") return "paid"
  return "pending"
}

export function RoomsPage() {
  const [properties, setProperties] = useState<PropertyItem[]>([])
  const [rooms, setRooms] = useState<RoomItem[]>([])
  const [selectedPropertyId, setSelectedPropertyId] = useState("")
  const [roomNumber, setRoomNumber] = useState("")
  const [floor, setFloor] = useState("1")
  const [sharingCapacity, setSharingCapacity] = useState("2")
  const [baseRent, setBaseRent] = useState("8000")
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    Promise.all([fetchProperties(), fetchRooms()])
      .then(([propList, roomList]) => {
        setProperties(propList)
        setRooms(roomList)
        if (propList.length > 0) {
          setSelectedPropertyId(propList[0].id)
        }
      })
      .catch((err) =>
        setError(err instanceof Error ? err.message : "Failed to load rooms")
      )
  }, [])

  async function handleCreateRoom(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    if (!selectedPropertyId) return
    setError(null)
    setSubmitting(true)
    try {
      const created = await createRoom({
        propertyId: selectedPropertyId,
        roomNumber,
        floor: Number(floor),
        sharingCapacity: Number(sharingCapacity),
        baseRent: Number(baseRent),
        autoCreateBeds: true,
      })
      setRooms((prev) => [...prev, created])
      setRoomNumber("")
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to create room")
    } finally {
      setSubmitting(false)
    }
  }

  async function handleToggleMaintenance(bedId: string, current: BedStatus) {
    if (current === "OCCUPIED") return
    const next: BedStatus =
      current === "AVAILABLE" ? "MAINTENANCE" : "AVAILABLE"
    setError(null)
    try {
      const updated = await updateBedStatus(bedId, next)
      setRooms((prev) =>
        prev.map((room) => ({
          ...room,
          beds: room.beds.map((b) => (b.id === bedId ? updated : b)),
        }))
      )
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to update bed")
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Rooms & Beds"
        subtitle="Manage sharing rooms and tap vacant beds to toggle maintenance."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-1">
          <CardHeader>
            <CardTitle>Add Room &amp; Beds</CardTitle>
          </CardHeader>
          <CardContent>
            {properties.length === 0 ? (
              <p className="text-sm text-slate-600">
                Create a property first before adding rooms.
              </p>
            ) : (
              <form className="space-y-3.5" onSubmit={handleCreateRoom}>
                <select
                  className="flex h-11 w-full rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-900"
                  value={selectedPropertyId}
                  onChange={(e) => setSelectedPropertyId(e.target.value)}
                >
                  {properties.map((p) => (
                    <option key={p.id} value={p.id}>
                      {p.name}
                    </option>
                  ))}
                </select>
                <Input
                  placeholder="Room number (e.g. 101)"
                  value={roomNumber}
                  onChange={(e) => setRoomNumber(e.target.value)}
                  required
                />
                <div className="grid grid-cols-2 gap-3">
                  <Input
                    type="number"
                    placeholder="Floor"
                    value={floor}
                    onChange={(e) => setFloor(e.target.value)}
                    required
                  />
                  <Input
                    type="number"
                    min={1}
                    placeholder="Beds"
                    value={sharingCapacity}
                    onChange={(e) => setSharingCapacity(e.target.value)}
                    required
                  />
                </div>
                <Input
                  type="number"
                  min={0}
                  placeholder="Monthly rent per bed (₹)"
                  value={baseRent}
                  onChange={(e) => setBaseRent(e.target.value)}
                  required
                />
                <Button
                  type="submit"
                  size="lg"
                  className="w-full"
                  disabled={submitting}
                >
                  {submitting ? "Creating..." : "Create Room & Beds"}
                </Button>
              </form>
            )}
          </CardContent>
        </Card>

        <div className="lg:col-span-2 space-y-4">
          {rooms.length === 0 ? (
            <EmptyState
              icon={BedDouble}
              title="No rooms created yet"
              description="Add a room to automatically generate its beds and track occupancy."
            />
          ) : (
            rooms.map((room) => (
              <Card key={room.id}>
                <CardHeader className="flex-row items-center justify-between space-y-0">
                  <div>
                    <CardTitle>
                      Room {room.roomNumber} · {room.propertyName}
                    </CardTitle>
                    <p className="mt-0.5 text-xs text-slate-500">
                      Floor {room.floor} · {room.sharingCapacity}-sharing ·{" "}
                      {formatInr(room.baseRent)}/bed
                    </p>
                  </div>
                  <StatusBadge
                    label={`${room.beds.filter((b) => b.status === "AVAILABLE").length} vacant`}
                    tone="vacant"
                  />
                </CardHeader>
                <CardContent>
                  <div className="grid grid-cols-2 gap-2.5 sm:grid-cols-4">
                    {room.beds.map((bed) => (
                      <button
                        key={bed.id}
                        type="button"
                        disabled={bed.status === "OCCUPIED"}
                        onClick={() =>
                          handleToggleMaintenance(bed.id, bed.status)
                        }
                        className="flex flex-col items-start gap-1.5 rounded-xl border border-slate-200 bg-slate-50 p-3 text-left transition hover:border-[#0D9488] disabled:cursor-default disabled:hover:border-slate-200"
                      >
                        <span className="text-sm font-semibold text-slate-900">
                          Bed {bed.bedCode}
                        </span>
                        <StatusBadge
                          label={bed.status}
                          tone={bedTone(bed.status)}
                        />
                      </button>
                    ))}
                  </div>
                </CardContent>
              </Card>
            ))
          )}
        </div>
      </div>
    </div>
  )
}
