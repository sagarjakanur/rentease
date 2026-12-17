/**
 * Format numeric amounts in Indian Rupee (INR) notation (e.g., ₹2,16,000).
 */
export function formatInr(amount: number): string {
  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    maximumFractionDigits: 0,
  }).format(amount)
}
