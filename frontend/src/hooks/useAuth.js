import { useState, useEffect } from 'react'

export function useAuth() {
  const [token, setToken] = useState(() => localStorage.getItem('token'))
  const [user, setUser] = useState(() => {
    const userData = localStorage.getItem('user')
    return userData ? JSON.parse(userData) : null
  })

  const login = (authData) => {
    console.log('Setting auth data:', authData)
    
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
    
    console.log('Auth state updated')
  }

  const logout = () => {
    console.log('Logging out')
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    setToken(null)
    setUser(null)
    window.location.href = '/login'
  }

  // Sync state with localStorage changes
  useEffect(() => {
    const handleStorageChange = () => {
      const newToken = localStorage.getItem('token')
      const newUserData = localStorage.getItem('user')
      
      setToken(newToken)
      setUser(newUserData ? JSON.parse(newUserData) : null)
    }

    window.addEventListener('storage', handleStorageChange)
    return () => window.removeEventListener('storage', handleStorageChange)
  }, [])

  return { token, user, login, logout }
}
