import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage } from './useMessage'
import fetcher from '@/libs/fetcher'

export function useUsers() {
  const router = useRouter()
  const { showMessage } = useMessage()
  
  const isSubmitting = ref(false)
  const isLoading = ref(false)
  
  // Form data for registration
  const registrationForm = reactive({
    userType: '',
    nickName: '',
    email: '',
    password: '',
    fullName: '',
    phoneNumber: '',
    bankAccount: '',
    idCardNumber: '',
    idCardImageFront: null,
    idCardImageBack: null
  })
  
  // Form validation
  const formErrors = reactive({
    userType: '',
    nickName: '',
    email: '',
    password: '',
    fullName: '',
    phoneNumber: '',
    bankAccount: '',
    idCardNumber: '',
    idCardImageFront: '',
    idCardImageBack: ''
  })
  
  // Clear form errors
  const clearErrors = () => {
    Object.keys(formErrors).forEach(key => {
      formErrors[key] = ''
    })
  }
  
  // Validate form
  const validateForm = () => {
    clearErrors()
    let isValid = true
    
    // Basic validation
    if (!registrationForm.userType) {
      formErrors.userType = 'User type is required'
      isValid = false
    }
    
    if (!registrationForm.nickName || registrationForm.nickName.trim() === '') {
      formErrors.nickName = 'Nickname is required'
      isValid = false
    } else {
      const trimmedNickName = registrationForm.nickName.trim()
      if (trimmedNickName.length < 3 || trimmedNickName.length > 50) {
        formErrors.nickName = 'Nickname must be between 3 and 50 characters'
        isValid = false
      } else if (!/^[a-zA-Z0-9_]+$/.test(trimmedNickName)) {
        formErrors.nickName = 'Nickname can only contain letters, numbers, and underscores'
        isValid = false
      }
    }
    
    if (!registrationForm.email || registrationForm.email.trim() === '') {
      formErrors.email = 'Email is required'
      isValid = false
    } else {
      const trimmedEmail = registrationForm.email.trim()
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(trimmedEmail)) {
        formErrors.email = 'Please enter a valid email address'
        isValid = false
      }
    }
    
    if (!registrationForm.password) {
      formErrors.password = 'Password is required'
      isValid = false
    } else if (registrationForm.password.length < 8 || registrationForm.password.length > 20) {
      formErrors.password = 'Password must be between 8 and 20 characters'
      isValid = false
    } else if (!/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,20}$/.test(registrationForm.password)) {
      formErrors.password = 'Password must contain at least one lowercase letter, one uppercase letter, one digit, and one special character'
      isValid = false
    }
    
    if (!registrationForm.fullName || registrationForm.fullName.trim() === '') {
      formErrors.fullName = 'Full name is required'
      isValid = false
    } else {
      const trimmedFullName = registrationForm.fullName.trim()
      if (trimmedFullName.length < 3 || trimmedFullName.length > 100) {
        formErrors.fullName = 'Full name must be between 3 and 100 characters'
        isValid = false
      }
    }
    
    // Seller-specific validation
    if (registrationForm.userType === 'SELLER') {
      if (!registrationForm.phoneNumber || registrationForm.phoneNumber.trim() === '') {
        formErrors.phoneNumber = 'Phone number is required for seller accounts'
        isValid = false
      } else {
        const trimmedPhoneNumber = registrationForm.phoneNumber.trim()
        if (!/^0[0-9]{9}$/.test(trimmedPhoneNumber)) {
          formErrors.phoneNumber = 'Phone number must be 10 digits starting with 0'
          isValid = false
        }
      }
      
      if (!registrationForm.bankAccount || registrationForm.bankAccount.trim() === '') {
        formErrors.bankAccount = 'Bank account is required for seller accounts'
        isValid = false
      } else {
        const trimmedBankAccount = registrationForm.bankAccount.trim()
        if (trimmedBankAccount.length < 10 || trimmedBankAccount.length > 15) {
          formErrors.bankAccount = 'Bank account number must be 10-15 digits'
          isValid = false
        }
      }
      
      if (!registrationForm.idCardNumber || registrationForm.idCardNumber.trim() === '') {
        formErrors.idCardNumber = 'ID card number is required for seller accounts'
        isValid = false
      } else {
        const trimmedIdCardNumber = registrationForm.idCardNumber.trim()
        if (!/^[0-9]{13}$/.test(trimmedIdCardNumber)) {
          formErrors.idCardNumber = 'ID card number must be 13 digits'
          isValid = false
        }
      }
      
      if (!registrationForm.idCardImageFront) {
        formErrors.idCardImageFront = 'ID card front image is required for seller accounts'
        isValid = false
      }
      
      if (!registrationForm.idCardImageBack) {
        formErrors.idCardImageBack = 'ID card back image is required for seller accounts'
        isValid = false
      }
    }
    
    return isValid
  }
  
  // Register user
  const registerUser = async () => {
    console.log('registerUser called')
    
    // Trim all string fields before validation and submission
    if (registrationForm.nickName) registrationForm.nickName = registrationForm.nickName.trim()
    if (registrationForm.email) registrationForm.email = registrationForm.email.trim()
    if (registrationForm.password) registrationForm.password = registrationForm.password.trim()
    if (registrationForm.fullName) registrationForm.fullName = registrationForm.fullName.trim()
    if (registrationForm.phoneNumber) registrationForm.phoneNumber = registrationForm.phoneNumber.trim()
    if (registrationForm.bankAccount) registrationForm.bankAccount = registrationForm.bankAccount.trim()
    if (registrationForm.userType) registrationForm.userType = registrationForm.userType.trim()
    console.log('registrationForm:', registrationForm)
    
    if (!validateForm()) {
      console.log('Form validation failed')
      showMessage('Please fix the errors in the form', 'error')
      return false
    }
    
    console.log('Form validation passed')
    isSubmitting.value = true
    
    try {
      // Create FormData
      const formData = new FormData()
      formData.append('userType', registrationForm.userType)
      formData.append('nickName', registrationForm.nickName)
      formData.append('email', registrationForm.email)
      formData.append('password', registrationForm.password)
      formData.append('fullName', registrationForm.fullName)
      
      if (registrationForm.userType === 'SELLER') {
        formData.append('phoneNumber', registrationForm.phoneNumber)
        formData.append('bankAccount', registrationForm.bankAccount)
        formData.append('idCardNumber', registrationForm.idCardNumber)
        
        if (registrationForm.idCardImageFront) {
          formData.append('idCardImageFront', registrationForm.idCardImageFront)
        }
        if (registrationForm.idCardImageBack) {
          formData.append('idCardImageBack', registrationForm.idCardImageBack)
        }
      }
      
      console.log('FormData created:', formData)
      console.log('Calling users.registerUser...')
      
      // Call API using fetcher object
      const response = await fetcher.users.registerUser(formData)
      
      console.log('API response:', response)
      showMessage('Registration successful!', 'success')
      
      // Reset form
      resetForm()
      
      // Redirect to sale items gallery
      router.push('/sale-items-gallery')
      
      return response
    } catch (error) {
      console.error('Registration error:', error)
      showMessage(error.message || 'Registration failed. Please try again.', 'error')
      return false
    } finally {
      isSubmitting.value = false
    }
  }
  
  // Reset form
  const resetForm = () => {
    Object.keys(registrationForm).forEach(key => {
      if (key.includes('Image')) {
        registrationForm[key] = null
      } else {
        registrationForm[key] = ''
      }
    })
    clearErrors()
  }
  
  // Handle file upload
  const handleFileUpload = (event, fieldName) => {
    const file = event.target.files[0]
    if (file) {
      registrationForm[fieldName] = file
      formErrors[fieldName] = ''
    }
  }
  
  // Check if nickname exists
  const checkNicknameExists = async (nickname) => {
    if (!nickname || nickname.length < 3) return false
    
    try {
      return await fetcher.users.checkNicknameExists(nickname)
    } catch (error) {
      console.error('Check nickname error:', error)
      return false
    }
  }
  
  // Check if email exists
  const checkEmailExists = async (email) => {
    if (!email) return false
    
    try {
      return await fetcher.users.checkEmailExists(email)
    } catch (error) {
      console.error('Check email error:', error)
      return false
    }
  }
  
  // Get user profile
  const getUserProfile = async (userId) => {
    isLoading.value = true
    
    try {
      const user = await fetcher.users.getUserProfile(userId)
      return user
    } catch (error) {
      console.error('Get user profile error:', error)
      showMessage(error.message || 'Failed to get user profile', 'error')
      return null
    } finally {
      isLoading.value = false
    }
  }
  
  // Update user profile
  const updateUserProfile = async (userId, formData) => {
    isSubmitting.value = true
    
    try {
      const updatedUser = await fetcher.users.updateUserProfile(userId, formData)
      showMessage('Profile updated successfully!', 'success')
      return updatedUser
    } catch (error) {
      console.error('Update profile error:', error)
      showMessage(error.message || 'Failed to update profile', 'error')
      return null
    } finally {
      isSubmitting.value = false
    }
  }
  
  // Delete user
  const deleteUser = async (userId) => {
    if (!confirm('Are you sure you want to delete this user account? This action cannot be undone.')) {
      return false
    }
    
    isSubmitting.value = true
    
    try {
      await fetcher.users.deleteUser(userId)
      showMessage('User account deleted successfully!', 'success')
      return true
    } catch (error) {
      console.error('Delete user error:', error)
      showMessage(error.message || 'Failed to delete user account', 'error')
      return false
    } finally {
      isSubmitting.value = false
    }
  }
  
  // Get all users
  const getAllUsers = async (params = {}) => {
    isLoading.value = true
    
    try {
      const users = await fetcher.users.getAllUsers(params)
      return users
    } catch (error) {
      console.error('Get all users error:', error)
      showMessage(error.message || 'Failed to get users', 'error')
      return null
    } finally {
      isLoading.value = false
    }
  }
  
  return {
    // Reactive data
    registrationForm,
    formErrors,
    isSubmitting,
    isLoading,
    
    // Methods
    registerUser,
    resetForm,
    validateForm,
    clearErrors,
    handleFileUpload,
    checkNicknameExists,
    checkEmailExists,
    getUserProfile,
    updateUserProfile,
    deleteUser,
    getAllUsers
  }
}
