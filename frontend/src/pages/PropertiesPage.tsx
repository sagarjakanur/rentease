import { useEffect, useState, type FormEvent } from "react"
import { Building } from "lucide-react"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import {
  createProperty,
  fetchProperties,
  togglePropertyActive,
  type PropertyItem,
  type PropertyType,
} from "@/services/propertyService"

export function PropertiesPage() {
  const [properties, setProperties] = useState<PropertyItem[]>([])
  const [name, setName] = useState("")
  const [address, setAddress] = useState("")
  const [city, setCity] = useState("")
  const [propertyType, setPropertyType] = useState<PropertyType>("PG")
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchProperties()
      .then(setProperties)
      .catch((err) =>
        setError(
          err instanceof Error ? err.message : "Failed to load properties"
        )
      )
  }, [])

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      const created = await createProperty({
        name,
        address,
        city,
        propertyType,
      })
      setProperties((prev) => [created, ...prev])
      setName("")
      setAddress("")
      setCity("")
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Unable to create property"
      )
    } finally {
      setSubmitting(false)
    }
  }

  async function handleToggle(propertyId: string) {
    try {
      const updated = await togglePropertyActive(propertyId)
      setProperties((prev) =>
        prev.map((p) => (p.id === propertyId ? updated : p))
      )
    } catch (err) {
      setError(err instanceof Error ? err.message : "Unable to update status")
    }
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Properties"
        subtitle="Add and manage your PG, hostel, or rental buildings."
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-1">
          <CardHeader>
            <CardTitle>Add Property</CardTitle>
          </CardHeader>
          <CardContent>
            <form className="space-y-3.5" onSubmit={handleCreate}>
              <Input
                placeholder="Property name (e.g. Block A)"
                value={name}
                onChange={(e) => setName(e.target.value)}
                required
              />
              <Input
                placeholder="Full address"
                value={address}
                onChange={(e) => setAddress(e.target.value)}
                required
              />
              <Input
                placeholder="City (e.g. Bengaluru)"
                value={city}
                onChange={(e) => setCity(e.target.value)}
                required
              />
              <select
                className="flex h-11 w-full rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-900"
                value={propertyType}
                onChange={(e) =>
                  setPropertyType(e.target.value as PropertyType)
                }
              >
                <option value="PG">PG</option>
                <option value="HOSTEL">Hostel</option>
                <option value="RENTAL">Rental</option>
              </select>
              <Button
                type="submit"
                size="lg"
                className="w-full"
                disabled={submitting}
              >
                {submitting ? "Adding..." : "Add Property"}
              </Button>
            </form>
          </CardContent>
        </Card>

        <div className="lg:col-span-2 space-y-3">
          {properties.length === 0 ? (
            <EmptyState
              icon={Building}
              title="No properties added yet"
              description="Add your first PG building on the left to start creating rooms and beds."
            />
          ) : (
            properties.map((property) => (
              <Card key={property.id}>
                <CardContent className="flex flex-col gap-3 p-5 sm:flex-row sm:items-center sm:justify-between">
                  <div>
                    <div className="flex items-center gap-2">
                      <h3 className="text-base font-semibold text-slate-900">
                        {property.name}
                      </h3>
                      <StatusBadge label={property.propertyType} tone="vacant" />
                    </div>
                    <p className="mt-1 text-sm text-slate-600">
                      {property.address}, {property.city}
                    </p>
                  </div>
                  <div className="flex items-center gap-2">
                    <StatusBadge
                      label={property.active ? "Active" : "Archived"}
                      tone={property.active ? "paid" : "neutral"}
                    />
                    <Button
                      variant="outline"
                      size="sm"
                      type="button"
                      onClick={() => handleToggle(property.id)}
                    >
                      {property.active ? "Archive" : "Activate"}
                    </Button>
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
