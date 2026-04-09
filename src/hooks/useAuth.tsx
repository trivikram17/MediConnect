import { createContext, useContext, useEffect, useState } from 'react'

type UserRole = 'PATIENT' | 'DOCTOR' | 'ADMIN'

interface UserData {
  email: string
  fullName: string
  role: UserRole
  userId: number
}

interface AuthContextType {
  user: UserData | null
  token: string | null
  loading: boolean
  signUp: (email: string, password: string, role: UserRole, userData?: any) => Promise<{ error: any }>
  signIn: (email: string, password: string) => Promise<{ error: any }>
  signOut: () => Promise<void>
  refreshProfile: () => Promise<void>
}

const AuthContext = createContext<AuthContextType | undefined>(undefined)
const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8081/api'

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<UserData | null>(null)
  const [token, setToken] = useState<string | null>(null)
  const [loading, setLoading] = useState(true)

  // Load token from localStorage on mount
  useEffect(() => {
    const savedToken = localStorage.getItem('jwtToken')
    const savedUser = localStorage.getItem('user')
    if (savedToken && savedUser) {
      setToken(savedToken)
      setUser(JSON.parse(savedUser))
    }
    setLoading(false)
  }, [])

  const refreshProfile = async () => {
    // Profile is loaded from auth response, no need to refresh separately
  }

  const signUp = async (email: string, password: string, role: UserRole, userData?: any) => {
    try {
      const fullName = userData?.fullName || `${userData?.firstName || ''} ${userData?.lastName || ''}`.trim() || ''
      
      const response = await fetch(`${API_URL}/auth/signup`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          email,
          password,
          fullName,
          role,
          phone: userData?.phone || ''
        })
      })

      if (!response.ok) {
        const message = await response.text()
        return { error: { message: message || 'Signup failed' } }
      }

      const data = await response.json()
      const userData_ = {
        email: data.email,
        fullName: data.fullName,
        role: data.role as UserRole,
        userId: data.userId
      }

      localStorage.setItem('jwtToken', data.token)
      localStorage.setItem('user', JSON.stringify(userData_))
      setToken(data.token)
      setUser(userData_)

      return { error: null }
    } catch (error) {
      return { error }
    }
  }

  const signIn = async (email: string, password: string) => {
    try {
      const response = await fetch(`${API_URL}/auth/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email, password })
      })

      if (!response.ok) {
        const message = await response.text()
        return { error: { message: message || 'Invalid email or password' } }
      }

      const data = await response.json()
      const userData_ = {
        email: data.email,
        fullName: data.fullName,
        role: data.role as UserRole,
        userId: data.userId
      }

      localStorage.setItem('jwtToken', data.token)
      localStorage.setItem('user', JSON.stringify(userData_))
      setToken(data.token)
      setUser(userData_)

      return { error: null }
    } catch (error) {
      return { error }
    }
  }

  const signOut = async () => {
    localStorage.removeItem('jwtToken')
    localStorage.removeItem('user')
    setToken(null)
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{
      user,
      token,
      loading,
      signUp,
      signIn,
      signOut,
      refreshProfile
    }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}