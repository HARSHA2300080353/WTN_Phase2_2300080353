export function statusLabel(status) {
  return String(status || 'Unknown')
    .toLowerCase()
    .replaceAll('_', ' ')
}

export function orderDate(value) {
  if (!value) return 'Unavailable'

  const date = new Date(value)

  if (Number.isNaN(date.getTime())) {
    return 'Unavailable'
  }

  return new Intl.DateTimeFormat('en-IN', {
    day: 'numeric',
    month: 'long',
    year: 'numeric'
  }).format(date)
}
