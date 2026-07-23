import { useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { usePortfolio } from '../hooks/usePortfolios'
import { assetApi } from '../services/api'
import PageHeader from '../components/common/PageHeader'
import LoadingSpinner from '../components/common/LoadingSpinner'
import StatCard from '../components/common/StatCard'
import Modal from '../components/common/Modal'
import ConfirmDialog from '../components/common/ConfirmDialog'
import EmptyState from '../components/common/EmptyState'
import toast from 'react-hot-toast'
import {
  formatCurrency, formatPercent, formatNumber, isPositive,
  ASSET_TYPE_LABELS, ASSET_TYPE_COLORS,
} from '../utils/formatters'
import {
  PieChart, Pie, Cell, Tooltip, ResponsiveContainer,
} from 'recharts'
import {
  ChevronLeft, Plus, Pencil, Trash2, RefreshCw,
  TrendingUp, TrendingDown, Wallet, DollarSign,
} from 'lucide-react'
import clsx from 'clsx'

const ASSET_TYPES = ['STOCK','CRYPTO','ETF','BOND','MUTUAL_FUND','REAL_ESTATE','CASH','COMMODITY','OTHER']

function AssetForm({ onSubmit, defaultValues, loading }) {
  const { register, handleSubmit, formState: { errors } } = useForm({ defaultValues })
  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="label">Symbol</label>
          <input className="input uppercase" placeholder="AAPL"
            {...register('symbol', { required: 'Symbol required' })} />
          {errors.symbol && <p className="text-xs text-danger-500 mt-1">{errors.symbol.message}</p>}
        </div>
        <div>
          <label className="label">Type</label>
          <select className="input" {...register('type', { required: 'Type required' })}>
            <option value="">Select…</option>
            {ASSET_TYPES.map(t => <option key={t} value={t}>{ASSET_TYPE_LABELS[t] || t}</option>)}
          </select>
          {errors.type && <p className="text-xs text-danger-500 mt-1">{errors.type.message}</p>}
        </div>
      </div>
      <div>
        <label className="label">Asset Name</label>
        <input className="input" placeholder="Apple Inc."
          {...register('name', { required: 'Name required' })} />
        {errors.name && <p className="text-xs text-danger-500 mt-1">{errors.name.message}</p>}
      </div>
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="label">Quantity</label>
          <input type="number" step="any" min="0" className="input"
            {...register('quantity', { required: 'Required', min: { value: 0.000001, message: 'Must be > 0' } })} />
          {errors.quantity && <p className="text-xs text-danger-500 mt-1">{errors.quantity.message}</p>}
        </div>
        <div>
          <label className="label">Avg Buy Price (USD)</label>
          <input type="number" step="any" min="0" className="input"
            {...register('averageBuyPrice', { required: 'Required', min: { value: 0, message: 'Must be ≥ 0' } })} />
          {errors.averageBuyPrice && <p className="text-xs text-danger-500 mt-1">{errors.averageBuyPrice.message}</p>}
        </div>
      </div>
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="label">Current Price (USD)</label>
          <input type="number" step="any" min="0" className="input" placeholder="Optional"
            {...register('currentPrice')} />
        </div>
        <div>
          <label className="label">Target Allocation (%)</label>
          <input type="number" step="0.1" min="0" max="100" className="input" placeholder="e.g. 25"
            {...register('targetAllocation')} />
        </div>
      </div>
      <div>
        <label className="label">Notes</label>
        <textarea className="input resize-none" rows={2} placeholder="Optional"
          {...register('notes')} />
      </div>
      <button type="submit" disabled={loading} className="btn-primary w-full">
        {loading ? 'Saving…' : defaultValues?.symbol ? 'Update Asset' : 'Add Asset'}
      </button>
    </form>
  )
}

function PriceUpdateModal({ asset, portfolioId, onClose, onSuccess }) {
  const [price, setPrice] = useState(asset?.currentPrice || '')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!price || isNaN(price)) return toast.error('Enter a valid price')
    setLoading(true)
    try {
      await assetApi.updatePrice(portfolioId, asset.id, parseFloat(price))
      toast.success('Price updated!')
      onSuccess()
      onClose()
    } catch {
      // error handled globally
    } finally {
      setLoading(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <p className="text-sm text-gray-600">
        Update current market price for <span className="font-semibold">{asset?.symbol}</span>
      </p>
      <div>
        <label className="label">New Price (USD)</label>
        <input
          type="number" step="any" min="0"
          className="input" autoFocus
          value={price}
          onChange={e => setPrice(e.target.value)}
        />
      </div>
      <button type="submit" disabled={loading} className="btn-primary w-full">
        {loading ? 'Updating…' : 'Update Price'}
      </button>
    </form>
  )
}

