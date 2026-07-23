import { useState, useMemo, useEffect } from 'react'
import { useForm } from 'react-hook-form'
import { usePortfolios } from '../hooks/usePortfolios'
import { useTransactions } from '../hooks/useTransactions'
import PageHeader from '../components/common/PageHeader'
import LoadingSpinner from '../components/common/LoadingSpinner'
import EmptyState from '../components/common/EmptyState'
import Modal from '../components/common/Modal'
import ConfirmDialog from '../components/common/ConfirmDialog'
import {
  formatCurrency, formatDate, isPositive,
  TRANSACTION_TYPE_LABELS, TRANSACTION_TYPE_COLORS,
} from '../utils/formatters'
import { Plus, ArrowLeftRight, Pencil, Trash2, Filter } from 'lucide-react'
import clsx from 'clsx'

const TX_TYPES = ['BUY','SELL','DIVIDEND','DEPOSIT','WITHDRAWAL','TRANSFER']

function TransactionForm({ onSubmit, defaultValues, loading, portfolios }) {
  const { register, handleSubmit, formState: { errors } } = useForm({ defaultValues })
  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="label">Type</label>
          <select className="input" {...register('type', { required: 'Required' })}>
            <option value="">Select…</option>
            {TX_TYPES.map(t => <option key={t} value={t}>{TRANSACTION_TYPE_LABELS[t]}</option>)}
          </select>
          {errors.type && <p className="text-xs text-danger-500 mt-1">{errors.type.message}</p>}
        </div>
        <div>
          <label className="label">Asset Symbol</label>
          <input className="input uppercase" placeholder="AAPL"
            {...register('assetSymbol', { required: 'Required' })} />
          {errors.assetSymbol && <p className="text-xs text-danger-500 mt-1">{errors.assetSymbol.message}</p>}
        </div>
      </div>
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="label">Quantity</label>
          <input type="number" step="any" min="0" className="input"
            {...register('quantity', { min: { value: 0, message: 'Must be ≥ 0' } })} />
          {errors.quantity && <p className="text-xs text-danger-500 mt-1">{errors.quantity.message}</p>}
        </div>
        <div>
          <label className="label">Price (USD)</label>
          <input type="number" step="any" min="0" className="input"
            {...register('price', { required: 'Required', min: { value: 0, message: 'Must be ≥ 0' } })} />
          {errors.price && <p className="text-xs text-danger-500 mt-1">{errors.price.message}</p>}
        </div>
      </div>
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="label">Fees (USD)</label>
          <input type="number" step="any" min="0" className="input" placeholder="0.00"
            {...register('fees')} />
        </div>
        <div>
          <label className="label">Date</label>
          <input type="date" className="input"
            {...register('transactionDate', { required: 'Required' })} />
          {errors.transactionDate && <p className="text-xs text-danger-500 mt-1">{errors.transactionDate.message}</p>}
        </div>
      </div>
      <div>
        <label className="label">Notes</label>
        <textarea className="input resize-none" rows={2} placeholder="Optional"
          {...register('notes')} />
      </div>
      <button type="submit" disabled={loading} className="btn-primary w-full">
        {loading ? 'Saving…' : defaultValues ? 'Update Transaction' : 'Add Transaction'}
      </button>
    </form>
  )
}

