export default class UserAPI {
  constructor(baseUrl) {
    this.baseUrl = baseUrl;
  }

  async register(userData) {
    try {
      const response = await fetch(`${this.baseUrl}/v2/users/register`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(userData)
      });

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Registration failed');
      }

      return await response.json();
    } catch (error) {
      console.error('Registration error:', error);
      throw error;
    }
  }

  async checkEmailAvailability(email) {
    try {
      const response = await fetch(`${this.baseUrl}/v1/users/check-email?email=${encodeURIComponent(email)}`);
      return response.ok;
    } catch (error) {
      console.error('Email check error:', error);
      return false;
    }
  }

  async checkNicknameAvailability(nickname) {
    try {
      const response = await fetch(`${this.baseUrl}/v1/users/check-nickname?nickname=${encodeURIComponent(nickname)}`);
      return response.ok;
    } catch (error) {
      console.error('Nickname check error:', error);
      return false;
    }
  }
}

