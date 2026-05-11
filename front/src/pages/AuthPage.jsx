import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { register, login, loginWithGoogle } from '../api/auth'
import { useAuth } from '../context/AuthContext'
import AuthForm from '../components/AuthForm'

const googleClientId = import.meta.env.VITE_GOOGLE_CLIENT_ID || ''

function AuthPage() {
    const [isRegisterMode, setIsRegisterMode] = useState(false)
    const [errorMessage, setErrorMessage] = useState('')
    const [successMessage, setSuccessMessage] = useState('')

    const { user, setUser, authReady } = useAuth()
    const navigate = useNavigate()

    useEffect(() => {
        if (!authReady || !user) return
        if (user.role === 'Admin') {
            navigate('/admin', { replace: true })
        } else {
            navigate('/user', { replace: true })
        }
    }, [authReady, user, navigate])

    const handleSubmit = async (email, password) => {
        setErrorMessage('')
        setSuccessMessage('')
        
        try {
            const apiCall = isRegisterMode ? register : login
            const data = await apiCall(email, password)

            // Ожидаем, что бэкенд вернёт user с ролью
            // Пример: { user: { id, email, role: 'User' | 'Admin' } }
            if (!data.user) {
                throw new Error('Ошибка: пользователь не получен от сервера')
            }
            
            setUser(data.user)
            setSuccessMessage(isRegisterMode ? 'Регистрация успешна!' : 'Вход выполнен успешно!')


            // Навигация на страницу согласно роли
            if (data.user.role === "Admin") {
                navigate('/admin', { replace: true })
            } else {
                navigate('/user', { replace: true })
            }
        } catch (error) {
            const errorText = error.message || 'Произошла ошибка. Попробуйте ещё раз.'
            setErrorMessage(errorText)
            console.error('Ошибка авторизации:', error)
            // Пробрасываем ошибку дальше, чтобы AuthForm мог обработать её
            throw error
        }
    }

    const handleGoogleCredential = async (credential) => {
        setErrorMessage('')
        setSuccessMessage('')
        try {
            const data = await loginWithGoogle(credential)
            if (!data.user) {
                throw new Error('Ошибка: пользователь не получен от сервера')
            }
            setUser(data.user)
            setSuccessMessage('Вход через Google выполнен!')
            if (data.user.role === 'Admin') {
                navigate('/admin', { replace: true })
            } else {
                navigate('/user', { replace: true })
            }
        } catch (error) {
            const errorText = error.message || 'Произошла ошибка. Попробуйте ещё раз.'
            setErrorMessage(errorText)
            console.error('Ошибка входа через Google:', error)
            throw error
        }
    }

    return (
        <AuthForm
            isRegisterMode={isRegisterMode}
            setIsRegisterMode={setIsRegisterMode}
            onSubmit={handleSubmit}
            onGoogleCredential={googleClientId ? handleGoogleCredential : undefined}
            onGoogleError={(msg) => setErrorMessage(msg)}
            errorMessage={errorMessage}
            successMessage={successMessage}
        />
    )
}

export default AuthPage

