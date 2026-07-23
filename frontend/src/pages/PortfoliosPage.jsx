import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { usePortfolios } from '../hooks/usePortfolios'
import PageHeader from '../components/common/PageHeader'
import LoadingSpinner from '../components/common/LoadingSpinner'
import EmptyState from '../components/common/EmptyState'
import Modal from '../components/common/Modal'
import ConfirmDialog from '../components/common/ConfirmDialog'
import {
  formatCurrency, formatPercent, isPositive,
  PORTFOLIO_TYPE_LABELS,
} from '../utils/formatters'
import { Plus, Briefcase, Pencil, Trash2, ChevronRight, TrendingUp, TrendingDown } from 'lucide-react'
import clsx from 'clsx'

const PORTFOLIO_TYPES = ['GENERAL','RETIREMENT','EDUCATION','EMERGENCY','GROWTH','INCOME']

function PortfolioForm({ onSubmit, defaultValues, loading }) {
  const { register, handleSubmit, formState: { errors } } = useForm({ defaultValues })
  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div>
        <label className="label">Portfolio Name</label>
        <input className="input" placeholder="e.g. Growth Portfolio"
          {...register('name', { required: 'Name is required' })} />
        {errors.name && <p className="text-xs text-danger-500 mt-1">{errors.name.message}</p>}
      </div>
      <div>
        <label className="label">Description</label>
        <textarea className="input resize-none" rows={2} placeholder="Optional description"
          {...register('description')} />
      </div>
      <div>
        <label className="label">Type</label>
        <select className="input" {...register('type', { required: 'Type is required' })}>
          <option value="">Select type…</option>
          {PORTFOLIO_TYPES.map(t => (
            <option key={t} value={t}>{PORTFOLIO_TYPE_LABELS[t]}</option>
          ))}
        </select>
        {errors.type && <p className="text-xs text-danger-500 mt-1">{errors.type.message}</p>}
      </div>
      <div>
        <label className="label">Initial Investment (USD)</label>
        <input type="number" step="0.01" min="0" className="input" placeholder="0.00"
          {...register('initialInvestment', { min: { value: 0, message: 'Must be ≥ 0' } })} />
        {errors.initialInvestment && <p className="text-xs text-danger-500 mt-1">{errors.initialInvestment.message}</p>}
      </div>
      <div className="flex gap-3 pt-2">
        <button type="submit" disabled={loading} className="btn-primary flex-1">
          {loading ? 'Saving…' : defaultValues ? 'Update Portfolio' : 'Create Portfolio'}
        </button>
      </div>
    </form>
  )
}

