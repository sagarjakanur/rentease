import { useEffect, useState } from "react"
import { Bell } from "lucide-react"
import {
  fetchNotifications,
  markAllNotificationsRead,
  markNotificationRead,
  type NotificationItem,
} from "@/services/operationsService"

export function NotificationBell() {
  const [open, setOpen] = useState(false)
  const [items, setItems] = useState<NotificationItem[]>([])

  useEffect(() => {
    fetchNotifications()
      .then(setItems)
      .catch(() => {})
  }, [])

  const unreadCount = items.filter((i) => !i.read).length

  async function handleReadOne(item: NotificationItem) {
    if (item.read) return
    try {
      const updated = await markNotificationRead(item.id)
      setItems((prev) => prev.map((n) => (n.id === item.id ? updated : n)))
    } catch {
      // Ignore transient read error
    }
  }

  async function handleReadAll() {
    try {
      await markAllNotificationsRead()
      setItems((prev) => prev.map((n) => ({ ...n, read: true })))
    } catch {
      // Ignore transient read error
    }
  }

  return (
    <div className="relative">
      <button
        type="button"
        aria-label="Notifications"
        onClick={() => setOpen((prev) => !prev)}
        className="relative flex h-9 w-9 items-center justify-center rounded-lg border border-slate-200 bg-white text-slate-700 hover:bg-slate-50"
      >
        <Bell className="h-4 w-4" />
        {unreadCount > 0 ? (
          <span className="absolute -right-1 -top-1 flex h-4 min-w-[16px] items-center justify-center rounded-full bg-red-600 px-1 text-[10px] font-bold text-white">
            {unreadCount}
          </span>
        ) : null}
      </button>

      {open ? (
        <div className="absolute right-0 mt-2 w-80 rounded-2xl border border-slate-200 bg-white p-3 shadow-lg z-40">
          <div className="flex items-center justify-between border-b border-slate-100 pb-2">
            <span className="text-xs font-semibold uppercase tracking-wide text-slate-500">
              Notifications
            </span>
            {unreadCount > 0 ? (
              <button
                type="button"
                onClick={handleReadAll}
                className="text-xs font-medium text-[#0D9488] hover:underline"
              >
                Mark all read
              </button>
            ) : null}
          </div>

          <div className="mt-2 max-h-72 overflow-y-auto divide-y divide-slate-100">
            {items.length === 0 ? (
              <p className="py-6 text-center text-xs text-slate-500">
                No notifications yet.
              </p>
            ) : (
              items.map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => handleReadOne(item)}
                  className={`w-full py-2.5 text-left ${
                    item.read ? "opacity-65" : "font-medium"
                  }`}
                >
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs font-semibold text-slate-900">
                      {item.title}
                    </span>
                    {!item.read ? (
                      <span className="h-2 w-2 shrink-0 rounded-full bg-[#0D9488]" />
                    ) : null}
                  </div>
                  <p className="mt-0.5 text-xs text-slate-600">
                    {item.message}
                  </p>
                </button>
              ))
            )}
          </div>
        </div>
      ) : null}
    </div>
  )
}