export default function TransactionsPage() {
  const { portfolios, loading: loadingP } = usePortfolios()
  const [selectedPortfolioId, setSelectedPortfolioId] = useState('')
  const portfolioId = selectedPortfolioId || portfolios[0]?.id

  const {
    transactions, loading: loadingT, error,
    addTransaction, updateTransaction, deleteTransaction,
  } = useTransactions(portfolioId)

  const [showAdd,    setShowAdd]    = useState(false)
  const [editTx,     setEditTx]     = useState(null)
  const [deleteTx,   setDeleteTx]   = useState(null)
  const [saving,     setSaving]     = useState(false)
  const [deleting,   setDeleting]   = useState(false)
  const [filterType, setFilterType] = useState('')
  const [search,     setSearch]     = useState('')

  // Select first portfolio when data loads
  useEffect(() => {
    if (!selectedPortfolioId && portfolios.length > 0) {
      setSelectedPortfolioId(String(portfolios[0].id))
    }
  }, [portfolios, selectedPortfolioId])

  const filtered = useMemo(() => {
    return transactions.filter(t => {
      const matchType   = !filterType || t.type === filterType
      const matchSearch = !search    || t.assetSymbol.toLowerCase().includes(search.toLowerCase())
      return matchType && matchSearch
    })
  }, [transactions, filterType, search])

  const handleAdd = async (data) => {
    setSaving(true)
    try { await addTransaction(data); setShowAdd(false) }
    finally { setSaving(false) }
  }

  const handleUpdate = async (data) => {
    setSaving(true)
    try { await updateTransaction(editTx.id, data); setEditTx(null) }
    finally { setSaving(false) }
  }

  const handleDelete = async () => {
    setDeleting(true)
    try { await deleteTransaction(deleteTx.id); setDeleteTx(null) }
    finally { setDeleting(false) }
  }

  if (loadingP) return <LoadingSpinner text="Loading portfolios…" />

  const selectedPortfolio = portfolios.find(p => String(p.id) === String(portfolioId))

  return (
    <div>
      <PageHeader
        title="Transactions"
        subtitle="All buy, sell, dividend, and transfer records"
        action={
          <button
            onClick={() => setShowAdd(true)}
            disabled={!portfolioId}
            className="btn-primary flex items-center gap-2"
          >
            <Plus size={16} /> Add Transaction
          </button>
        }
      />

      {/* Controls */}
      <div className="card mb-6">
        <div className="flex flex-wrap gap-3 items-center">
          {/* Portfolio selector */}
          <div className="flex items-center gap-2">
            <label className="text-sm font-medium text-gray-700 whitespace-nowrap">Portfolio:</label>
            <select
              className="input w-auto text-sm py-1.5"
              value={selectedPortfolioId}
              onChange={e => setSelectedPortfolioId(e.target.value)}
            >
              {portfolios.map(p => (
                <option key={p.id} value={p.id}>{p.name}</option>
              ))}
            </select>
          </div>

          {/* Type filter */}
          <div className="flex items-center gap-2">
            <Filter size={14} className="text-gray-400" />
            <select
              className="input w-auto text-sm py-1.5"
              value={filterType}
              onChange={e => setFilterType(e.target.value)}
            >
              <option value="">All Types</option>
              {TX_TYPES.map(t => <option key={t} value={t}>{TRANSACTION_TYPE_LABELS[t]}</option>)}
            </select>
          </div>

          {/* Symbol search */}
          <input
            className="input w-44 text-sm py-1.5"
            placeholder="Search symbol…"
            value={search}
            onChange={e => setSearch(e.target.value)}
          />

          <span className="ml-auto text-xs text-gray-400">
            {filtered.length} transaction{filtered.length !== 1 ? 's' : ''}
          </span>
        </div>
      </div>

      {/* Table */}
      <div className="card">
        {loadingT ? (
          <LoadingSpinner text="Loading transactions…" />
        ) : error ? (
          <p className="text-danger-500 text-center py-8">{error}</p>
        ) : filtered.length === 0 ? (
          <EmptyState
            icon={ArrowLeftRight}
            title="No transactions found"
            description={transactions.length === 0 ? "Add your first transaction to this portfolio." : "No transactions match your filters."}
            action={
              transactions.length === 0 && (
                <button onClick={() => setShowAdd(true)} className="btn-primary flex items-center gap-2">
                  <Plus size={16} /> Add Transaction
                </button>
              )
            }
          />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-xs text-gray-400 uppercase border-b border-gray-100">
                  <th className="pb-2 pr-4">Date</th>
                  <th className="pb-2 pr-4">Type</th>
                  <th className="pb-2 pr-4">Symbol</th>
                  <th className="pb-2 pr-4 text-right">Quantity</th>
                  <th className="pb-2 pr-4 text-right">Price</th>
                  <th className="pb-2 pr-4 text-right">Fees</th>
                  <th className="pb-2 pr-4 text-right">Total</th>
                  <th className="pb-2 text-right">Actions</th>
                </tr>
              </thead>
              <tbody>
                {filtered.map(t => (
                  <tr key={t.id} className="border-b border-gray-50 last:border-0 hover:bg-gray-50">
                    <td className="py-3 pr-4 text-gray-500 whitespace-nowrap">{formatDate(t.transactionDate)}</td>
                    <td className="py-3 pr-4">
                      <span className={TRANSACTION_TYPE_COLORS[t.type]}>
                        {TRANSACTION_TYPE_LABELS[t.type]}
                      </span>
                    </td>
                    <td className="py-3 pr-4 font-semibold text-gray-900">{t.assetSymbol}</td>
                    <td className="py-3 pr-4 text-right text-gray-700">{t.quantity ?? '—'}</td>
                    <td className="py-3 pr-4 text-right text-gray-700">{formatCurrency(t.price)}</td>
                    <td className="py-3 pr-4 text-right text-gray-500">{t.fees ? formatCurrency(t.fees) : '—'}</td>
                    <td className={clsx('py-3 pr-4 text-right font-medium',
                      ['BUY','WITHDRAWAL'].includes(t.type) ? 'text-danger-500' : 'text-success-600')}>
                      {formatCurrency(t.totalAmount)}
                    </td>
                    <td className="py-3 text-right">
                      <div className="flex justify-end gap-1">
                        <button onClick={() => setEditTx(t)}
                          className="w-6 h-6 flex items-center justify-center rounded hover:bg-gray-100 text-gray-400 hover:text-gray-600">
                          <Pencil size={12} />
                        </button>
                        <button onClick={() => setDeleteTx(t)}
                          className="w-6 h-6 flex items-center justify-center rounded hover:bg-danger-50 text-gray-400 hover:text-danger-500">
                          <Trash2 size={12} />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Modals */}
      <Modal isOpen={showAdd} onClose={() => setShowAdd(false)} title="Add Transaction" size="lg">
        <TransactionForm onSubmit={handleAdd} loading={saving} portfolios={portfolios} />
      </Modal>

      <Modal isOpen={!!editTx} onClose={() => setEditTx(null)} title="Edit Transaction" size="lg">
        {editTx && (
          <TransactionForm
            onSubmit={handleUpdate}
            loading={saving}
            portfolios={portfolios}
            defaultValues={{
              ...editTx,
              transactionDate: editTx.transactionDate,
            }}
          />
        )}
      </Modal>

      <ConfirmDialog
        isOpen={!!deleteTx}
        onClose={() => setDeleteTx(null)}
        onConfirm={handleDelete}
        loading={deleting}
        title="Delete Transaction"
        message={`Delete this ${TRANSACTION_TYPE_LABELS[deleteTx?.type]} transaction for ${deleteTx?.assetSymbol}?`}
      />
    </div>
  )
}