export default function PortfoliosPage() {
  const { portfolios, loading, error, createPortfolio, updatePortfolio, deletePortfolio } = usePortfolios()
  const [showCreate, setShowCreate]   = useState(false)
  const [editTarget, setEditTarget]   = useState(null)
  const [deleteTarget, setDeleteTarget] = useState(null)
  const [saving, setSaving]           = useState(false)
  const [deleting, setDeleting]       = useState(false)

  const handleCreate = async (data) => {
    setSaving(true)
    try { await createPortfolio(data); setShowCreate(false) }
    finally { setSaving(false) }
  }

  const handleUpdate = async (data) => {
    setSaving(true)
    try { await updatePortfolio(editTarget.id, data); setEditTarget(null) }
    finally { setSaving(false) }
  }

  const handleDelete = async () => {
    setDeleting(true)
    try { await deletePortfolio(deleteTarget.id); setDeleteTarget(null) }
    finally { setDeleting(false) }
  }

  if (loading) return <LoadingSpinner text="Loading portfolios…" />
  if (error)   return <div className="card text-danger-500 text-center py-10">{error}</div>

  return (
    <div>
      <PageHeader
        title="Portfolios"
        subtitle={`${portfolios.length} portfolio${portfolios.length !== 1 ? 's' : ''}`}
        action={
          <button onClick={() => setShowCreate(true)} className="btn-primary flex items-center gap-2">
            <Plus size={16} /> New Portfolio
          </button>
        }
      />

      {portfolios.length === 0 ? (
        <div className="card">
          <EmptyState
            icon={Briefcase}
            title="No portfolios yet"
            description="Create your first portfolio to start tracking your investments."
            action={
              <button onClick={() => setShowCreate(true)} className="btn-primary flex items-center gap-2">
                <Plus size={16} /> Create Portfolio
              </button>
            }
          />
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-5">
          {portfolios.map(p => {
            const pos = isPositive(p.totalUnrealizedPnL)
            return (
              <div key={p.id} className="card hover:shadow-md transition-shadow group">
                {/* Header */}
                <div className="flex items-start justify-between mb-3">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 bg-primary-50 rounded-xl flex items-center justify-center">
                      <Briefcase size={18} className="text-primary-600" />
                    </div>
                    <div>
                      <h3 className="font-semibold text-gray-900 text-sm">{p.name}</h3>
                      <span className="badge-blue text-xs">{PORTFOLIO_TYPE_LABELS[p.type] || p.type}</span>
                    </div>
                  </div>
                  <div className="flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                    <button
                      onClick={() => setEditTarget(p)}
                      className="w-7 h-7 flex items-center justify-center rounded-lg hover:bg-gray-100 text-gray-400 hover:text-gray-600"
                    >
                      <Pencil size={13} />
                    </button>
                    <button
                      onClick={() => setDeleteTarget(p)}
                      className="w-7 h-7 flex items-center justify-center rounded-lg hover:bg-danger-50 text-gray-400 hover:text-danger-500"
                    >
                      <Trash2 size={13} />
                    </button>
                  </div>
                </div>

                {p.description && (
                  <p className="text-xs text-gray-400 mb-3 line-clamp-2">{p.description}</p>
                )}

                {/* Stats */}
                <div className="grid grid-cols-2 gap-3 mb-4">
                  <div>
                    <p className="text-xs text-gray-500">Current Value</p>
                    <p className="font-bold text-gray-900">{formatCurrency(p.totalValue)}</p>
                  </div>
                  <div>
                    <p className="text-xs text-gray-500">Cost Basis</p>
                    <p className="font-medium text-gray-700">{formatCurrency(p.totalCostBasis)}</p>
                  </div>
                  <div>
                    <p className="text-xs text-gray-500">Unrealized P&L</p>
                    <p className={clsx('font-medium text-sm flex items-center gap-1',
                      pos ? 'text-success-600' : 'text-danger-500')}>
                      {pos ? <TrendingUp size={12}/> : <TrendingDown size={12}/>}
                      {formatCurrency(p.totalUnrealizedPnL)}
                    </p>
                  </div>
                  <div>
                    <p className="text-xs text-gray-500">Return</p>
                    <p className={clsx('font-medium text-sm',
                      isPositive(p.overallReturn) ? 'text-success-600' : 'text-danger-500')}>
                      {formatPercent(p.overallReturn)}
                    </p>
                  </div>
                </div>

                <div className="flex items-center justify-between pt-3 border-t border-gray-100">
                  <span className="text-xs text-gray-400">{p.assetCount} asset{p.assetCount !== 1 ? 's' : ''}</span>
                  <Link
                    to={`/portfolios/${p.id}`}
                    className="flex items-center gap-1 text-xs font-medium text-primary-600 hover:text-primary-700"
                  >
                    View details <ChevronRight size={12} />
                  </Link>
                </div>
              </div>
            )
          })}
        </div>
      )}

      {/* Create Modal */}
      <Modal isOpen={showCreate} onClose={() => setShowCreate(false)} title="Create Portfolio">
        <PortfolioForm onSubmit={handleCreate} loading={saving} />
      </Modal>

      {/* Edit Modal */}
      <Modal isOpen={!!editTarget} onClose={() => setEditTarget(null)} title="Edit Portfolio">
        {editTarget && (
          <PortfolioForm
            onSubmit={handleUpdate}
            loading={saving}
            defaultValues={{
              name: editTarget.name,
              description: editTarget.description,
              type: editTarget.type,
              initialInvestment: editTarget.initialInvestment,
            }}
          />
        )}
      </Modal>

      {/* Delete Confirm */}
      <ConfirmDialog
        isOpen={!!deleteTarget}
        onClose={() => setDeleteTarget(null)}
        onConfirm={handleDelete}
        loading={deleting}
        title="Delete Portfolio"
        message={`Are you sure you want to delete "${deleteTarget?.name}"? All assets and transactions will be permanently removed.`}
      />
    </div>
  )
}
