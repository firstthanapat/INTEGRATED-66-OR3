export default class UsersAPI {
  constructor(baseUrl) {
    this.baseUrl = baseUrl;
  }

  /**
   * Register a new user (BUYER or SELLER)
   * @param {FormData} formData - Form data containing user registration information
   * @returns {Promise<Object>} Registration response
   */
  async registerUser(formData) {
    try {
      console.log('UsersAPI.registerUser called');
      console.log('URL:', `${this.baseUrl}/v2/users/register`);
      console.log('FormData:', formData);
      
      const response = await fetch(`${this.baseUrl}/v2/users/register`, {
        method: 'POST',
        body: formData,
        // Don't set Content-Type header for FormData, browser will set it automatically
      });
      
      console.log('Response status:', response.status);
      console.log('Response ok:', response.ok);
      
      if (!response.ok) {
        const errorData = await response.json();
        console.log('Error data:', errorData);
        throw new Error(errorData.message || 'Registration failed');
      }
      
      const result = await response.json();
      console.log('Success result:', result);
      return result;
    } catch (error) {
      console.error('User registration error:', error);
      throw error;
    }
  }

  /**
   * Login user with email and password
   * @param {string} email - User email
   * @param {string} password - User password
   * @returns {Promise<boolean>} Login success status
   */
  async loginUser(email, password) {
    try {
      console.log('UsersAPI.loginUser called');
      console.log('URL:', `${this.baseUrl}/login`);
      console.log('Email:', email);
      
      const response = await fetch(`${this.baseUrl}/login`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ email, password }),
      });
      
      console.log('Response status:', response.status);
      console.log('Response ok:', response.ok);
      
      if (response.status === 400) {
        // Validation error - throw with status for proper error handling
        const errorData = await response.json().catch(() => null);
        const error = new Error(errorData?.message || 'Validation failed');
        error.status = 400;
        throw error;
      }
      
      return response.ok; // Returns true for 200, false for 401
    } catch (error) {
      console.error('User login error:', error);
      if (error.status === 400) {
        throw error; // Re-throw validation errors
      }
      return false;
    }
  }

  /**
   * Verify user email with verification token
   * @param {string} token - Verification token from email
   * @returns {Promise<Object>} Verification response
   */
  async verifyEmail(token) {
    try {
      console.log('UsersAPI.verifyEmail called');
      console.log('URL:', `${this.baseUrl}/v2/users/verify-email`);
      console.log('Token:', token);
      
      const response = await fetch(`${this.baseUrl}/v2/users/verify-email`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: `token=${encodeURIComponent(token)}`,
      });
      
      console.log('Response status:', response.status);
      console.log('Response ok:', response.ok);
      
      if (!response.ok) {
        const errorData = await response.json();
        console.log('Error data:', errorData);
        throw new Error(errorData.message || 'Email verification failed');
      }
      
      const result = await response.json();
      console.log('Success result:', result);
      return result;
    } catch (error) {
      console.error('Email verification error:', error);
      throw error;
    }
  }
}
