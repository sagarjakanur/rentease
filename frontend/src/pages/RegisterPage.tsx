import { useState, type FormEvent } from "react"
import { Link, useNavigate } from "react-router-dom"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { getDefaultRouteForRole, useAuth } from "@/hooks/useAuth"
import { useSlowRequestNotice } from "@/hooks/useSlowRequestNotice"
import { registerBusiness } from "@/services/authService"

export function RegisterPage() {
  const navigate = useNavigate()
  const { setSession } = useAuth()
  const [businessName, setBusinessName] = useState("")
  const [fullName, setFullName] = useState("")
  const [phone, setPhone] = useState("")
  const [email, setEmail] = useState("")
  const [password, setPassword] = useState("")
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)
  const slowNotice = useSlowRequestNotice(submitting)

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setSubmitting(true)

    try {
      const authData = await registerBusiness({
        businessName,
        fullName,
        phone,
        email,
        password,
      })
      setSession(authData)
      navigate(getDefaultRouteForRole(authData.user.role), { replace: true })
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Unable to create account"
      )
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="mx-auto max-w-md px-4 py-10">
      <Card>
        <CardHeader>
          <CardTitle className="text-xl">Register your PG Business</CardTitle>
          <p className="text-sm text-slate-600">
            Create your owner account to start managing rooms and rent.
          </p>
        </CardHeader>
        <CardContent>
          <form className="space-y-4" onSubmit={handleSubmit}>
            {error ? (
              <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
                {error}
              </div>
            ) : null}

            <div className="space-y-1.5">
              <label
                htmlFor="reg-business"
                className="text-sm font-medium text-slate-700"
              >
                PG / Hostel Name
              </label>
              <Input
                id="reg-business"
                value={businessName}
                onChange={(e) => setBusinessName(e.target.value)}
                placeholder="Sri Sai Men's PG"
                required
              />
            </div>

            <div className="space-y-1.5">
              <label
                htmlFor="reg-owner"
                className="text-sm font-medium text-slate-700"
              >
                Owner Full Name
              </label>
              <Input
                id="reg-owner"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                placeholder="Ramesh Kumar"
                required
              />
            </div>

            <div className="space-y-1.5">
              <label
                htmlFor="reg-phone"
                className="text-sm font-medium text-slate-700"
              >
                Mobile Number
              </label>
              <Input
                id="reg-phone"
                type="tel"
                value={phone}
                onChange={(e) => setPhone(e.target.value)}
                placeholder="9876543210"
                minLength={10}
                required
              />
            </div>

            <div className="space-y-1.5">
              <label
                htmlFor="reg-email"
                className="text-sm font-medium text-slate-700"
              >
                Email
              </label>
              <Input
                id="reg-email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="owner@example.com"
                required
              />
            </div>

            <div className="space-y-1.5">
              <label
                htmlFor="reg-password"
                className="text-sm font-medium text-slate-700"
              >
                Password
              </label>
              <Input
                id="reg-password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Minimum 8 characters"
                minLength={8}
                required
              />
            </div>

            <Button
              type="submit"
              size="lg"
              className="w-full"
              disabled={submitting}
            >
              {submitting ? "Creating account..." : "Create Business Account"}
            </Button>

            {slowNotice ? (
              <p className="text-center text-xs text-slate-600">
                Waking up the backend server — first request after idle can take
                up to 50 seconds.
              </p>
            ) : null}

            <p className="text-center text-sm text-slate-600">
              Already registered?{" "}
              <Link
                to="/login"
                className="font-medium text-[#0D9488] hover:underline"
              >
                Sign in
              </Link>
            </p>
          </form>
        </CardContent>
      </Card>
    </div>
  )
}
