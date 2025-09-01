<template>
  <div class="min-h-screen bg-gray-50 py-12">
    <!-- Success Message -->
    <SuccessMessage 
      :message="successMessage" 
      @close="clearMessage"
    />

    <!-- Error Message -->
    <ErrorDisplay 
      :error="generalError" 
      :centered="true"
    />

    <div class="max-w-2xl mx-auto px-4">
      <!-- Header -->
      <div class="text-center mb-8">
        <h1 class="text-3xl font-bold text-gray-900">Create Your Account</h1>
        <p class="text-gray-600 mt-2">Join ITB-Mshop as a buyer or seller</p>
      </div>

      <!-- Registration Form -->
      <div class="bg-white rounded-lg shadow-md p-8">
        <form @submit.prevent="handleSubmit" class="space-y-6">
          <!-- Account Type Selection -->
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">
              Account Type <span class="text-red-500">*</span>
            </label>
            <div class="flex gap-4">
              <label class="flex items-center">
                <input
                  type="radio"
                  v-model="form.userType"
                  value="BUYER"
                  class="mr-2 text-blue-600"
                  required
                />
                <span class="text-sm text-gray-700">Buyer</span>
              </label>
              <label class="flex items-center">
                <input
                  type="radio"
                  v-model="form.userType"
                  value="SELLER"
                  class="mr-2 text-blue-600"
                  required
                />
                <span class="text-sm text-gray-700">Seller</span>
              </label>
            </div>
          </div>

          <!-- Basic Fields -->
          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1" for="nickName">
                Nickname <span class="text-red-500">*</span>
              </label>
              <input
                type="text"
                v-model="form.nickName"
                name="nickName"
                id="nickName"
                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                :class="{ 'border-red-500': errors.nickName }"
                placeholder="Enter your nickname"
                required
                maxlength="50"
                @input="validateField('nickName', form.nickName)"
                @blur="handleBlur('nickName', $event)"
              />
              <div v-if="errors.nickName" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.nickName }}</div>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1" for="fullName">
                Full Name <span class="text-red-500">*</span>
              </label>
              <input
                type="text"
                v-model="form.fullName"
                name="fullName"
                id="fullName"
                class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                :class="{ 'border-red-500': errors.fullName }"
                placeholder="Enter your full name"
                required
                minlength="4"
                maxlength="40"
                @input="validateField('fullName', form.fullName)"
                @blur="handleBlur('fullName', $event)"
              />
              <div v-if="errors.fullName" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.fullName }}</div>
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="email">
              Email <span class="text-red-500">*</span>
            </label>
            <input
              type="email"
              v-model="form.email"
              name="email"
              id="email"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              :class="{ 'border-red-500': errors.email }"
              placeholder="Enter your email"
              required
              maxlength="100"
              @input="validateField('email', form.email)"
              @blur="handleBlur('email', $event)"
            />
            <div v-if="errors.email" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.email }}</div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1" for="password">
              Password <span class="text-red-500">*</span>
            </label>
            <input
              type="password"
              v-model="form.password"
              name="password"
              id="password"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              :class="{ 'border-red-500': errors.password }"
              placeholder="Enter your password"
              required
              minlength="8"
              @input="validateField('password', form.password)"
              @blur="handleBlur('password', $event)"
            />
            <div v-if="errors.password" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.password }}</div>
            <p class="text-xs text-gray-500 mt-1">
              Must be at least 8 characters with lowercase, uppercase, number, and special character
            </p>
          </div>

          <!-- Seller Specific Fields -->
          <div v-if="form.userType === 'SELLER'" class="space-y-6 border-t pt-6">
            <h3 class="text-lg font-medium text-gray-900">Seller Information</h3>
            
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1" for="phoneNumber">
                  Mobile Number <span class="text-red-500">*</span>
                </label>
                <input
                  type="tel"
                  v-model="form.phoneNumber"
                  name="phoneNumber"
                  id="phoneNumber"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  :class="{ 'border-red-500': errors.phoneNumber }"
                  placeholder="Enter mobile number"
                  required
                  maxlength="20"
                  @input="validateField('phoneNumber', form.phoneNumber)"
                  @blur="handleBlur('phoneNumber', $event)"
                />
                <div v-if="errors.phoneNumber" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.phoneNumber }}</div>
              </div>

              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1" for="idCardNumber">
                  National ID Number <span class="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  v-model="form.idCardNumber"
                  name="idCardNumber"
                  id="idCardNumber"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  :class="{ 'border-red-500': errors.idCardNumber }"
                  placeholder="Enter national ID number"
                  required
                  maxlength="50"
                  @input="validateField('idCardNumber', form.idCardNumber)"
                  @blur="handleBlur('idCardNumber', $event)"
                />
                <div v-if="errors.idCardNumber" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.idCardNumber }}</div>
              </div>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1" for="bankName">
                  Bank Name <span class="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  v-model="form.bankName"
                  name="bankName"
                  id="bankName"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  :class="{ 'border-red-500': errors.bankName }"
                  placeholder="Enter bank name"
                  required
                  maxlength="100"
                  @input="validateField('bankName', form.bankName)"
                  @blur="handleBlur('bankName', $event)"
                />
                <div v-if="errors.bankName" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.bankName }}</div>
              </div>

              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1" for="bankAccount">
                  Bank Account Number <span class="text-red-500">*</span>
                </label>
                <input
                  type="text"
                  v-model="form.bankAccount"
                  name="bankAccount"
                  id="bankAccount"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  :class="{ 'border-red-500': errors.bankAccount }"
                  placeholder="Enter bank account number"
                  required
                  maxlength="50"
                  @input="validateField('bankAccount', form.bankAccount)"
                  @blur="handleBlur('bankAccount', $event)"
                />
                <div v-if="errors.bankAccount" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.bankAccount }}</div>
              </div>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1" for="idCardImageFront">
                  National ID Front Photo <span class="text-red-500">*</span>
                </label>
                <input
                  type="file"
                  @change="handleFrontPhotoChange"
                  accept="image/*"
                  name="idCardImageFront"
                  id="idCardImageFront"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  :class="{ 'border-red-500': errors.idCardImageFront }"
                  required
                />
                <div v-if="errors.idCardImageFront" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.idCardImageFront }}</div>
                <!-- Preview for front photo -->
                <div v-if="previewFrontPhoto" class="mt-2">
                  <img :src="previewFrontPhoto" alt="Front ID Preview" class="w-32 h-20 object-cover rounded border" />
                </div>
              </div>

              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1" for="idCardImageBack">
                  National ID Back Photo <span class="text-red-500">*</span>
                </label>
                <input
                  type="file"
                  @change="handleBackPhotoChange"
                  accept="image/*"
                  name="idCardImageBack"
                  id="idCardImageBack"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  :class="{ 'border-red-500': errors.idCardImageBack }"
                  required
                />
                <div v-if="errors.idCardImageBack" class="mt-1 text-sm text-red-500 itbms-message">{{ errors.idCardImageBack }}</div>
                <!-- Preview for back photo -->
                <div v-if="previewBackPhoto" class="mt-2">
                  <img :src="previewBackPhoto" alt="Back ID Preview" class="w-32 h-20 object-cover rounded border" />
                </div>
              </div>
            </div>
          </div>

          <!-- Submit and Cancel Buttons -->
          <div class="flex gap-4 pt-6">
            <button
              type="submit"
              :disabled="!isFormValid || isSubmitting"
              class="flex-1 bg-blue-600 text-white py-2 px-4 rounded-md hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              <span v-if="isSubmitting">Submitting...</span>
              <span v-else>Submit</span>
            </button>
            <button
              type="button"
              @click="handleCancel"
              class="flex-1 bg-gray-300 text-gray-700 py-2 px-4 rounded-md hover:bg-gray-400 transition-colors"
            >
              Cancel
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import SuccessMessage from '@/components/common/SuccessMessage.vue'
import ErrorDisplay from '@/components/common/ErrorDisplay.vue'
import fetcher from '@/libs/fetcher'
import {
  validateNickname,
  validateEmail,
  validatePassword,
  validateFullName,
  validateMobileNumber,
  validateBankAccountNumber,
  validateBankName,
  validateNationalIdNumber,
  validateNationalIdPhoto
} from '@/utils/validation'

