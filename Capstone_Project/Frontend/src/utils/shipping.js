export function estimateShippingCharge(subtotal) {
  const amount = Number(subtotal)

  if (!Number.isFinite(amount) || amount < 0) {
    throw new Error('Invalid cart subtotal.')
  }

  if (amount === 0) {
    return 0
  }

  return amount >= 500 ? 0 : 49
}