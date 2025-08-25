import { fetcher } from '@/libs/fetcher'

export class UserAPI {
  static async register(userData) {
    try {
      const response = await fetcher('/v2/users/register', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(userData)
      })

      if (!response.ok) {
        const errorData = await response.json()
        throw new Error(errorData.message || 'Registration failed')
      }

      return await response.json()
    } catch (error) {
      console.error('Registration error:', error)
      throw error
    }
  }

  static async checkEmailAvailability(email) {
    try {
      const response = await fetcher(`/v1/users/check-email?email=${encodeURIComponent(email)}`)
      return response.ok
    } catch (error) {
      console.error('Email check error:', error)
      return false
    }
  }

  static async checkNicknameAvailability(nickname) {
    try {
      const response = await fetcher(`/v1/users/check-nickname?nickname=${encodeURIComponent(nickname)}`)
      return response.ok
    } catch (error) {
      console.error('Nickname check error:', error)
      return false
    }
  }
}

