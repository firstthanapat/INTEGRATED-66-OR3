import tokenManager from '@/libs/TokenManager';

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
        // Login successful - return tokens
        const loginData = await response.json();
        console.log('Login success, tokens received:', loginData);
        
        // Store access token using TokenManager (this will also store nickname)
        if (loginData.access_token) {
          tokenManager.setAccessToken(loginData.access_token);
        }
        
        return loginData;
      } else {
        // Login failed with other status codes
        console.log('Login failed with status:', response.status);
        return null;
      }
    } catch (error) {
      console.error('User login error:', error);
      // Re-throw known HTTP errors so caller can handle (e.g., 401/403)
      if (error && typeof error.status !== 'undefined') {
        throw error;
      }
      // Network or unexpected errors: return null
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
      tokenManager.clearTokens();
      return response.status;
    } catch (e) {
      // Network issues: still clear local
      tokenManager.clearTokens();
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
      if (data?.access_token) {
        localStorage.setItem('access_token', data.access_token);
      }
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
   * Get stored access token from localStorage
   * @returns {string|null} Access token or null if not found
   */
  getAccessToken() {
    return tokenManager.getAccessToken();
  }

  /**
   * Get stored refresh token from localStorage
   * @returns {string|null} Refresh token or null if not found
   */
  getRefreshToken() {
    return localStorage.getItem('refresh_token');
  }


  /**
   * Check if user is authenticated (has access token)
   * @returns {boolean} True if user has access token
   */
  isAuthenticated() {
    return tokenManager.isAuthenticated();
  }

  async getProfile(userId) {
    const res = await tokenManager.authenticatedRequest(`${this.baseUrl}/v2/users/${userId}`);
    const data = await res.json();
    if (!res.ok) throw data;
    return data;
  }


  async updateProfile(userId, payload) {
    const res = await tokenManager.authenticatedRequest(`${this.baseUrl}/v2/users/${userId}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(payload),
    });
    const data = await res.json();
    if (!res.ok) throw data;
    return data;
  }


  /**
   * Get user role from access token
   * @returns {string|null} User role (SELLER/BUYER) or null if not authenticated
   */
  getUserRole() {
    return tokenManager.getUserRole();
  }

  /**
   * Get user ID from access token
   * @returns {number|null} User ID or null if not authenticated
   */
  getUserId() {
    return tokenManager.getUserId();
  }

  /**
   * Get user nickname from access token
   * @returns {string|null} User nickname or null if not authenticated
   */
  getNickname() {
    return tokenManager.getNickname();
  }

}
