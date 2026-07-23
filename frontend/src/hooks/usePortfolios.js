import { useState, useEffect, useCallback } from 'react'
import { portfolioApi } from '../services/api'
import toast from 'react-hot-toast'

export function usePortfolios() {
  const [portfolios, setPortfolios] = useState([])
  const [loading, setLoading]       = useState(true)
  const [error, setError]           = useState(null)

  const fetchPortfolios = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const { data } = await portfolioApi.getAll()
      setPortfolios(data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load portfolios')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => { fetchPortfolios() }, [fetchPortfolios])

  const createPortfolio = async (formData) => {
    const { data } = await portfolioApi.create(formData)
    setPortfolios(prev => [...prev, data])
    toast.success('Portfolio created!')
    return data
  }

  const updatePortfolio = async (id, formData) => {
    const { data } = await portfolioApi.update(id, formData)
    setPortfolios(prev => prev.map(p => p.id === id ? data : p))
    toast.success('Portfolio updated!')
    return data
  }

  const deletePortfolio = async (id) => {
    await portfolioApi.delete(id)
    setPortfolios(prev => prev.filter(p => p.id !== id))
    toast.success('Portfolio deleted')
  }

  return { portfolios, loading, error, refetch: fetchPortfolios,
           createPortfolio, updatePortfolio, deletePortfolio }
}

export function usePortfolio(id) {
  const [portfolio, setPortfolio] = useState(null)
  const [loading, setLoading]     = useState(true)
  const [error, setError]         = useState(null)

  const fetchPortfolio = useCallback(async () => {
    if (!id) return
    setLoading(true)
    setError(null)
    try {
      const { data } = await portfolioApi.getById(id)
      setPortfolio(data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load portfolio')
    } finally {
      setLoading(false)
    }
  }, [id])

  useEffect(() => { fetchPortfolio() }, [fetchPortfolio])

  return { portfolio, loading, error, refetch: fetchPortfolio, setPortfolio }
}
