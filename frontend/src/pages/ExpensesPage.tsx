import { useEffect, useState, type FormEvent } from "react"
import { Download, Receipt } from "lucide-react"
import { EmptyState } from "@/components/EmptyState"
import { PageHeader } from "@/components/PageHeader"
import { StatusBadge } from "@/components/StatusBadge"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import {
  createExpense,
  fetchExpenses,
  type ExpenseCategory,
  type ExpenseItem,
} from "@/services/operationsService"
import { fetchProperties, type PropertyItem } from "@/services/propertyService"
import { exportToCsv } from "@/utils/csvExport"
import { formatInr } from "@/utils/formatCurrency"

const categories: ExpenseCategory[] = [
  "ELECTRICITY",
  "WATER",
  "INTERNET",
  "SALARY",
  "MAINTENANCE",
  "OTHER",
]

export function ExpensesPage() {
  const [expenses, setExpenses] = useState<ExpenseItem[]>([])
  const [properties, setProperties] = useState<PropertyItem[]>([])
  const [propertyId, setPropertyId] = useState("")
  const [category, setCategory] = useState<ExpenseCategory>("ELECTRICITY")
  const [amount, setAmount] = useState("")
  const [expenseDate, setExpenseDate] = useState(
    () => new Date().toISOString().split("T")[0]
  )
  const [description, setDescription] = useState("")
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    Promise.all([fetchExpenses(), fetchProperties()])
      .then(([expList, propList]) => {
        setExpenses(expList)
        setProperties(propList)
      })
      .catch((err) =>
        setError(
          err instanceof Error ? err.message : "Failed to load expenses"
        )
      )
  }, [])

  async function handleCreate(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      const created = await createExpense({
        propertyId: propertyId || undefined,
        category,
        amount: Number(amount),
        expenseDate,
        description,
      })
      setExpenses((prev) => [created, ...prev])
      setAmount("")
      setDescription("")
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Unable to record expense"
      )
    } finally {
      setSubmitting(false)
    }
  }

  function handleExportCsv() {
    exportToCsv(
      "rentease-expenses.csv",
      ["Date", "Property", "Category", "Description", "Amount"],
      expenses.map((e) => [
        e.expenseDate,
        e.propertyName,
        e.category,
        e.description,
        e.amount,
      ])
    )
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Expenses"
        subtitle="Track electricity, water, Wi-Fi, salaries, and repair bills."
        actions={
          expenses.length > 0 ? (
            <Button variant="outline" size="sm" onClick={handleExportCsv}>
              <Download className="h-4 w-4" />
              Export CSV
            </Button>
          ) : undefined
        }
      />

      {error ? (
        <div className="rounded-lg border border-red-200 bg-red-50 px-3 py-2 text-sm text-red-700">
          {error}
        </div>
      ) : null}

      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="lg:col-span-1">
          <CardHeader>
            <CardTitle>Record Expense</CardTitle>
          </CardHeader>
          <CardContent>
            <form className="space-y-3" onSubmit={handleCreate}>
              <select
                className="flex h-11 w-full rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-900"
                value={propertyId}
                onChange={(e) => setPropertyId(e.target.value)}
              >
                <option value="">All Properties</option>
                {properties.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.name}
                  </option>
                ))}
              </select>

              <select
                className="flex h-11 w-full rounded-lg border border-slate-300 bg-white px-3 text-sm text-slate-900"
                value={category}
                onChange={(e) =>
                  setCategory(e.target.value as ExpenseCategory)
                }
              >
                {categories.map((c) => (
                  <option key={c} value={c}>
                    {c}
                  </option>
                ))}
              </select>

              <Input
                type="number"
                min={1}
                step="0.01"
                placeholder="Amount (₹)"
                value={amount}
                onChange={(e) => setAmount(e.target.value)}
                required
              />
              <Input
                type="date"
                value={expenseDate}
                onChange={(e) => setExpenseDate(e.target.value)}
                required
              />
              <Input
                placeholder="Description (e.g. Monthly power bill)"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                required
              />
              <Button
                type="submit"
                size="lg"
                className="w-full"
                disabled={submitting}
              >
                {submitting ? "Saving..." : "Save Expense"}
              </Button>
            </form>
          </CardContent>
        </Card>

        <div className="lg:col-span-2 space-y-3">
          {expenses.length === 0 ? (
            <EmptyState
              icon={Receipt}
              title="No expenses recorded yet"
              description="Log property bills and repairs on the left to see net income in Reports."
            />
          ) : (
            expenses.map((expense) => (
              <Card key={expense.id}>
                <CardContent className="flex items-center justify-between gap-3 p-5">
                  <div>
                    <div className="flex items-center gap-2">
                      <StatusBadge label={expense.category} tone="neutral" />
                      <span className="text-xs text-slate-500">
                        {expense.propertyName} · {expense.expenseDate}
                      </span>
                    </div>
                    <p className="mt-1.5 text-sm font-medium text-slate-900">
                      {expense.description}
                    </p>
                  </div>
                  <p className="text-base font-bold text-slate-900">
                    {formatInr(expense.amount)}
                  </p>
                </CardContent>
              </Card>
            ))
          )}
        </div>
      </div>
    </div>
  )
}
