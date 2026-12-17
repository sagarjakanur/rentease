import { type LucideIcon } from "lucide-react"
import { Card } from "@/components/ui/card"
import { cn } from "@/lib/utils"

export type KpiTone = "default" | "paid" | "pending" | "vacant"

const iconBgStyles: Record<KpiTone, string> = {
  default: "bg-teal-50 text-[#0D9488]",
  paid: "bg-emerald-50 text-emerald-600",
  pending: "bg-red-50 text-red-600",
  vacant: "bg-blue-50 text-blue-600",
}

const valueStyles: Record<KpiTone, string> = {
  default: "text-slate-900",
  paid: "text-emerald-700",
  pending: "text-red-600",
  vacant: "text-blue-700",
}

interface KpiCardProps {
  title: string
  value: string | number
  subtitle?: string
  icon?: LucideIcon
  tone?: KpiTone
}

export function KpiCard({
  title,
  value,
  subtitle,
  icon: Icon,
  tone = "default",
}: KpiCardProps) {
  return (
    <Card className="p-4 sm:p-5">
      <div className="flex items-start justify-between gap-3">
        <div className="space-y-1">
          <p className="text-xs font-medium uppercase tracking-wide text-slate-500">
            {title}
          </p>
          <p className={cn("text-2xl font-bold tracking-tight", valueStyles[tone])}>
            {value}
          </p>
          {subtitle ? (
            <p className="text-xs text-slate-500">{subtitle}</p>
          ) : null}
        </div>
        {Icon ? (
          <div
            className={cn(
              "flex h-10 w-10 shrink-0 items-center justify-center rounded-xl",
              iconBgStyles[tone]
            )}
          >
            <Icon className="h-5 w-5" />
          </div>
        ) : null}
      </div>
    </Card>
  )
}
