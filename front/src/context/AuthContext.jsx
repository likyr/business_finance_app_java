/* eslint-disable react-refresh/only-export-components */
import { createContext, useContext, useState, useMemo, useEffect } from 'react'
import { clearTokens, fetchWithAuth, getAccessToken } from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
    const [user, setUser] = useState(null)
    const [authReady, setAuthReady] = useState(false)

    useEffect(() => {
        let cancelled = false
        async function bootstrap() {
            if (!getAccessToken()) {
                setAuthReady(true)
                return
            }
            try {
                const res = await fetchWithAuth('/api/auth/me')
                if (res.ok) {
                    const u = await res.json()
                    if (!cancelled) setUser(u)
                } else {
                    clearTokens()
                }
            } catch {
                clearTokens()
            } finally {
                if (!cancelled) setAuthReady(true)
            }
        }
        bootstrap()
        return () => {
            cancelled = true
        }
    }, [])

    const value = useMemo(() => ({ user, setUser, authReady }), [user, authReady])
    return (
        <AuthContext.Provider value={value}>
            {authReady ? children : null}
        </AuthContext.Provider>
    )
}

export function useAuth() {
    const ctx = useContext(AuthContext)
    if (!ctx) throw new Error('useAuth must be used within AuthProvider')
    return ctx
}
