import { useState, useEffect, useCallback } from 'react'
import { dashboardApi } from '../services/api'

export function useDashboard() {
  const [dashboard, setDashboard] = useState(null)
  const [loading, setLoading]     = useState(true)
  const [error, setError]         = useState(null)

  const fetchDashboard = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const { data } = await dashboardApi.get()
      setDashboard(data)
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to load dashboard')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => { fetchDashboard() }, [fetchDashboard])

  return { dashboard, loading, error, refetch: fetchDashboard }
}
