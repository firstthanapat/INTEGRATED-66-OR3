class TokenManager {
  constructor() {
    this.accessToken = null;
    this.isRefreshing = false;
    this.failedQueue = [];
  }

  // Get access token from localStorage
  getAccessToken() {
    if (!this.accessToken) {
      this.accessToken = localStorage.getItem('access_token');
    }
    return this.accessToken;
  }

  // Set access token to localStorage
  setAccessToken(token) {
    this.accessToken = token;
    localStorage.setItem('access_token', token);
    
    // Also store nickname from token
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      console.log('TokenManager.setAccessToken - JWT payload:', payload);
      if (payload.nickname) {
        localStorage.setItem('userNickname', payload.nickname);
        console.log('TokenManager.setAccessToken - nickname stored:', payload.nickname);
      } else {
        console.log('TokenManager.setAccessToken - no nickname in payload');
      }
    } catch (error) {
      console.error('Error storing nickname from token:', error);
    }
  }

  // Clear all tokens from localStorage
  clearTokens() {
    this.accessToken = null;
    localStorage.removeItem('access_token');
    localStorage.removeItem('userNickname');
  }

  // Check if user is authenticated
  isAuthenticated() {
    return !!this.getAccessToken();
  }

  // Check if token is expired
  isTokenExpired(token) {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.exp * 1000 < Date.now();
    } catch (error) {
      console.error('Error parsing token:', error);
      return true;
    }
  }

  // Get user role from access token
  getUserRole() {
    const token = this.getAccessToken();
    if (!token) return null;
    
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.role || null;
    } catch (error) {
      console.error('Error parsing token:', error);
      return null;
    }
  }

  // Get user ID from access token
  getUserId() {
    const token = this.getAccessToken();
    if (!token) return null;
    
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.id || null;
    } catch (error) {
      console.error('Error parsing token:', error);
      return null;
    }
  }

  // Get user nickname from access token
  getNickname() {
    const token = this.getAccessToken();
    if (!token) return null;
    
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.nickname || null;
    } catch (error) {
      console.error('Error parsing token:', error);
      return null;
    }
  }

  // Process failed requests queue after token refresh
  processQueue(error, token = null) {
    this.failedQueue.forEach(prom => {
      if (error) {
        prom.reject(error);
      } else {
        prom.resolve(token);
      }
    });
    
    this.failedQueue = [];
  }

  // Refresh access token using refresh token from HTTP-only cookie
  async refreshAccessToken() {
    if (this.isRefreshing) {
      return new Promise((resolve, reject) => {
        this.failedQueue.push({ resolve, reject });
      });
    }

    this.isRefreshing = true;

    try {
      const response = await fetch(`${import.meta.env.VITE_API_URL}/v2/auth/refresh`, {
        method: 'POST',
        headers: { 'Accept': 'application/json' },
        credentials: 'include'
      });

            if (response.ok) {
              const data = await response.json();
              if (data?.access_token) {
                this.setAccessToken(data.access_token); // This will also store nickname
                this.processQueue(null, data.access_token);
                return data.access_token;
              } else {
                throw new Error('No access token in response');
              }
            } else {
              throw new Error('Refresh failed');
            }
    } catch (error) {
      this.processQueue(error, null);
      this.clearTokens();
      window.location.href = '/signin';
      throw error;
    } finally {
      this.isRefreshing = false;
    }
  }

  // Get valid access token (auto refresh if expired)
  async getValidToken() {
    const token = this.getAccessToken();
    
    if (!token) {
      throw new Error('No access token found');
    }

    // Check if token is expired (with 5 minute buffer)
    if (this.isTokenExpired(token)) {
      console.log('Token expired, refreshing...');
      return await this.refreshAccessToken();
    }

    return token;
  }

  // Make authenticated HTTP request with auto token refresh
  async authenticatedRequest(url, options = {}) {
    try {
      // Get valid token (auto refresh if needed)
      const token = await this.getValidToken();
      
      // Add Authorization header
      options.headers = {
        ...options.headers,
        'Authorization': `Bearer ${token}`
      };

      // Make request
      let response = await fetch(url, options);

      // If 401, try to refresh and retry once
      if (response.status === 401) {
        console.log('401 error, attempting token refresh...');
        
        // If already refreshing, queue this request
        if (this.isRefreshing) {
          return new Promise((resolve, reject) => {
            this.failedQueue.push({ resolve, reject });
          }).then(newToken => {
            // Retry with new token
            options.headers = {
              ...options.headers,
              'Authorization': `Bearer ${newToken}`
            };
            return fetch(url, options);
          });
        }

        // Try to refresh token
        const newToken = await this.refreshAccessToken();
        
        // Retry original request with new token
        options.headers = {
          ...options.headers,
          'Authorization': `Bearer ${newToken}`
        };
        response = await fetch(url, options);
      }

      return response;
    } catch (error) {
      console.error('Authenticated request failed:', error);
      throw error;
    }
  }

  // Logout: clear tokens and call logout API
  async logout() {
    try {
      await fetch(`${import.meta.env.VITE_API_URL}/v2/auth/logout`, {
        method: 'POST',
        credentials: 'include'
      });
    } catch (error) {
      console.error('Logout API call failed:', error);
    } finally {
      this.clearTokens();
    }
  }
}

// Create singleton instance
const tokenManager = new TokenManager();

export default tokenManager;
