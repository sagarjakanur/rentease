import { type LucideIcon } from "lucide-react"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"

interface PlaceholderPageProps {
  title: string
  subtitle: string
  dayLabel: string
  icon: LucideIcon
}

export function PlaceholderPage({
  title,
  subtitle,
  dayLabel,
  icon,
}: PlaceholderPageProps) {
  return (
    <div className="space-y-6">
      <PageHeader
        title={title}
        subtitle={subtitle}
        actions={<StatusBadge label={dayLabel} tone="vacant" />}
      />
      <EmptyState
        icon={icon}
        title={`${title} module coming in ${dayLabel}`}
        description="The responsive navigation and route structure are ready. Backend APIs and interactive forms for this screen will be added in its scheduled phase."
      />
    </div>
  )
}
