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
}
