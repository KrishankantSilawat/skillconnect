const CATEGORY_COLORS = ['#0E7C86', '#7A4EAB', '#C2571A', '#2F6F3E', '#2B5FA8', '#A63A5B'];

// The same category always gets the same colour.
export function categoryColor(category = '') {
  let hash = 0;
  for (const ch of category.toLowerCase()) hash = (hash * 31 + ch.charCodeAt(0)) >>> 0;
  return CATEGORY_COLORS[hash % CATEGORY_COLORS.length];
}

export function formatFee(fee) {
  const amount = Number(fee);
  return amount === 0 ? 'Free' : `₹${amount.toLocaleString('en-IN')}`;
}

export function formatDate(iso) {
  return new Date(iso).toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
}
