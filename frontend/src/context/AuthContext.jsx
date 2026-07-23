import { createContext, useContext, useState, useEffect, useCallback } from 'react'
import { useNavigate } from 'react-router-dom'
import { authApi } from '../services/api'
import toast from 'react-hot-toast'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser]       = useState(() => {
    try { return JSON.parse(localStorage.getItem('user')) } catch { return null }
  })
  const [loading, setLoading] = useState(false)
  const navigate              = useNavigate()

  // Handle forced logout from API interceptor
  useEffect(() => {
    const handler = () => logout(false)
    window.addEventListener('auth:logout', handler)
    return () => window.removeEventListener('auth:logout', handler)
  }, [])

  const login = useCallback(async (credentials) => {
    setLoading(true)
    try {
      const { data } = await authApi.login(credentials)
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data))
      setUser(data)
      toast.success(`Welcome back, ${data.name}!`)
      navigate('/dashboard')
    } finally {
      setLoading(false)
    }
  }, [navigate])

  const register = useCallback(async (formData) => {
    setLoading(true)
    try {
      const { data } = await authApi.register(formData)
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data))
      setUser(data)
      toast.success(`Account created! Welcome, ${data.name}!`)
      navigate('/dashboard')
    } finally {
      setLoading(false)
    }
  }, [navigate])

  const logout = useCallback((showToast = true) => {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setUser(null)
    if (showToast) toast.success('Signed out successfully')
    navigate('/login')
  }, [navigate])

  return (
    <AuthContext.Provider value={{ user, loading, login, register, logout, isAuthenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
