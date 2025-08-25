<template>
  <div class="min-h-screen bg-gray-50 py-12">
    <!-- Success Message -->
    <SuccessMessage 
      :message="successMessage" 
      @close="clearMessage"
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
              Account Type *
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
              <label class="block text-sm font-medium text-gray-700 mb-2">
                Nickname *
              </label>
                                                           <input
                 type="text"
                 v-model="form.nickName"
                 name="nickName"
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
                 v-model="form.fullName"
                 name="fullName"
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
           <div v-if="form.userType === 'SELLER'" class="space-y-6 border-t pt-6">
            <h3 class="text-lg font-medium text-gray-900">Seller Information</h3>
            
            <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-2">
                  Mobile Number *
                </label>
                                 <input
                   type="tel"
                   v-model="form.phoneNumber"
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
                   v-model="form.idCardNumber"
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
                   v-model="form.bankAccount"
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
import { ref, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import SuccessMessage from '@/components/common/SuccessMessage.vue'
import fetcher from '@/libs/fetcher'

const router = useRouter()
const route = useRoute()

// Success message management
const successMessage = ref('')

const setMessage = (msg) => {
  successMessage.value = msg
}

const clearMessage = () => {
  successMessage.value = ''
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

const isSubmitting = ref(false)

// Form validation
const isFormValid = computed(() => {
  const basicFieldsValid = form.value.nickName && 
                          form.value.email && 
                          form.value.password && 
                          form.value.fullName &&
                          form.value.userType

  if (form.value.userType === 'SELLER') {
    return basicFieldsValid && 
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
    // Store the actual file instead of converting to base64
    form.value.idCardImageFront = file
  }
}

const handleBackPhotoChange = (event) => {
  const file = event.target.files[0]
  if (file) {
    // Store the actual file instead of converting to base64
    form.value.idCardImageBack = file
  }
}

// Handle form submission
const handleSubmit = async () => {
  if (!isFormValid.value) {
    return
  }

  isSubmitting.value = true

  try {
    const response = await fetcher.user.register(form.value)
    // Redirect to sale items with success message
    router.push({ 
      path: '/sale-items', 
      query: { message: 'The user account has been successfully registered.' } 
    })
  } catch (error) {
    console.error('Registration error:', error)
    // Handle error if needed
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
