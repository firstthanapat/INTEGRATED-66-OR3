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
      console.log('URL:', `${this.baseUrl}/or3/itb-mshop/v2/users/register`);
      console.log('FormData:', formData);
      
      const response = await fetch(`${this.baseUrl}/or3/itb-mshop/v2/users/register`, {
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
   * Check if nickname exists
   * @param {string} nickname - Nickname to check
   * @returns {Promise<boolean>} True if nickname exists
   */
  async checkNicknameExists(nickname) {
    try {
      const response = await fetch(`${this.baseUrl}/or3/itb-mshop/v2/users/check-nickname?nickname=${encodeURIComponent(nickname)}`, {
        method: 'GET'
      });
      
      if (!response.ok) {
        return false;
      }
      
      const data = await response.json();
      return data.exists;
    } catch (error) {
      console.error('Check nickname error:', error);
      return false;
    }
  }

  /**
   * Check if email exists
   * @param {string} email - Email to check
   * @returns {Promise<boolean>} True if email exists
   */
  async checkEmailExists(email) {
    try {
      const response = await fetch(`${this.baseUrl}/or3/itb-mshop/v2/users/check-email?email=${encodeURIComponent(email)}`, {
        method: 'GET'
      });
      
      if (!response.ok) {
        return false;
      }
      
      const data = await response.json();
      return data.exists;
    } catch (error) {
      console.error('Check email error:', error);
      return false;
    }
  }

  /**
   * Get user profile by ID
   * @param {number} userId - User ID
   * @returns {Promise<Object>} User profile data
   */
  async getUserProfile(userId) {
    try {
      const response = await fetch(`${this.baseUrl}/or3/itb-mshop/v2/users/${userId}`, {
        method: 'GET'
      });
      
      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Failed to get user profile');
      }
      
      return await response.json();
    } catch (error) {
      console.error('Get user profile error:', error);
      throw error;
    }
  }

  /**
   * Update user profile
   * @param {number} userId - User ID
   * @param {FormData} formData - Form data containing updated user information
   * @returns {Promise<Object>} Updated user data
   */
  async updateUserProfile(userId, formData) {
    try {
      const response = await fetch(`${this.baseUrl}/or3/itb-mshop/v2/users/${userId}`, {
        method: 'PUT',
        body: formData
      });
      
      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Failed to update user profile');
      }
      
      return await response.json();
    } catch (error) {
      console.error('Update user profile error:', error);
      throw error;
    }
  }

  /**
   * Delete user account
   * @param {number} userId - User ID
   * @returns {Promise<boolean>} True if deletion successful
   */
  async deleteUser(userId) {
    try {
      const response = await fetch(`${this.baseUrl}/or3/itb-mshop/v2/users/${userId}`, {
        method: 'DELETE'
      });
      
      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Failed to delete user');
      }
      
      return true;
    } catch (error) {
      console.error('Delete user error:', error);
      throw error;
    }
  }

  /**
   * Get all users (for admin purposes)
   * @param {Object} params - Query parameters (page, size, userType, etc.)
   * @returns {Promise<Object>} Paginated users list
   */
  async getAllUsers(params = {}) {
    try {
      const queryString = new URLSearchParams(params).toString();
      const url = queryString ? `${this.baseUrl}/or3/itb-mshop/v2/users?${queryString}` : `${this.baseUrl}/or3/itb-mshop/v2/users`;
      
      const response = await fetch(url, {
        method: 'GET'
      });
      
      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Failed to get users');
      }
      
      return await response.json();
    } catch (error) {
      console.error('Get all users error:', error);
      throw error;
    }
  }

  /**
   * Verify email with JWT token
   * @param {string} jwtToken - JWT verification token
   * @returns {Promise<Object>} Verification response
   */
  async verifyEmail(jwtToken) {
    try {
      const response = await fetch(`${this.baseUrl}/or3/itb-mshop/v2/users/verify-email?token=${encodeURIComponent(jwtToken)}`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        }
      });
      
      if (!response.ok) {
        const errorData = await response.json();
        const error = new Error(errorData.message || 'Email verification failed');
        error.response = response;
        throw error;
      }
      
      const data = await response.json();
      return data;
    } catch (error) {
      console.error('Error verifying email:', error);
      throw error;
    }
  }

  /**
   * Resend verification email
   * @param {string} email - User email
   * @returns {Promise<Object>} Resend verification response
   */
  async resendVerificationEmail(email) {
    try {
      const response = await fetch(`${this.baseUrl}/or3/itb-mshop/v2/users/resend-verification?email=${encodeURIComponent(email)}`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        }
      });
      
      if (!response.ok) {
        const errorData = await response.json();
        const error = new Error(errorData.message || 'Failed to resend verification email');
        error.response = response;
        throw error;
      }
      
      const data = await response.json();
      return data;
    } catch (error) {
      console.error('Error resending verification email:', error);
      throw error;
    }
  }
}
