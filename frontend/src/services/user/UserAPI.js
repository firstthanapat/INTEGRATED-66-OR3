export default class UserAPI {
  constructor(baseUrl) {
    this.baseUrl = baseUrl;
  }

  async register(userData) {
    try {
      // Convert JSON to FormData for @ModelAttribute
      const formData = new FormData();
      formData.append('userType', userData.userType);
      formData.append('nickName', userData.nickName);
      formData.append('email', userData.email);
      formData.append('password', userData.password);
      formData.append('fullName', userData.fullName);
      
      if (userData.phoneNumber) formData.append('phoneNumber', userData.phoneNumber);
      if (userData.bankAccount) formData.append('bankAccount', userData.bankAccount);
      if (userData.bankName) formData.append('bankName', userData.bankName);
      if (userData.idCardNumber) formData.append('idCardNumber', userData.idCardNumber);
      
      // Handle ID card images - send actual files instead of base64
      if (userData.idCardImageFront) {
        // If it's a base64 string, convert to file
        if (typeof userData.idCardImageFront === 'string' && userData.idCardImageFront.startsWith('data:')) {
          const response = await fetch(userData.idCardImageFront);
          const blob = await response.blob();
          const file = new File([blob], 'id-card-front.jpg', { type: 'image/jpeg' });
          formData.append('idCardImageFront', file);
        } else if (userData.idCardImageFront instanceof File) {
          formData.append('idCardImageFront', userData.idCardImageFront);
        }
      }
      
      if (userData.idCardImageBack) {
        // If it's a base64 string, convert to file
        if (typeof userData.idCardImageBack === 'string' && userData.idCardImageBack.startsWith('data:')) {
          const response = await fetch(userData.idCardImageBack);
          const blob = await response.blob();
          const file = new File([blob], 'id-card-back.jpg', { type: 'image/jpeg' });
          formData.append('idCardImageBack', file);
        } else if (userData.idCardImageBack instanceof File) {
          formData.append('idCardImageBack', userData.idCardImageBack);
        }
      }
      
      const response = await fetch(`${this.baseUrl}/v2/users/register`, {
        method: 'POST',
        body: formData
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

