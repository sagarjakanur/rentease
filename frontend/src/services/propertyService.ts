import { apiRequest } from "@/services/apiClient"

export type PropertyType = "PG" | "HOSTEL" | "RENTAL"
export type BedStatus = "AVAILABLE" | "OCCUPIED" | "MAINTENANCE"

export interface PropertyItem {
  id: string
  name: string
  address: string
  city: string
  propertyType: PropertyType
  active: boolean
}

export interface BedItem {
  id: string
  roomId: string
  bedCode: string
  status: BedStatus
}

export interface RoomItem {
  id: string
  propertyId: string
  propertyName: string
  roomNumber: string
  floor: number
  sharingCapacity: number
  baseRent: number
  beds: BedItem[]
}

export async function fetchProperties(): Promise<PropertyItem[]> {
  const res = await apiRequest<PropertyItem[]>("/properties")
  return res.data
}

export async function createProperty(payload: {
  name: string
  address: string
  city: string
  propertyType: PropertyType
}): Promise<PropertyItem> {
  const res = await apiRequest<PropertyItem>("/properties", {
    method: "POST",
    body: JSON.stringify(payload),
  })
  return res.data
}

export async function togglePropertyActive(
  propertyId: string
): Promise<PropertyItem> {
  const res = await apiRequest<PropertyItem>(
    `/properties/${propertyId}/toggle-active`,
    { method: "PATCH" }
  )
  return res.data
}

export async function fetchRooms(propertyId?: string): Promise<RoomItem[]> {
  const query = propertyId ? `?propertyId=${encodeURIComponent(propertyId)}` : ""
  const res = await apiRequest<RoomItem[]>(`/rooms${query}`)
  return res.data
}

export async function createRoom(payload: {
  propertyId: string
  roomNumber: string
  floor: number
  sharingCapacity: number
  baseRent: number
  autoCreateBeds: boolean
}): Promise<RoomItem> {
  const res = await apiRequest<RoomItem>("/rooms", {
    method: "POST",
    body: JSON.stringify(payload),
  })
  return res.data
}

export async function updateBedStatus(
  bedId: string,
  status: BedStatus
): Promise<BedItem> {
  const res = await apiRequest<BedItem>(`/beds/${bedId}/status`, {
    method: "PATCH",
    body: JSON.stringify({ status }),
  })
  return res.data
}