const router = useRouter()
const route = useRoute()

// Success message management
const successMessage = ref('')
const generalError = ref('')

const clearMessage = () => {
  successMessage.value = ''
  generalError.value = ''
}

const setMessageFromQuery = () => {
  if (route.query.message) {
    successMessage.value = route.query.message
    // ลบ message จาก query เพื่อไม่ให้แสดงซ้ำ
    router.replace({ query: { ...route.query, message: undefined } })
  }
}

// Form data
const form = ref({
  userType: 'BUYER',
  nickName: '',
  email: '',
  password: '',
  fullName: '',
  phoneNumber: '',
  bankAccount: '',
  bankName: '',
  idCardNumber: '',
  idCardImageFront: null,
  idCardImageBack: null
})

// Preview URLs for images
const previewFrontPhoto = ref('')
const previewBackPhoto = ref('')

// Error messages
const errors = ref({
  nickName: '',
  email: '',
  password: '',
  fullName: '',
  phoneNumber: '',
  bankAccount: '',
  bankName: '',
  idCardNumber: '',
  idCardImageFront: '',
  idCardImageBack: ''
})

const isSubmitting = ref(false)

// Validation function
const validateField = (field, value) => {
  // Clear general error when user starts typing
  if (generalError.value) {
    generalError.value = ''
  }
  
  switch (field) {
    case 'nickName':
      errors.value.nickName = validateNickname(value)
      break
    case 'email':
      errors.value.email = validateEmail(value)
      break
    case 'password':
      errors.value.password = validatePassword(value)
      break
    case 'fullName':
      errors.value.fullName = validateFullName(value)
      break
    case 'phoneNumber':
      if (form.value.userType === 'SELLER') {
        errors.value.phoneNumber = validateMobileNumber(value)
      } else {
        errors.value.phoneNumber = ''
      }
      break
    case 'bankAccount':
      if (form.value.userType === 'SELLER') {
        errors.value.bankAccount = validateBankAccountNumber(value)
      } else {
        errors.value.bankAccount = ''
      }
      break
    case 'bankName':
      if (form.value.userType === 'SELLER') {
        errors.value.bankName = validateBankName(value)
      } else {
        errors.value.bankName = ''
      }
      break
    case 'idCardNumber':
      if (form.value.userType === 'SELLER') {
        errors.value.idCardNumber = validateNationalIdNumber(value)
      } else {
        errors.value.idCardNumber = ''
      }
      break
  }
}

