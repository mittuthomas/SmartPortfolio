import axios from 'axios'
import toast from 'react-hot-toast'

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
})

// Attach JWT token to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Global error handling
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || 'Something went wrong'

    if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      // Let the auth context handle redirect
      window.dispatchEvent(new Event('auth:logout'))
    } else if (status !== 404) {
      // 404s are handled per-call; surface everything else
      toast.error(message)
    }

    return Promise.reject(error)
  }
)

// ── Auth ──────────────────────────────────────────────────────────────────────
export const authApi = {
  login:    (data) => api.post('/auth/login', data),
  register: (data) => api.post('/auth/register', data),
}

// ── Dashboard ─────────────────────────────────────────────────────────────────
export const dashboardApi = {
  get: () => api.get('/dashboard'),
}

// ── Portfolios ────────────────────────────────────────────────────────────────
export const portfolioApi = {
  getAll:   ()           => api.get('/portfolios'),
  getById:  (id)         => api.get(`/portfolios/${id}`),
  create:   (data)       => api.post('/portfolios', data),
  update:   (id, data)   => api.put(`/portfolios/${id}`, data),
  delete:   (id)         => api.delete(`/portfolios/${id}`),
}

// ── Assets ────────────────────────────────────────────────────────────────────
export const assetApi = {
  getAll:      (portfolioId)             => api.get(`/portfolios/${portfolioId}/assets`),
  getById:     (portfolioId, assetId)    => api.get(`/portfolios/${portfolioId}/assets/${assetId}`),
  create:      (portfolioId, data)       => api.post(`/portfolios/${portfolioId}/assets`, data),
  update:      (portfolioId, assetId, data) =>
                                           api.put(`/portfolios/${portfolioId}/assets/${assetId}`, data),
  updatePrice: (portfolioId, assetId, price) =>
                                           api.patch(`/portfolios/${portfolioId}/assets/${assetId}/price`,
                                             { currentPrice: price }),
  delete:      (portfolioId, assetId)    => api.delete(`/portfolios/${portfolioId}/assets/${assetId}`),
}

// ── Transactions ──────────────────────────────────────────────────────────────
export const transactionApi = {
  getAll:    (portfolioId)                    => api.get(`/portfolios/${portfolioId}/transactions`),
  getById:   (portfolioId, txId)              => api.get(`/portfolios/${portfolioId}/transactions/${txId}`),
  create:    (portfolioId, data)              => api.post(`/portfolios/${portfolioId}/transactions`, data),
  update:    (portfolioId, txId, data)        => api.put(`/portfolios/${portfolioId}/transactions/${txId}`, data),
  delete:    (portfolioId, txId)              => api.delete(`/portfolios/${portfolioId}/transactions/${txId}`),
}

export default api
