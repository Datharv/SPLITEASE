import { createContext, useContext, useState, useEffect } from 'react'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('token'))
  const [user, setUser] = useState(() => {
    const userData = localStorage.getItem('user')
    return userData ? JSON.parse(userData) : null
  })

  const login = (authData) => {
    console.log('Login called with:', authData)
    
    const userData = {
      userId: authData.userId,
      username: authData.username,
      email: authData.email,
      fullName: authData.fullName
    }
    
    localStorage.setItem('token', authData.token)
    localStorage.setItem('user', JSON.stringify(userData))
    
    setToken(authData.token)
    setUser(userData)
    
    console.log('Auth state updated - token:', authData.token.substring(0, 20) + '...')
  }

  const logout = () => {
    console.log('Logout called')
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setToken(null)
    setUser(null)
  }

  const value = {
    token,
    user,
    login,
    logout,
    isAuthenticated: !!token
  }

  console.log('AuthProvider render - isAuthenticated:', !!token)

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider')
  }
  return context
}