// Handle blur event
const handleBlur = (field, event) => {
  // Do not trim password field for security
  if (field === 'password') {
    validateField(field, form.value[field])
    return
  }
  
  const trimmed = form.value[field]?.trim();
  form.value[field] = trimmed;
  event.target.value = trimmed;
  validateField(field, form.value[field])
}

// Form validation
const isFormValid = computed(() => {
  const basicFieldsValid = !errors.value.nickName && 
                          !errors.value.email && 
                          !errors.value.password && 
                          !errors.value.fullName &&
                          form.value.userType &&
                          form.value.nickName && 
                          form.value.email && 
                          form.value.password && 
                          form.value.fullName

  if (form.value.userType === 'SELLER') {
    return basicFieldsValid && 
           !errors.value.phoneNumber && 
           !errors.value.bankAccount && 
           !errors.value.bankName && 
           !errors.value.idCardNumber &&
           !errors.value.idCardImageFront &&
           !errors.value.idCardImageBack &&
           form.value.phoneNumber && 
           form.value.bankAccount && 
           form.value.bankName && 
           form.value.idCardNumber &&
           form.value.idCardImageFront instanceof File &&
           form.value.idCardImageBack instanceof File
  }

  return basicFieldsValid
})

// Handle file uploads
const handleFrontPhotoChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    form.value.idCardImageFront = file
    errors.value.idCardImageFront = validateNationalIdPhoto(file, 'front')
    
    // Create preview
    const reader = new FileReader()
    reader.onload = (e) => {
      previewFrontPhoto.value = e.target.result
    }
    reader.readAsDataURL(file)
  } else {
    form.value.idCardImageFront = null
    previewFrontPhoto.value = ''
    errors.value.idCardImageFront = 'National ID front photo is required.'
  }
}

const handleBackPhotoChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    form.value.idCardImageBack = file
    errors.value.idCardImageBack = validateNationalIdPhoto(file, 'back')
    
    // Create preview
    const reader = new FileReader()
    reader.onload = (e) => {
      previewBackPhoto.value = e.target.result
    }
    reader.readAsDataURL(file)
  } else {
    form.value.idCardImageBack = null
    previewBackPhoto.value = ''
    errors.value.idCardImageBack = 'National ID back photo is required.'
  }
}

// Handle form submission
const handleSubmit = async () => {
  if (!isFormValid.value) {
    return
  }

  isSubmitting.value = true

  try {
    // Create FormData for API call
    const formData = new FormData()
    formData.append('userType', form.value.userType?.trim())
    formData.append('nickName', form.value.nickName?.trim())
    formData.append('email', form.value.email?.trim())
    formData.append('password', form.value.password) // Do not trim password for security
    formData.append('fullName', form.value.fullName?.trim())
    
    // Add seller-specific fields if user type is SELLER
    if (form.value.userType === 'SELLER') {
      formData.append('phoneNumber', form.value.phoneNumber?.trim())
      formData.append('bankAccount', form.value.bankAccount?.trim())
      formData.append('bankName', form.value.bankName?.trim())
      formData.append('idCardNumber', form.value.idCardNumber?.trim())
      
      if (form.value.idCardImageFront) {
        formData.append('idCardImageFront', form.value.idCardImageFront)
      }
      if (form.value.idCardImageBack) {
        formData.append('idCardImageBack', form.value.idCardImageBack)
      }
    }

    await fetcher.users.registerUser(formData)
    // Redirect to sale items with success message
    router.push({ 
      path: '/sale-items', 
      query: { message: 'The user account has been successfully registered.' } 
    })
  } catch (error) {
    console.error('Registration error:', error)
    
    // Clear any previous general error and field errors
    generalError.value = ''
    errors.value.email = ''
    errors.value.nickName = ''
    
    // Handle specific error cases - check for both email and nickname errors
    let hasSpecificError = false
    
    // Check for the new combined error message
    if (error.message && error.message.includes('Duplicate data found:')) {
      if (error.message.includes('Email already exists:')) {
        errors.value.email = 'This email is already registered. Please use a different email address.'
        hasSpecificError = true
      }
      if (error.message.includes('Nickname already exists:')) {
        errors.value.nickName = 'This nickname is already taken. Please choose a different nickname.'
        hasSpecificError = true
      }
    } else {
      // Fallback to old individual error messages
      if (error.message && error.message.includes('Email already exists')) {
        errors.value.email = 'This email is already registered. Please use a different email address.'
        hasSpecificError = true
      }
      
      if (error.message && error.message.includes('Nickname already exists')) {
        errors.value.nickName = 'This nickname is already taken. Please choose a different nickname.'
        hasSpecificError = true
      }
    }
    
    // If no specific errors were handled, show general error message
    if (!hasSpecificError) {
      generalError.value = 'Registration failed: ' + (error.message || 'An unexpected error occurred. Please try again.')
    }
  } finally {
    isSubmitting.value = false
  }
}

// Handle cancel
const handleCancel = () => {
  router.push('/')
}

// Reset form when account type changes
const resetSellerFields = () => {
  if (form.value.userType === 'BUYER') {
    form.value.phoneNumber = ''
    form.value.bankAccount = ''
    form.value.bankName = ''
    form.value.idCardNumber = ''
    form.value.idCardImageFront = null
    form.value.idCardImageBack = null
    
    // Clear previews
    previewFrontPhoto.value = ''
    previewBackPhoto.value = ''
    
    // Clear seller-specific errors
    errors.value.phoneNumber = ''
    errors.value.bankAccount = ''
    errors.value.bankName = ''
    errors.value.idCardNumber = ''
    errors.value.idCardImageFront = ''
    errors.value.idCardImageBack = ''
  }
}

// Watch for account type changes
watch(() => form.value.userType, resetSellerFields)

onMounted(() => {
  setMessageFromQuery()
})
</script>

<style scoped>
/* Additional custom styles if needed */
</style>
