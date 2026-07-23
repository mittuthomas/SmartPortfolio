/**
 * Shared formatting utilities
 */

export function formatCurrency(value, currency = 'USD') {
  if (value == null) return '—'
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency,
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(value)
}

export function formatPercent(value, decimals = 2) {
  if (value == null) return '—'
  const num = parseFloat(value)
  const sign = num >= 0 ? '+' : ''
  return `${sign}${num.toFixed(decimals)}%`
}

export function formatNumber(value, decimals = 2) {
  if (value == null) return '—'
  return new Intl.NumberFormat('en-US', {
    minimumFractionDigits: 0,
    maximumFractionDigits: decimals,
  }).format(value)
}

export function formatDate(dateStr) {
  if (!dateStr) return '—'
  return new Intl.DateTimeFormat('en-US', {
    year: 'numeric', month: 'short', day: 'numeric',
  }).format(new Date(dateStr))
}

export function isPositive(value) {
  return parseFloat(value) >= 0
}

export const ASSET_TYPE_COLORS = {
  STOCK:       '#3b82f6',
  CRYPTO:      '#f59e0b',
  ETF:         '#10b981',
  BOND:        '#8b5cf6',
  MUTUAL_FUND: '#ec4899',
  REAL_ESTATE: '#f97316',
  CASH:        '#6b7280',
  COMMODITY:   '#84cc16',
  OTHER:       '#06b6d4',
}

export const ASSET_TYPE_LABELS = {
  STOCK:       'Stocks',
  CRYPTO:      'Crypto',
  ETF:         'ETFs',
  BOND:        'Bonds',
  MUTUAL_FUND: 'Mutual Funds',
  REAL_ESTATE: 'Real Estate',
  CASH:        'Cash',
  COMMODITY:   'Commodities',
  OTHER:       'Other',
}

export const PORTFOLIO_TYPE_LABELS = {
  GENERAL:    'General',
  RETIREMENT: 'Retirement',
  EDUCATION:  'Education',
  EMERGENCY:  'Emergency',
  GROWTH:     'Growth',
  INCOME:     'Income',
}

export const TRANSACTION_TYPE_LABELS = {
  BUY:        'Buy',
  SELL:       'Sell',
  DIVIDEND:   'Dividend',
  DEPOSIT:    'Deposit',
  WITHDRAWAL: 'Withdrawal',
  TRANSFER:   'Transfer',
}

export const TRANSACTION_TYPE_COLORS = {
  BUY:        'badge-blue',
  SELL:       'badge-red',
  DIVIDEND:   'badge-green',
  DEPOSIT:    'badge-green',
  WITHDRAWAL: 'badge-red',
  TRANSFER:   'badge-blue',
}