export default function PortfolioDetailPage() {
  const { id } = useParams()
  const { portfolio, loading, error, refetch } = usePortfolio(id)

  const [showAddAsset,    setShowAddAsset]    = useState(false)
  const [editAsset,       setEditAsset]       = useState(null)
  const [deleteAsset,     setDeleteAsset]     = useState(null)
  const [priceAsset,      setPriceAsset]      = useState(null)
  const [saving,          setSaving]          = useState(false)
  const [deleting,        setDeleting]        = useState(false)

  const handleAddAsset = async (data) => {
    setSaving(true)
    try {
      await assetApi.create(id, data)
      toast.success('Asset added!')
      setShowAddAsset(false)
      refetch()
    } finally { setSaving(false) }
  }

  const handleUpdateAsset = async (data) => {
    setSaving(true)
    try {
      await assetApi.update(id, editAsset.id, data)
      toast.success('Asset updated!')
      setEditAsset(null)
      refetch()
    } finally { setSaving(false) }
  }

  const handleDeleteAsset = async () => {
    setDeleting(true)
    try {
      await assetApi.delete(id, deleteAsset.id)
      toast.success('Asset removed')
      setDeleteAsset(null)
      refetch()
    } finally { setDeleting(false) }
  }

  if (loading) return <LoadingSpinner text="Loading portfolio…" />
  if (error)   return <div className="card text-danger-500 text-center py-10">{error}</div>
  if (!portfolio) return null

  const { assets = [] } = portfolio

  // Allocation pie
  const pieData = assets
    .filter(a => parseFloat(a.currentValue) > 0)
    .map(a => ({
      name:  a.symbol,
      value: parseFloat(a.currentAllocation),
      color: ASSET_TYPE_COLORS[a.type] || '#94a3b8',
    }))

  return (
    <div>
      <div className="flex items-center gap-2 mb-1">
        <Link to="/portfolios" className="flex items-center gap-1 text-sm text-gray-500 hover:text-gray-700">
          <ChevronLeft size={14} /> Portfolios
        </Link>
      </div>

      <PageHeader
        title={portfolio.name}
        subtitle={portfolio.description || portfolio.type}
        action={
          <div className="flex gap-2">
            <button onClick={refetch} className="btn-secondary flex items-center gap-2 text-sm">
              <RefreshCw size={14} /> Refresh
            </button>
            <button onClick={() => setShowAddAsset(true)} className="btn-primary flex items-center gap-2 text-sm">
              <Plus size={14} /> Add Asset
            </button>
          </div>
        }
      />

      {/* Stats */}
      <div className="grid grid-cols-2 xl:grid-cols-4 gap-4 mb-6">
        <StatCard title="Total Value"    value={formatCurrency(portfolio.totalValue)}    icon={Wallet}      color="blue" />
        <StatCard title="Cost Basis"     value={formatCurrency(portfolio.totalCostBasis)} icon={DollarSign}  color="amber" />
        <StatCard
          title="Unrealized P&L"
          value={formatCurrency(portfolio.totalUnrealizedPnL)}
          sub={formatPercent(portfolio.totalUnrealizedPnLPercent)}
          trend={parseFloat(portfolio.totalUnrealizedPnLPercent)}
          icon={isPositive(portfolio.totalUnrealizedPnL) ? TrendingUp : TrendingDown}
          color={isPositive(portfolio.totalUnrealizedPnL) ? 'green' : 'red'}
        />
        <StatCard
          title="Overall Return"
          value={formatPercent(portfolio.overallReturn)}
          sub={`${assets.length} assets`}
          trend={parseFloat(portfolio.overallReturn)}
          icon={TrendingUp} color="purple"
        />
      </div>

      {/* Charts + Table */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-6">
        {/* Allocation Pie */}
        <div className="card">
          <h2 className="text-sm font-semibold text-gray-900 mb-4">Holdings Allocation</h2>
          {pieData.length === 0
            ? <p className="text-xs text-gray-400 text-center py-10">No assets</p>
            : (
              <ResponsiveContainer width="100%" height={200}>
                <PieChart>
                  <Pie data={pieData} cx="50%" cy="50%" innerRadius={45} outerRadius={75}
                       paddingAngle={3} dataKey="value">
                    {pieData.map((e, i) => <Cell key={i} fill={e.color} />)}
                  </Pie>
                  <Tooltip formatter={v => `${parseFloat(v).toFixed(1)}%`} />
                </PieChart>
              </ResponsiveContainer>
            )
          }
          <div className="mt-3 space-y-1.5 max-h-36 overflow-y-auto">
            {pieData.map((d, i) => (
              <div key={i} className="flex items-center justify-between text-xs">
                <div className="flex items-center gap-1.5">
                  <span className="w-2 h-2 rounded-full" style={{ backgroundColor: d.color }} />
                  <span className="text-gray-600">{d.name}</span>
                </div>
                <span className="font-medium">{d.value.toFixed(1)}%</span>
              </div>
            ))}
          </div>
        </div>

        {/* Assets Table */}
        <div className="card lg:col-span-2">
          <h2 className="text-sm font-semibold text-gray-900 mb-4">
            Assets ({assets.length})
          </h2>
          {assets.length === 0 ? (
            <EmptyState
              icon={Wallet}
              title="No assets yet"
              description="Add your first asset to start tracking."
            />
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-xs text-gray-400 uppercase border-b border-gray-100">
                    <th className="pb-2 pr-3">Asset</th>
                    <th className="pb-2 pr-3 text-right">Qty</th>
                    <th className="pb-2 pr-3 text-right">Price</th>
                    <th className="pb-2 pr-3 text-right">Value</th>
                    <th className="pb-2 pr-3 text-right">P&L</th>
                    <th className="pb-2 pr-3 text-right">Alloc</th>
                    <th className="pb-2 text-right">Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {assets.map(a => {
                    const pos = isPositive(a.unrealizedPnL)
                    return (
                      <tr key={a.id} className="border-b border-gray-50 last:border-0 hover:bg-gray-50">
                        <td className="py-2.5 pr-3">
                          <p className="font-semibold text-gray-900">{a.symbol}</p>
                          <p className="text-xs text-gray-400">{ASSET_TYPE_LABELS[a.type] || a.type}</p>
                        </td>
                        <td className="py-2.5 pr-3 text-right text-gray-700">{formatNumber(a.quantity, 4)}</td>
                        <td className="py-2.5 pr-3 text-right">
                          <button
                            onClick={() => setPriceAsset(a)}
                            className="text-gray-700 hover:text-primary-600 hover:underline cursor-pointer"
                            title="Click to update price"
                          >
                            {formatCurrency(a.currentPrice)}
                          </button>
                        </td>
                        <td className="py-2.5 pr-3 text-right font-medium">{formatCurrency(a.currentValue)}</td>
                        <td className={clsx('py-2.5 pr-3 text-right', pos ? 'text-success-600' : 'text-danger-500')}>
                          <p className="font-medium">{formatCurrency(a.unrealizedPnL)}</p>
                          <p className="text-xs">{formatPercent(a.unrealizedPnLPercent)}</p>
                        </td>
                        <td className="py-2.5 pr-3 text-right text-gray-500 text-xs">
                          {parseFloat(a.currentAllocation || 0).toFixed(1)}%
                        </td>
                        <td className="py-2.5 text-right">
                          <div className="flex justify-end gap-1">
                            <button onClick={() => setEditAsset(a)}
                              className="w-6 h-6 flex items-center justify-center rounded hover:bg-gray-100 text-gray-400 hover:text-gray-600">
                              <Pencil size={12} />
                            </button>
                            <button onClick={() => setDeleteAsset(a)}
                              className="w-6 h-6 flex items-center justify-center rounded hover:bg-danger-50 text-gray-400 hover:text-danger-500">
                              <Trash2 size={12} />
                            </button>
                          </div>
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* Modals */}
      <Modal isOpen={showAddAsset} onClose={() => setShowAddAsset(false)} title="Add Asset" size="lg">
        <AssetForm onSubmit={handleAddAsset} loading={saving} />
      </Modal>

      <Modal isOpen={!!editAsset} onClose={() => setEditAsset(null)} title="Edit Asset" size="lg">
        {editAsset && (
          <AssetForm
            onSubmit={handleUpdateAsset}
            loading={saving}
            defaultValues={editAsset}
          />
        )}
      </Modal>

      <Modal isOpen={!!priceAsset} onClose={() => setPriceAsset(null)} title="Update Price" size="sm">
        {priceAsset && (
          <PriceUpdateModal
            asset={priceAsset}
            portfolioId={id}
            onClose={() => setPriceAsset(null)}
            onSuccess={refetch}
          />
        )}
      </Modal>

      <ConfirmDialog
        isOpen={!!deleteAsset}
        onClose={() => setDeleteAsset(null)}
        onConfirm={handleDeleteAsset}
        loading={deleting}
        title="Remove Asset"
        message={`Remove ${deleteAsset?.symbol} (${deleteAsset?.name}) from this portfolio?`}
      />
    </div>
  )
}
