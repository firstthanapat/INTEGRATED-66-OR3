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
      console.log('URL:', `${this.baseUrl}/v2/auth/register`);
      console.log('FormData:', formData);
      
      const response = await fetch(`${this.baseUrl}/v2/auth/register`, {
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
   * @returns {Promise<Object|null>} Login response with tokens or null if failed
   */
  async loginUser(email, password) {
    try {
      console.log('UsersAPI.loginUser called');
      console.log('URL:', `${this.baseUrl}/v2/auth/login`);
      console.log('Email:', email);
      
      const response = await fetch(`${this.baseUrl}/v2/auth/login`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Accept': 'application/json',
        },
        credentials: 'include',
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
      
      if (response.status === 401) {
        // Authentication failed - extract error message from response
        const errorData = await response.json().catch(() => null);
        const error = new Error(errorData?.message || 'Authentication failed');
        error.status = 401;
        throw error;
      }
      
      if (response.status === 403) {
        // Account not activated - extract error message from response
        const errorData = await response.json().catch(() => null);
        const error = new Error(errorData?.message || 'Account not activated');
        error.status = 403;
        throw error;
      }
      
      if (response.ok) {
        // Login successful - tokens are stored in HttpOnly cookies
        const loginData = await response.json();
        console.log('Login success, tokens stored in HttpOnly cookies:', loginData);
        
        // Store user info in localStorage for UI display
        if (loginData.nickname) {
          localStorage.setItem('userNickname', loginData.nickname);
        }
        if (loginData.role) {
          localStorage.setItem('userRole', loginData.role);
        }
        if (loginData.id) {
          localStorage.setItem('userId', loginData.id.toString());
        }
        
        return loginData;
      } else {
        // Login failed with other status codes
        console.log('Login failed with status:', response.status);
        return null;
      }
    } catch (error) {
      console.error('User login error:', error);
      if (error.status === 400) {
        throw error; // Re-throw validation errors
      }
      return null;
    }
  }

  /**
   * Logout: clear refresh_token cookie on server and local access token
   */
  async logout() {
    try {
      const response = await fetch(`${this.baseUrl}/v2/auth/logout`, {
        method: 'POST',
        credentials: 'include'
      });
      // Regardless of server response, clear local access token
      this.clearTokens();
      return response.status;
    } catch (e) {
      // Network issues: still clear local
      this.clearTokens();
      return 0;
    }
  }

  /**
   * Ask server to refresh access token using HttpOnly cookie
   */
  async refreshAccessToken() {
    try {
      const response = await fetch(`${this.baseUrl}/v2/auth/refresh`, {
        method: 'POST',
        headers: { 'Accept': 'application/json' },
        credentials: 'include'
      });
      if (!response.ok) return null;
      const data = await response.json();
      // No need to store access token in localStorage - it's in HttpOnly cookie
      return data;
    } catch (e) {
      return null;
    }
  }

  /**
   * Verify user email with verification token using POST method
   * @param {string} token - Verification token from email
   * @returns {Promise<Object>} Verification response
   */
  async verifyEmail(token) {
    try {
      console.log('UsersAPI.verifyEmail called');
      console.log('URL:', `${this.baseUrl}/v2/auth/verify-email`);
      console.log('Token:', token);
      
      const response = await fetch(`${this.baseUrl}/v2/auth/verify-email?token=${encodeURIComponent(token)}`, {
        method: 'POST',
        headers: {
          'Accept': 'application/hal+json',
        },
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

  /**
   * Verify user email with verification token using GET method (for email links)
   * @param {string} token - Verification token from email
   * @returns {Promise<Object>} Verification response
   */
  async verifyEmailGet(token) {
    try {
      console.log('UsersAPI.verifyEmailGet called');
      console.log('URL:', `${this.baseUrl}/v2/auth/verify-email`);
      console.log('Token:', token);
      
      const response = await fetch(`${this.baseUrl}/v2/auth/verify-email?token=${encodeURIComponent(token)}`, {
        method: 'GET',
        headers: {
          'Accept': 'application/hal+json',
        },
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

  /**
   * Check if user is authenticated by calling server
   * @returns {Promise<boolean>} True if user is authenticated
   */
  async isAuthenticated() {
    try {
      // Try to get current user ID from localStorage first
      const userId = localStorage.getItem('userId');
      if (!userId) {
        return false;
      }
      
      const response = await fetch(`${this.baseUrl}/v2/users/${userId}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
          'Accept': 'application/json'
        }
      });
      return response.ok;
    } catch (error) {
      console.error('Error checking authentication:', error);
      return false;
    }
  }

  /**
   * Get current user info from server
   * @returns {Promise<Object|null>} User info or null if not authenticated
   */
  async getCurrentUser() {
    try {
      // Try to get current user ID from localStorage first
      const userId = localStorage.getItem('userId');
      if (!userId) {
        return null;
      }
      
      const response = await fetch(`${this.baseUrl}/v2/users/${userId}`, {
        method: 'GET',
        credentials: 'include',
        headers: {
          'Accept': 'application/json'
        }
      });
      
      if (!response.ok) {
        return null;
      }
      
      const userData = await response.json();
      
      // Update localStorage with fresh user data
      if (userData.nickname) {
        localStorage.setItem('userNickname', userData.nickname);
      }
      if (userData.role) {
        localStorage.setItem('userRole', userData.role);
      }
      if (userData.id) {
        localStorage.setItem('userId', userData.id.toString());
      }
      
      return userData;
    } catch (error) {
      console.error('Error getting current user:', error);
      return null;
    }
  }

  /**
   * Clear stored user data from localStorage
   */
  clearTokens() {
    localStorage.removeItem('userNickname');
    localStorage.removeItem('userRole');
    localStorage.removeItem('userId');
  }

  async getProfile(userId) {
    const res = await fetch(`${this.baseUrl}/v2/users/${userId}`, {
      method: 'GET',
      credentials: 'include',
      headers: {
        'Accept': 'application/json'
      }
    });
    const data = await res.json();
    if (!res.ok) throw data;
    return data;
  }

  async updateProfile(userId, payload) {
    const res = await fetch(`${this.baseUrl}/v2/users/${userId}`, {
      method: 'PUT',
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
        'Accept': 'application/json'
      },
      body: JSON.stringify(payload),
    });
    const data = await res.json();
    if (!res.ok) throw data;
    return data;
  }


  /**
   * Get user role from localStorage (cached)
   * @returns {string|null} User role (SELLER/BUYER) or null if not authenticated
   */
  getUserRole() {
    return localStorage.getItem('userRole');
  }

  /**
   * Get user ID from localStorage (cached)
   * @returns {string|null} User ID or null if not authenticated
   */
  getUserId() {
    return localStorage.getItem('userId');
  }

}
