import { useDashboard } from '../hooks/useDashboard'
import { useAuth } from '../context/AuthContext'
import StatCard from '../components/common/StatCard'
import LoadingSpinner from '../components/common/LoadingSpinner'
import PageHeader from '../components/common/PageHeader'
import { Link } from 'react-router-dom'
import {
  formatCurrency, formatPercent, formatDate, isPositive,
  ASSET_TYPE_COLORS, ASSET_TYPE_LABELS, TRANSACTION_TYPE_LABELS, TRANSACTION_TYPE_COLORS,
} from '../utils/formatters'
import {
  PieChart, Pie, Cell, Tooltip, ResponsiveContainer,
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Legend,
} from 'recharts'
import {
  Wallet, TrendingUp, TrendingDown, DollarSign,
  Briefcase, ArrowLeftRight, RefreshCw,
} from 'lucide-react'
import clsx from 'clsx'

export default function DashboardPage() {
  const { user } = useAuth()
  const { dashboard, loading, error, refetch } = useDashboard()

  if (loading) return <LoadingSpinner text="Loading dashboard…" />
  if (error)   return <div className="card text-danger-500 text-center py-10">{error}</div>
  if (!dashboard) return null

  const {
    totalPortfolioValue, totalUnrealizedPnL, totalUnrealizedPnLPercent,
    totalDividends, overallReturn, totalPortfolios, totalAssets,
    allocationByAssetType, topGainers, topLosers, recentTransactions, portfolios,
  } = dashboard

  // Pie data
  const pieData = Object.entries(allocationByAssetType || {}).map(([type, pct]) => ({
    name: ASSET_TYPE_LABELS[type] || type,
    value: parseFloat(pct),
    color: ASSET_TYPE_COLORS[type] || '#94a3b8',
  }))

  // Portfolio bar data
  const barData = (portfolios || []).map(p => ({
    name: p.name.length > 14 ? p.name.slice(0, 14) + '…' : p.name,
    Value:   parseFloat(p.totalValue    || 0),
    Cost:    parseFloat(p.totalCostBasis|| 0),
  }))

  const pnlPositive = isPositive(totalUnrealizedPnL)

  return (
    <div>
      <PageHeader
        title={`Good morning, ${user?.name?.split(' ')[0]} 👋`}
        subtitle="Here's your portfolio overview for today"
        action={
          <button onClick={refetch} className="btn-secondary flex items-center gap-2 text-sm">
            <RefreshCw size={14} /> Refresh
          </button>
        }
      />

      {/* Stat Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4 mb-6">
        <StatCard
          title="Total Portfolio Value"
          value={formatCurrency(totalPortfolioValue)}
          icon={Wallet} color="blue"
        />
        <StatCard
          title="Unrealized P&L"
          value={formatCurrency(totalUnrealizedPnL)}
          sub={formatPercent(totalUnrealizedPnLPercent)}
          trend={parseFloat(totalUnrealizedPnLPercent)}
          icon={pnlPositive ? TrendingUp : TrendingDown}
          color={pnlPositive ? 'green' : 'red'}
        />
        <StatCard
          title="Total Dividends"
          value={formatCurrency(totalDividends)}
          icon={DollarSign} color="amber"
        />
        <StatCard
          title="Overall Return"
          value={formatPercent(overallReturn)}
          sub={`${totalPortfolios} portfolios · ${totalAssets} assets`}
          trend={parseFloat(overallReturn)}
          icon={TrendingUp} color="purple"
        />
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
        {/* Asset Allocation Pie */}
        <div className="card">
          <h2 className="text-base font-semibold text-gray-900 mb-4">Asset Allocation</h2>
          {pieData.length === 0 ? (
            <p className="text-sm text-gray-400 text-center py-10">No assets yet</p>
          ) : (
            <div className="flex items-center gap-4">
              <ResponsiveContainer width="55%" height={220}>
                <PieChart>
                  <Pie data={pieData} cx="50%" cy="50%" innerRadius={55} outerRadius={90}
                       paddingAngle={3} dataKey="value">
                    {pieData.map((entry, i) => (
                      <Cell key={i} fill={entry.color} />
                    ))}
                  </Pie>
                  <Tooltip formatter={(v) => `${v.toFixed(1)}%`} />
                </PieChart>
              </ResponsiveContainer>
              <div className="flex flex-col gap-2 flex-1">
                {pieData.map((d, i) => (
                  <div key={i} className="flex items-center justify-between text-sm">
                    <div className="flex items-center gap-2">
                      <span className="w-2.5 h-2.5 rounded-full flex-shrink-0"
                            style={{ backgroundColor: d.color }} />
                      <span className="text-gray-600">{d.name}</span>
                    </div>
                    <span className="font-medium text-gray-900">{d.value.toFixed(1)}%</span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Portfolio Bar Chart */}
        <div className="card">
          <h2 className="text-base font-semibold text-gray-900 mb-4">Portfolio Performance</h2>
          {barData.length === 0 ? (
            <p className="text-sm text-gray-400 text-center py-10">No portfolios yet</p>
          ) : (
            <ResponsiveContainer width="100%" height={220}>
              <BarChart data={barData} margin={{ top: 5, right: 10, left: 0, bottom: 5 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                <XAxis dataKey="name" tick={{ fontSize: 11 }} />
                <YAxis tick={{ fontSize: 11 }} tickFormatter={v => `$${(v/1000).toFixed(0)}k`} />
                <Tooltip formatter={(v) => formatCurrency(v)} />
                <Legend wrapperStyle={{ fontSize: 12 }} />
                <Bar dataKey="Value" fill="#3b82f6" radius={[4, 4, 0, 0]} />
                <Bar dataKey="Cost"  fill="#bfdbfe" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          )}
        </div>
      </div>

      {/* Gainers / Losers + Transactions */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Top Gainers */}
        <div className="card">
          <h2 className="text-base font-semibold text-gray-900 mb-4 flex items-center gap-2">
            <TrendingUp size={16} className="text-success-500" /> Top Gainers
          </h2>
          {(topGainers || []).length === 0
            ? <p className="text-sm text-gray-400 text-center py-6">No data</p>
            : (topGainers || []).slice(0, 5).map(a => (
              <div key={a.id} className="flex items-center justify-between py-2 border-b border-gray-50 last:border-0">
                <div>
                  <p className="text-sm font-semibold text-gray-900">{a.symbol}</p>
                  <p className="text-xs text-gray-400 truncate max-w-[120px]">{a.name}</p>
                </div>
                <span className="badge-green">{formatPercent(a.unrealizedPnLPercent)}</span>
              </div>
            ))
          }
        </div>

        {/* Top Losers */}
        <div className="card">
          <h2 className="text-base font-semibold text-gray-900 mb-4 flex items-center gap-2">
            <TrendingDown size={16} className="text-danger-500" /> Top Losers
          </h2>
          {(topLosers || []).length === 0
            ? <p className="text-sm text-gray-400 text-center py-6">No data</p>
            : (topLosers || []).slice(0, 5).map(a => (
              <div key={a.id} className="flex items-center justify-between py-2 border-b border-gray-50 last:border-0">
                <div>
                  <p className="text-sm font-semibold text-gray-900">{a.symbol}</p>
                  <p className="text-xs text-gray-400 truncate max-w-[120px]">{a.name}</p>
                </div>
                <span className={clsx(isPositive(a.unrealizedPnLPercent) ? 'badge-green' : 'badge-red')}>
                  {formatPercent(a.unrealizedPnLPercent)}
                </span>
              </div>
            ))
          }
        </div>

        {/* Recent Transactions */}
        <div className="card">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-semibold text-gray-900 flex items-center gap-2">
              <ArrowLeftRight size={16} className="text-primary-500" /> Recent Transactions
            </h2>
            <Link to="/transactions" className="text-xs text-primary-600 hover:underline">View all</Link>
          </div>
          {(recentTransactions || []).length === 0
            ? <p className="text-sm text-gray-400 text-center py-6">No transactions</p>
            : (recentTransactions || []).slice(0, 6).map(t => (
              <div key={t.id} className="flex items-center justify-between py-2 border-b border-gray-50 last:border-0">
                <div>
                  <p className="text-sm font-medium text-gray-900">{t.assetSymbol}</p>
                  <p className="text-xs text-gray-400">{formatDate(t.transactionDate)}</p>
                </div>
                <div className="text-right">
                  <span className={TRANSACTION_TYPE_COLORS[t.type]}>
                    {TRANSACTION_TYPE_LABELS[t.type]}
                  </span>
                  <p className="text-xs text-gray-500 mt-0.5">{formatCurrency(t.totalAmount)}</p>
                </div>
              </div>
            ))
          }
        </div>
      </div>

      {/* Portfolio Summary */}
      <div className="card mt-6">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-base font-semibold text-gray-900 flex items-center gap-2">
            <Briefcase size={16} className="text-primary-500" /> My Portfolios
          </h2>
          <Link to="/portfolios" className="text-xs text-primary-600 hover:underline">Manage portfolios</Link>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs text-gray-500 uppercase border-b border-gray-100">
                <th className="pb-2 pr-4">Name</th>
                <th className="pb-2 pr-4">Type</th>
                <th className="pb-2 pr-4 text-right">Value</th>
                <th className="pb-2 pr-4 text-right">Cost</th>
                <th className="pb-2 pr-4 text-right">P&L</th>
                <th className="pb-2 text-right">Return</th>
              </tr>
            </thead>
            <tbody>
              {(portfolios || []).map(p => (
                <tr key={p.id} className="border-b border-gray-50 last:border-0 hover:bg-gray-50">
                  <td className="py-3 pr-4">
                    <Link to={`/portfolios/${p.id}`} className="font-medium text-primary-600 hover:underline">
                      {p.name}
                    </Link>
                  </td>
                  <td className="py-3 pr-4 text-gray-500">{p.type}</td>
                  <td className="py-3 pr-4 text-right font-medium">{formatCurrency(p.totalValue)}</td>
                  <td className="py-3 pr-4 text-right text-gray-500">{formatCurrency(p.totalCostBasis)}</td>
                  <td className={clsx('py-3 pr-4 text-right font-medium',
                    isPositive(p.totalUnrealizedPnL) ? 'text-success-600' : 'text-danger-500')}>
                    {formatCurrency(p.totalUnrealizedPnL)}
                  </td>
                  <td className={clsx('py-3 text-right font-medium',
                    isPositive(p.overallReturn) ? 'text-success-600' : 'text-danger-500')}>
                    {formatPercent(p.overallReturn)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
