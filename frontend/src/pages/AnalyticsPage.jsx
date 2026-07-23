import { useDashboard } from '../hooks/useDashboard'
import { usePortfolios } from '../hooks/usePortfolios'
import PageHeader from '../components/common/PageHeader'
import LoadingSpinner from '../components/common/LoadingSpinner'
import StatCard from '../components/common/StatCard'
import {
  formatCurrency, formatPercent, isPositive,
  ASSET_TYPE_COLORS, ASSET_TYPE_LABELS, PORTFOLIO_TYPE_LABELS,
} from '../utils/formatters'
import {
  PieChart, Pie, Cell, Tooltip, ResponsiveContainer, Legend,
  BarChart, Bar, XAxis, YAxis, CartesianGrid,
  RadarChart, Radar, PolarGrid, PolarAngleAxis, PolarRadiusAxis,
} from 'recharts'
import { TrendingUp, TrendingDown, PieChart as PieIcon, BarChart2, Target } from 'lucide-react'
import clsx from 'clsx'

const COLORS = ['#3b82f6','#f59e0b','#10b981','#8b5cf6','#ec4899','#f97316','#06b6d4','#84cc16']

export default function AnalyticsPage() {
  const { dashboard, loading, error } = useDashboard()
  const { portfolios } = usePortfolios()

  if (loading) return <LoadingSpinner text="Building analytics…" />
  if (error)   return <div className="card text-danger-500 text-center py-10">{error}</div>
  if (!dashboard) return null

  const {
    totalPortfolioValue, totalUnrealizedPnL, totalUnrealizedPnLPercent,
    totalDividends, overallReturn, allocationByAssetType, allocationByPortfolio,
    totalPortfolios, totalAssets,
  } = dashboard

  // Asset type allocation pie
  const assetTypePie = Object.entries(allocationByAssetType || {}).map(([type, pct], i) => ({
    name:  ASSET_TYPE_LABELS[type] || type,
    value: parseFloat(pct),
    color: ASSET_TYPE_COLORS[type] || COLORS[i % COLORS.length],
  }))

  // Portfolio allocation pie
  const portfolioPie = Object.entries(allocationByPortfolio || {}).map(([name, pct], i) => ({
    name,
    value: parseFloat(pct),
    color: COLORS[i % COLORS.length],
  }))

  // All assets across all portfolios flattened
  const allAssets = (dashboard.portfolios || []).flatMap(p =>
    (p.assets || []).map(a => ({ ...a, portfolioName: p.name }))
  )

  // Top 10 by value
  const topByValue = [...allAssets]
    .sort((a, b) => parseFloat(b.currentValue) - parseFloat(a.currentValue))
    .slice(0, 10)

  const barData = topByValue.map(a => ({
    name:  a.symbol,
    Value: parseFloat(a.currentValue),
    Cost:  parseFloat(a.costBasis),
    color: ASSET_TYPE_COLORS[a.type] || '#94a3b8',
  }))

  // Target vs actual allocation radar (per portfolio, first portfolio)
  const firstPortfolio = (dashboard.portfolios || [])[0]
  const radarData = (firstPortfolio?.assets || [])
    .filter(a => a.targetAllocation)
    .map(a => ({
      symbol:  a.symbol,
      Target:  parseFloat(a.targetAllocation),
      Actual:  parseFloat(a.currentAllocation || 0),
    }))

  // P&L summary per asset
  const pnlData = allAssets
    .sort((a, b) => parseFloat(b.unrealizedPnL) - parseFloat(a.unrealizedPnL))
    .slice(0, 10)

  return (
    <div>
      <PageHeader
        title="Analytics"
        subtitle="Deep-dive into your portfolio performance and allocation"
      />

      {/* Summary Cards */}
      <div className="grid grid-cols-2 xl:grid-cols-4 gap-4 mb-6">
        <StatCard
          title="Total Value"
          value={formatCurrency(totalPortfolioValue)}
          icon={PieIcon} color="blue"
        />
        <StatCard
          title="Total P&L"
          value={formatCurrency(totalUnrealizedPnL)}
          sub={formatPercent(totalUnrealizedPnLPercent)}
          trend={parseFloat(totalUnrealizedPnLPercent)}
          icon={isPositive(totalUnrealizedPnL) ? TrendingUp : TrendingDown}
          color={isPositive(totalUnrealizedPnL) ? 'green' : 'red'}
        />
        <StatCard
          title="Total Dividends"
          value={formatCurrency(totalDividends)}
          icon={BarChart2} color="amber"
        />
        <StatCard
          title="Overall Return"
          value={formatPercent(overallReturn)}
          sub={`${totalPortfolios} portfolios · ${totalAssets} assets`}
          trend={parseFloat(overallReturn)}
          icon={Target} color="purple"
        />
      </div>

      {/* Allocation charts row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
        {/* Asset type allocation */}
        <div className="card">
          <h2 className="text-base font-semibold text-gray-900 mb-4">Allocation by Asset Type</h2>
          {assetTypePie.length === 0
            ? <p className="text-sm text-gray-400 text-center py-10">No data</p>
            : (
              <>
                <ResponsiveContainer width="100%" height={250}>
                  <PieChart>
                    <Pie data={assetTypePie} cx="50%" cy="50%" outerRadius={100}
                         paddingAngle={2} dataKey="value"
                         label={({ name, value }) => `${name} ${value.toFixed(1)}%`}
                         labelLine={false}>
                      {assetTypePie.map((e, i) => <Cell key={i} fill={e.color} />)}
                    </Pie>
                    <Tooltip formatter={v => `${parseFloat(v).toFixed(1)}%`} />
                  </PieChart>
                </ResponsiveContainer>
                <div className="flex flex-wrap gap-x-4 gap-y-1.5 mt-2">
                  {assetTypePie.map((d, i) => (
                    <div key={i} className="flex items-center gap-1.5 text-xs">
                      <span className="w-2.5 h-2.5 rounded-full" style={{ backgroundColor: d.color }} />
                      <span className="text-gray-600">{d.name}</span>
                      <span className="font-medium text-gray-900">{d.value.toFixed(1)}%</span>
                    </div>
                  ))}
                </div>
              </>
            )
          }
        </div>

        {/* Portfolio allocation */}
        <div className="card">
          <h2 className="text-base font-semibold text-gray-900 mb-4">Allocation by Portfolio</h2>
          {portfolioPie.length === 0
            ? <p className="text-sm text-gray-400 text-center py-10">No data</p>
            : (
              <>
                <ResponsiveContainer width="100%" height={250}>
                  <PieChart>
                    <Pie data={portfolioPie} cx="50%" cy="50%" innerRadius={60} outerRadius={100}
                         paddingAngle={3} dataKey="value">
                      {portfolioPie.map((e, i) => <Cell key={i} fill={e.color} />)}
                    </Pie>
                    <Tooltip formatter={v => `${parseFloat(v).toFixed(1)}%`} />
                    <Legend wrapperStyle={{ fontSize: 12 }} />
                  </PieChart>
                </ResponsiveContainer>
              </>
            )
          }
        </div>
      </div>

      {/* Top Holdings Bar + Radar */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-6">
        {/* Top Holdings by Value */}
        <div className="card">
          <h2 className="text-base font-semibold text-gray-900 mb-4">Top Holdings by Value</h2>
          {barData.length === 0
            ? <p className="text-sm text-gray-400 text-center py-10">No data</p>
            : (
              <ResponsiveContainer width="100%" height={260}>
                <BarChart data={barData} layout="vertical" margin={{ left: 0, right: 16 }}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" horizontal={false} />
                  <XAxis type="number" tick={{ fontSize: 11 }}
                         tickFormatter={v => `$${(v/1000).toFixed(0)}k`} />
                  <YAxis type="category" dataKey="name" tick={{ fontSize: 12 }} width={42} />
                  <Tooltip formatter={v => formatCurrency(v)} />
                  <Legend wrapperStyle={{ fontSize: 12 }} />
                  <Bar dataKey="Value" fill="#3b82f6" radius={[0, 4, 4, 0]} />
                  <Bar dataKey="Cost"  fill="#bfdbfe" radius={[0, 4, 4, 0]} />
                </BarChart>
              </ResponsiveContainer>
            )
          }
        </div>

        {/* Target vs Actual Radar */}
        <div className="card">
          <h2 className="text-base font-semibold text-gray-900 mb-1">Target vs Actual Allocation</h2>
          {firstPortfolio && <p className="text-xs text-gray-400 mb-3">{firstPortfolio.name}</p>}
          {radarData.length < 3
            ? (
              <div className="flex flex-col items-center justify-center py-10 text-center">
                <Target size={32} className="text-gray-300 mb-2" />
                <p className="text-sm text-gray-400">Set target allocations on at least 3 assets to see the radar chart.</p>
              </div>
            )
            : (
              <ResponsiveContainer width="100%" height={260}>
                <RadarChart data={radarData}>
                  <PolarGrid />
                  <PolarAngleAxis dataKey="symbol" tick={{ fontSize: 11 }} />
                  <PolarRadiusAxis angle={30} domain={[0, 100]} tick={{ fontSize: 10 }} />
                  <Radar name="Target" dataKey="Target" stroke="#8b5cf6" fill="#8b5cf6" fillOpacity={0.2} />
                  <Radar name="Actual" dataKey="Actual" stroke="#3b82f6" fill="#3b82f6" fillOpacity={0.3} />
                  <Legend wrapperStyle={{ fontSize: 12 }} />
                  <Tooltip formatter={v => `${parseFloat(v).toFixed(1)}%`} />
                </RadarChart>
              </ResponsiveContainer>
            )
          }
        </div>
      </div>

      {/* P&L Table */}
      <div className="card">
        <h2 className="text-base font-semibold text-gray-900 mb-4">Unrealized P&L by Asset</h2>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs text-gray-400 uppercase border-b border-gray-100">
                <th className="pb-2 pr-4">Asset</th>
                <th className="pb-2 pr-4">Type</th>
                <th className="pb-2 pr-4">Portfolio</th>
                <th className="pb-2 pr-4 text-right">Cost Basis</th>
                <th className="pb-2 pr-4 text-right">Current Value</th>
                <th className="pb-2 pr-4 text-right">P&L ($)</th>
                <th className="pb-2 text-right">P&L (%)</th>
              </tr>
            </thead>
            <tbody>
              {pnlData.map((a, i) => {
                const pos = isPositive(a.unrealizedPnL)
                return (
                  <tr key={i} className="border-b border-gray-50 last:border-0 hover:bg-gray-50">
                    <td className="py-2.5 pr-4">
                      <p className="font-semibold text-gray-900">{a.symbol}</p>
                      <p className="text-xs text-gray-400">{a.name}</p>
                    </td>
                    <td className="py-2.5 pr-4">
                      <span className="badge-blue">{ASSET_TYPE_LABELS[a.type] || a.type}</span>
                    </td>
                    <td className="py-2.5 pr-4 text-gray-500 text-xs">{a.portfolioName}</td>
                    <td className="py-2.5 pr-4 text-right text-gray-700">{formatCurrency(a.costBasis)}</td>
                    <td className="py-2.5 pr-4 text-right font-medium">{formatCurrency(a.currentValue)}</td>
                    <td className={clsx('py-2.5 pr-4 text-right font-medium',
                      pos ? 'text-success-600' : 'text-danger-500')}>
                      {formatCurrency(a.unrealizedPnL)}
                    </td>
                    <td className={clsx('py-2.5 text-right',
                      pos ? 'text-success-600' : 'text-danger-500')}>
                      <span className={pos ? 'badge-green' : 'badge-red'}>
                        {formatPercent(a.unrealizedPnLPercent)}
                      </span>
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
