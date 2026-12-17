import {
  createContext,
  useContext,
  useEffect,
  useState,
  type ReactNode,
} from "react"
import {
  clearAuthToken,
  getAuthToken,
  setAuthToken,
} from "@/services/apiClient"
import {
  fetchCurrentUser,
  type AuthData,
  type UserSummary,
} from "@/services/authService"

interface AuthContextValue {
  user: UserSummary | null
  loading: boolean
  setSession: (authData: AuthData) => void
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

export function getDefaultRouteForRole(role: string): string {
  if (role === "RESIDENT") {
    return "/resident/dashboard"
  }
  if (role === "SUPER_ADMIN") {
    return "/admin"
  }
  return "/dashboard"
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserSummary | null>(null)
  const [loading, setLoading] = useState<boolean>(() => Boolean(getAuthToken()))

  useEffect(() => {
    const token = getAuthToken()
    if (!token) {
      return
    }

    let cancelled = false
    fetchCurrentUser()
      .then((currentUser) => {
        if (!cancelled) {
          setUser(currentUser)
        }
      })
      .catch(() => {
        if (!cancelled) {
          clearAuthToken()
          setUser(null)
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false)
        }
      })

    return () => {
      cancelled = true
    }
  }, [])

  function setSession(authData: AuthData) {
    setAuthToken(authData.accessToken)
    setUser(authData.user)
  }

  function logout() {
    clearAuthToken()
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, loading, setSession, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error("useAuth must be used within AuthProvider")
  }
  return context
}
