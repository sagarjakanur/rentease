import { Check } from "lucide-react"
import { Link } from "react-router-dom"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"

const mvpFeatures = [
  "Unlimited properties, rooms, and beds",
  "Resident onboarding & checkout tracking",
  "Monthly rent status & WhatsApp reminder links",
  "Manual UPI verification & PDF rent receipts",
  "Maintenance complaints & expense log",
]

export function PricingPage() {
  return (
    <div className="mx-auto max-w-3xl px-4 py-12 sm:px-6 space-y-8">
      <div className="text-center space-y-2">
        <h1 className="text-3xl font-bold tracking-tight text-slate-900">
          Simple MVP Pricing
        </h1>
        <p className="text-sm text-slate-600">
          Start free while validating RentEase with your PG properties.
        </p>
      </div>

      <Card className="border-2 border-[#0D9488]">
        <CardHeader>
          <CardTitle className="flex items-baseline justify-between">
            <span className="text-lg">Starter PG Plan</span>
            <span className="text-2xl font-bold text-[#0D9488]">₹0 / month</span>
          </CardTitle>
        </CardHeader>
        <CardContent className="space-y-5">
          <ul className="space-y-2.5">
            {mvpFeatures.map((feature) => (
              <li
                key={feature}
                className="flex items-center gap-2.5 text-sm text-slate-700"
              >
                <Check className="h-4 w-4 shrink-0 text-[#0D9488]" />
                <span>{feature}</span>
              </li>
            ))}
          </ul>
          <Link to="/register" className="block">
            <Button size="lg" className="w-full">
              Create Free Account
            </Button>
          </Link>
        </CardContent>
      </Card>
    </div>
  )
}
