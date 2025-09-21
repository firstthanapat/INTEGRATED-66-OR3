<template>
  <div class="min-h-screen flex items-center justify-center bg-white p-5">
    <div class="bg-white rounded-2xl p-12 shadow-2xl max-w-md w-full relative overflow-hidden">
      <!-- Top border gradient -->
      <div class="absolute top-0 left-0 right-0 h-1 bg-gradient-to-r from-indigo-500 to-purple-600"></div>
      
      <!-- Header -->
      <div class="text-center mb-8">
        <div class="flex items-center justify-center gap-3 mb-6">
          <svg class="w-8 h-8 text-indigo-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path>
          </svg>
          <h1 class="text-2xl font-bold text-gray-800">ITB M-Shop</h1>
        </div>
        <h2 class="text-3xl font-bold text-gray-800 mb-2">Welcome Back</h2>
        <p class="text-gray-600">Sign in to your account to continue</p>
      </div>

      <!-- Sign In Form -->
      <form @submit.prevent="handleSignIn" class="space-y-6">
        <!-- Email Field -->
        <div>
          <label for="email" class="block text-sm font-semibold text-gray-700 mb-2">Email Address</label>
          <div class="relative">
            <svg class="absolute left-4 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M16 12a4 4 0 10-8 0 4 4 0 008 0zm0 0v1.5a2.5 2.5 0 005 0V12a9 9 0 10-9 9m4.5-1.206a8.959 8.959 0 01-4.5 1.207"></path>
            </svg>
            <input
              type="email"
              id="email"
              v-model="form.email"
              placeholder="Enter your email"
              
              maxlength="50"
              :class="[
                'w-full pl-12 pr-4 py-3 border-2 rounded-xl text-gray-900 placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition-all duration-200',
                errors.email ? 'border-red-500 focus:ring-red-500' : 'border-gray-200'
              ]"
            />
          </div>
          <span v-if="errors.email" class="text-red-500 text-sm font-medium mt-1 block">{{ errors.email }}</span>
        </div>

        <!-- Password Field -->
        <div>
          <label for="password" class="block text-sm font-semibold text-gray-700 mb-2">Password</label>
          <div class="relative">
            <svg class="absolute left-4 top-1/2 transform -translate-y-1/2 w-5 h-5 text-gray-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"></path>
            </svg>
            <input
              :type="showPassword ? 'text' : 'password'"
              id="password"
              v-model="form.password"
              placeholder="Enter your password"
              
              maxlength="14"
              :class="[
                'w-full pl-12 pr-12 py-3 border-2 rounded-xl text-gray-900 placeholder-gray-500 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:border-transparent transition-all duration-200',
                errors.password ? 'border-red-500 focus:ring-red-500' : 'border-gray-200'
              ]"
            />
            <button
              type="button"
              @click="showPassword = !showPassword"
              class="absolute right-4 top-1/2 transform -translate-y-1/2 text-gray-400 hover:text-gray-600 transition-colors"
            >
              <svg v-if="showPassword" class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"></path>
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path>
              </svg>
              <svg v-else class="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.878 9.878L3 3m6.878 6.878L21 21"></path>
              </svg>
            </button>
          </div>
          <span v-if="errors.password" class="text-red-500 text-sm font-medium mt-1 block">{{ errors.password }}</span>
        </div>

        <!-- Error Message -->
        <div v-if="loginError" class="bg-red-50 border border-red-200 rounded-lg p-3">
          <div class="flex items-center gap-2">
            <svg class="w-5 h-5 text-red-500" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"></path>
            </svg>
            <span class="text-red-700 text-sm font-medium">{{ loginError }}</span>
          </div>
        </div>

        <!-- Sign In Button -->
        <button
          type="submit"
          :disabled="isSubmitting || !isFormValid"
          class="w-full bg-gradient-to-r from-indigo-500 to-purple-600 text-white py-3 px-6 rounded-xl font-semibold hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-200 disabled:opacity-70 disabled:cursor-not-allowed disabled:transform-none flex items-center justify-center gap-2"
        >
          <svg v-if="isSubmitting" class="w-5 h-5 animate-spin" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
          </svg>
          <span v-else>Sign In</span>
        </button>
      </form>

      <!-- Footer -->
      <div class="text-center mt-8 pt-6 border-t border-gray-200">
        <p class="text-gray-600">
          Don't have an account? 
          <router-link to="/register" class="text-indigo-500 hover:text-indigo-600 font-semibold transition-colors">
            Sign up
          </router-link>
        </p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import fetcher from '@/libs/fetcher'

export default {
  name: 'SignInView',
  setup() {
    const router = useRouter()
    const isSubmitting = ref(false)
    const showPassword = ref(false)
    const loginError = ref('')
    
    const form = reactive({
      email: '',
      password: ''
    })
    
    const errors = reactive({
      email: '',
      password: ''
    })

    const validateForm = () => {
      let isValid = true
      errors.email = ''
      errors.password = ''

      // Email validation - standard email format
      if (!form.email) {
        errors.email = 'Email is required'
        isValid = false
      } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)) {
        errors.email = 'Please enter a valid email address'
        isValid = false
      }

      // Password validation - only check if not empty (no syntax check per PBI)
      if (!form.password) {
        errors.password = 'Email or Password is incorrect.'
        isValid = false
      }

      return isValid
    }

    // Form validation for button enablement
    const isFormValid = computed(() => {
      // Button enabled if email follows standard format OR password is not empty
      const emailValid = form.email && /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)
      const passwordNotEmpty = form.password && form.password.length > 0
      
      return emailValid || passwordNotEmpty
    })

  

    const handleSignIn = async () => {
      if (!validateForm()) return

      isSubmitting.value = true
      loginError.value = ''
      
      try {
        console.log('Sign in attempt:', form)
        
        // Call login API
        const loginResponse = await fetcher.users.loginUser(form.email, form.password)
        
        if (loginResponse) {
          // Login successful - tokens are stored in HttpOnly cookies by backend
          console.log('Login successful, tokens stored in HttpOnly cookies')
          console.log('Login response:', loginResponse)
          
          // Store user info in localStorage for UI display
          if (loginResponse.nickname) {
            localStorage.setItem('userNickname', loginResponse.nickname)
            console.log('Nickname stored:', loginResponse.nickname)
          }
          if (loginResponse.role) {
            localStorage.setItem('userRole', loginResponse.role)
            console.log('Role stored:', loginResponse.role)
          }
          if (loginResponse.id) {
            localStorage.setItem('userId', loginResponse.id.toString())
            console.log('User ID stored:', loginResponse.id)
          }
          
          // Dispatch login success event
          window.dispatchEvent(new CustomEvent('loginSuccess'))
          
          // Redirect to sale-items page
          router.push('/sale-items')
        } else {
          // Login failed - show error message
          loginError.value = 'Email or Password is incorrect.'
        }
      } catch (error) {
        console.error('Sign in error:', error)
        
        // Check if it's a 403 error (account not activated)
        if (error.status === 403) {
          loginError.value = 'You need to activate your account before signing in.'
        } else {
          // Always show the same generic error message for security
          loginError.value = 'Email or Password is incorrect.'
        }
      } finally {
        isSubmitting.value = false
      }
    }

    return {
      form,
      errors,
      isSubmitting,
      showPassword,
      loginError,
      isFormValid,
      handleSignIn
    }
  }
}
</script>
