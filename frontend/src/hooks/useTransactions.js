import { useState, useEffect, useCallback } from 'react'
import { transactionApi } from '../services/api'
import toast from 'react-hot-toast'

export function useTransactions(portfolioId) {
  const [transactions, setTransactions] = useState([])
  const [loading, setLoading]           = useState(true)
  const [error, setError]               = useState(null)

  const fetchTransactions = useCallback(async () => {
    if (!portfolioId) return
    setLoading(true)
    setError(null)
    try {
      const { data } = await transactionApi.getAll(portfolioId)
      setTransactions(data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load transactions')
    } finally {
      setLoading(false)
    }
  }, [portfolioId])

  useEffect(() => { fetchTransactions() }, [fetchTransactions])

  const addTransaction = async (formData) => {
    const { data } = await transactionApi.create(portfolioId, formData)
    setTransactions(prev => [data, ...prev])
    toast.success('Transaction added!')
    return data
  }

  const updateTransaction = async (txId, formData) => {
    const { data } = await transactionApi.update(portfolioId, txId, formData)
    setTransactions(prev => prev.map(t => t.id === txId ? data : t))
    toast.success('Transaction updated!')
    return data
  }

  const deleteTransaction = async (txId) => {
    await transactionApi.delete(portfolioId, txId)
    setTransactions(prev => prev.filter(t => t.id !== txId))
    toast.success('Transaction deleted')
  }

  return { transactions, loading, error, refetch: fetchTransactions,
           addTransaction, updateTransaction, deleteTransaction }
}
