import { useEffect, useState } from "react"

/**
 * Returns true once an in-flight request lasts longer than the delay threshold
 * (useful on free hosting tiers during cold starts).
 */
export function useSlowRequestNotice(active: boolean, delayMs = 4000): boolean {
  const [isSlow, setIsSlow] = useState(false)

  useEffect(() => {
    if (!active) {
      setIsSlow(false)
      return
    }
    const timer = window.setTimeout(() => setIsSlow(true), delayMs)
    return () => window.clearTimeout(timer)
  }, [active, delayMs])

  return isSlow
}
