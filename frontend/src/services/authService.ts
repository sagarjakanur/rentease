import { apiRequest } from "@/services/apiClient"

export interface UserSummary {
  id: string
  fullName: string
  email: string
  phone: string
  role: "OWNER" | "MANAGER" | "RESIDENT" | "SUPER_ADMIN"
  organizationId: string | null
  organizationName: string | null
}

export interface AuthData {
  accessToken: string
  tokenType: string
  user: UserSummary
}

export interface RegisterBusinessPayload {
  businessName: string
  fullName: string
  phone: string
  email: string
  password: string
}

export interface LoginPayload {
  email: string
  password: string
}

export async function registerBusiness(
  payload: RegisterBusinessPayload
): Promise<AuthData> {
  const response = await apiRequest<AuthData>("/auth/register", {
    method: "POST",
    body: JSON.stringify(payload),
  })
  return response.data
}

export async function login(payload: LoginPayload): Promise<AuthData> {
  const response = await apiRequest<AuthData>("/auth/login", {
    method: "POST",
    body: JSON.stringify(payload),
  })
  return response.data
}

export async function fetchCurrentUser(): Promise<UserSummary> {
  const response = await apiRequest<UserSummary>("/auth/me")
  return response.data
}
