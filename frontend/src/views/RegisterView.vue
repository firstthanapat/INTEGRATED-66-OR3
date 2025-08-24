<template>
  <div class="min-h-screen bg-gray-50 py-12">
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
              Account Type *
            </label>
            <div class="flex gap-4">
              <label class="flex items-center">
                <input
                  type="radio"
                  v-model="form.accountType"
                  value="BUYER"
                  class="mr-2 text-blue-600"
                  required
                />
                <span class="text-sm text-gray-700">Buyer</span>
              </label>
              <label class="flex items-center">
                <input
                  type="radio"
                  v-model="form.accountType"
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
              <label class="block text-sm font-medium text-gray-700 mb-2">
                Nickname *
              </label>
                             <input
                 type="text"
                 v-model="form.nickname"
                 name="nickname"
                 class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                 placeholder="Enter your nickname"
                 required
                 maxlength="50"
               />
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-2">
                Full Name *
              </label>
                             <input
                 type="text"
                 v-model="form.fullname"
                 name="fullname"
                 class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                 placeholder="Enter your full name"
                 required
                 minlength="4"
                 maxlength="40"
               />
            </div>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">
              Email *
            </label>
            <input
              type="email"
              v-model="form.email"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="Enter your email"
              required
              maxlength="100"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-2">
              Password *
            </label>
            <input
              type="password"
              v-model="form.password"
              class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="Enter your password"
              required
              minlength="8"
            />
            <p class="text-xs text-gray-500 mt-1">
              Must be at least 8 characters with lowercase, uppercase, number, and special character
            </p>
          </div>

          <!-- Seller Specific Fields -->
          <div v-if="form.accountType === 'SELLER'" class="space-y-6 border-t pt-6">
            <h3 class="text-lg font-medium text-gray-900">Seller Information</h3>
            
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">
                  Mobile Number *
                </label>
                <input
                  type="tel"
                  v-model="form.mobileNumber"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  placeholder="Enter mobile number"
                  required
                  maxlength="20"
                />
              </div>

              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">
                  National ID Number *
                </label>
                <input
                  type="text"
                  v-model="form.nationalIdNumber"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  placeholder="Enter national ID number"
                  required
                  maxlength="50"
                />
              </div>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">
                  Bank Name *
                </label>
                <input
                  type="text"
                  v-model="form.bankName"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  placeholder="Enter bank name"
                  required
                  maxlength="100"
                />
              </div>

              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">
                  Bank Account Number *
                </label>
                <input
                  type="text"
                  v-model="form.bankAccountNumber"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  placeholder="Enter bank account number"
                  required
                  maxlength="50"
                />
              </div>
            </div>

            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">
                  National ID Front Photo *
                </label>
                <input
                  type="file"
                  @change="handleFrontPhotoChange"
                  accept="image/*"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  required
                />
              </div>

              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">
                  National ID Back Photo *
                </label>
                <input
                  type="file"
                  @change="handleBackPhotoChange"
                  accept="image/*"
                  class="w-full px-3 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
                  required
                />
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
import { ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useMessage } from '@/composables/useMessage'
import { UserAPI } from '@/services/user/UserAPI'

const router = useRouter()
const { showMessage } = useMessage()

// Form data
const form = ref({
  accountType: 'BUYER',
  nickname: '',
  email: '',
  password: '',
  fullname: '',
  mobileNumber: '',
  bankAccountNumber: '',
  bankName: '',
  nationalIdNumber: '',
  nationalIdFrontPhoto: null,
  nationalIdBackPhoto: null
})

const isSubmitting = ref(false)

// Form validation
const isFormValid = computed(() => {
  const basicFieldsValid = form.value.nickname && 
                          form.value.email && 
                          form.value.password && 
                          form.value.fullname &&
                          form.value.accountType

  if (form.value.accountType === 'SELLER') {
    return basicFieldsValid && 
           form.value.mobileNumber && 
           form.value.bankAccountNumber && 
           form.value.bankName && 
           form.value.nationalIdNumber &&
           form.value.nationalIdFrontPhoto &&
           form.value.nationalIdBackPhoto
  }

  return basicFieldsValid
})

// Handle file uploads
const handleFrontPhotoChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    // Convert to base64 for demo purposes
    const reader = new FileReader()
    reader.onload = (e) => {
      form.value.nationalIdFrontPhoto = e.target.result
    }
    reader.readAsDataURL(file)
  }
}

const handleBackPhotoChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    // Convert to base64 for demo purposes
    const reader = new FileReader()
    reader.onload = (e) => {
      form.value.nationalIdBackPhoto = e.target.result
    }
    reader.readAsDataURL(file)
  }
}

// Handle form submission
const handleSubmit = async () => {
  if (!isFormValid.value) {
    showMessage('Please fill in all required fields', 'error')
    return
  }

  isSubmitting.value = true

  try {
    const response = await UserAPI.register(form.value)
    // Show success message and redirect to sale items immediately
    showMessage('The user account has been successfully registered.', 'success')
    window.location.href = '/or3/sale-items'
  } catch (error) {
    console.error('Registration error:', error)
    showMessage(error.message || 'An error occurred during registration', 'error')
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
  if (form.value.accountType === 'BUYER') {
    form.value.mobileNumber = ''
    form.value.bankAccountNumber = ''
    form.value.bankName = ''
    form.value.nationalIdNumber = ''
    form.value.nationalIdFrontPhoto = null
    form.value.nationalIdBackPhoto = null
  }
}

// Watch for account type changes
watch(() => form.value.accountType, resetSellerFields)
</script>

<style scoped>
/* Additional custom styles if needed */
</style>
