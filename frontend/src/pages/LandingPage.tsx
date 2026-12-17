import { BedDouble, CheckCircle2, IndianRupee, Shield } from "lucide-react"
import { Link } from "react-router-dom"
import { Button } from "@/components/ui/button"
import { Card, CardContent } from "@/components/ui/card"

const highlights = [
  {
    icon: BedDouble,
    title: "Bed & Room Tracking",
    description:
      "See occupied and vacant beds across every PG building in seconds.",
  },
  {
    icon: IndianRupee,
    title: "Simple Rent & UPI",
    description:
      "Track pending rent, collect via your own UPI, and generate PDF receipts.",
  },
  {
    icon: Shield,
    title: "Built for PG Owners",
    description:
      "Large buttons, clear numbers, and mobile-first screens—no Excel needed.",
  },
]

export function LandingPage() {
  return (
    <div className="mx-auto max-w-6xl px-4 py-12 sm:px-6 sm:py-16 space-y-12">
      <section className="mx-auto max-w-2xl text-center space-y-5">
        <span className="inline-flex items-center gap-1.5 rounded-full border border-teal-200 bg-teal-50 px-3 py-1 text-xs font-medium text-[#0D9488]">
          <CheckCircle2 className="h-3.5 w-3.5" />
          Made for Indian PG &amp; Hostel Owners
        </span>
        <h1 className="text-3xl font-bold tracking-tight text-slate-900 sm:text-5xl">
          Property management made simple.
        </h1>
        <p className="text-base text-slate-600 sm:text-lg">
          Manage rooms, beds, residents, monthly rent, and complaints from your
          phone or laptop—without complicated menus or spreadsheets.
        </p>
        <div className="flex flex-col sm:flex-row items-center justify-center gap-3 pt-2">
          <Link to="/register" className="w-full sm:w-auto">
            <Button size="lg" className="w-full sm:w-auto">
              Register Your PG Free
            </Button>
          </Link>
          <Link to="/login" className="w-full sm:w-auto">
            <Button variant="outline" size="lg" className="w-full sm:w-auto">
              Owner Login
            </Button>
          </Link>
        </div>
      </section>

      <section className="grid gap-4 sm:grid-cols-3">
        {highlights.map((item) => {
          const Icon = item.icon
          return (
            <Card key={item.title}>
              <CardContent className="pt-6 space-y-2.5">
                <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-teal-50 text-[#0D9488]">
                  <Icon className="h-5 w-5" />
                </div>
                <h2 className="text-base font-semibold text-slate-900">
                  {item.title}
                </h2>
                <p className="text-sm text-slate-600">{item.description}</p>
              </CardContent>
            </Card>
          )
        })}
      </section>
    </div>
  )
}
