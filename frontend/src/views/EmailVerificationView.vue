<script>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import fetcher from '@/libs/fetcher'

export default {
  name: 'EmailVerificationView',
  setup() {
    const route = useRoute()
    const router = useRouter()
    const loading = ref(true)
    const success = ref(false)
    const error = ref(false)
    const errorMessage = ref('')
    const countdown = ref(5)
    const resending = ref(false)
    const email = ref('')

    const verifyEmail = async () => {
      try {
        const token = route.query.token
        
        if (!token) {
          error.value = true
          errorMessage.value = 'No verification token provided'
          loading.value = false
          return
        }

        const response = await fetcher.users.verifyEmail(token)
        
        if (response && response.id) {
          success.value = true
          // Start countdown for automatic redirect
          startCountdown()
        } else {
          error.value = true
          errorMessage.value = 'An error occurred during verification'
        }
      } catch (err) {
        error.value = true
        if (err.response?.status === 400) {
          errorMessage.value = 'An error occurred, or the verification link has expired. Please request a new verification email.'
        } else if (err.response?.status === 409) {
          errorMessage.value = 'Email already verified'
        } else {
          errorMessage.value = 'An error occurred, or the verification link has expired. Please request a new verification email.'
        }
      } finally {
        loading.value = false
      }
    }

    const resendVerificationEmail = async () => {
      if (!email.value) {
        errorMessage.value = 'Please enter your email address'
        return
      }

      resending.value = true
      try {
        await fetcher.users.resendVerificationEmail(email.value)
        errorMessage.value = 'Verification email has been sent! Please check your inbox.'
        error.value = false
      } catch (err) {
        errorMessage.value = err.message || 'Failed to resend verification email. Please try again.'
      } finally {
        resending.value = false
      }
    }

    const startCountdown = () => {
      const timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(timer)
          router.push('/signin')
        }
      }, 1000)
    }

    const goToSignIn = () => {
      router.push('/signin')
    }

    const goToHome = () => {
      router.push('/')
    }

    const goToRegister = () => {
      router.push('/register')
    }

    onMounted(() => {
      verifyEmail()
    })

    return {
      loading,
      success,
      error,
      errorMessage,
      countdown,
      resending,
      email,
      resendVerificationEmail,
      goToSignIn,
      goToHome,
      goToRegister
    }
  }
}
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-500 via-purple-500 to-pink-500 p-5">
    <!-- Animated background elements -->
    <div class="absolute inset-0 overflow-hidden">
      <div class="absolute -top-40 -right-40 w-80 h-80 bg-white opacity-10 rounded-full blur-3xl animate-pulse"></div>
      <div class="absolute -bottom-40 -left-40 w-80 h-80 bg-white opacity-10 rounded-full blur-3xl animate-pulse delay-1000"></div>
      <div class="absolute top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2 w-96 h-96 bg-white opacity-5 rounded-full blur-3xl animate-pulse delay-500"></div>
    </div>

    <div class="bg-white/95 backdrop-blur-sm rounded-3xl p-8 md:p-12 shadow-2xl text-center max-w-lg w-full relative overflow-hidden border border-white/20">
      <!-- Top border gradient -->
      <div class="absolute top-0 left-0 right-0 h-2 bg-gradient-to-r from-blue-500 via-purple-500 to-pink-500"></div>
      
      <!-- Loading State -->
      <div v-if="loading" class="flex flex-col items-center space-y-8">
        <div class="relative">
          <div class="w-20 h-20 border-4 border-gray-200 border-t-blue-500 rounded-full animate-spin"></div>
          <div class="absolute inset-0 w-20 h-20 border-4 border-transparent border-t-purple-500 rounded-full animate-spin" style="animation-delay: 0.5s;"></div>
          <div class="absolute inset-0 w-20 h-20 border-4 border-transparent border-t-pink-500 rounded-full animate-spin" style="animation-delay: 1s;"></div>
        </div>
        <div class="space-y-3">
          <h2 class="text-3xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
            Verifying your email...
          </h2>
          <p class="text-gray-600 text-lg">Please wait while we verify your email address</p>
        </div>
        <div class="flex space-x-2">
          <div class="w-3 h-3 bg-blue-500 rounded-full animate-bounce"></div>
          <div class="w-3 h-3 bg-purple-500 rounded-full animate-bounce" style="animation-delay: 0.2s;"></div>
          <div class="w-3 h-3 bg-pink-500 rounded-full animate-bounce" style="animation-delay: 0.4s;"></div>
        </div>
      </div>
      
      <!-- Success State -->
      <div v-else-if="success" class="flex flex-col items-center space-y-8">
        <div class="relative">
          <div class="w-24 h-24 bg-gradient-to-br from-green-400 to-green-600 rounded-full flex items-center justify-center shadow-lg">
            <svg class="w-12 h-12 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M5 13l4 4L19 7"></path>
            </svg>
          </div>
          <!-- Success animation rings -->
          <div class="absolute inset-0 w-24 h-24 border-4 border-green-300 rounded-full animate-ping opacity-75"></div>
          <div class="absolute inset-0 w-24 h-24 border-4 border-green-200 rounded-full animate-ping opacity-50" style="animation-delay: 0.5s;"></div>
        </div>
        
        <div class="space-y-4">
          <h2 class="text-4xl font-bold bg-gradient-to-r from-green-600 to-emerald-600 bg-clip-text text-transparent">
            Email Verified Successfully!
          </h2>
          <p class="text-green-600 font-semibold text-xl">Your account has been successfully activated.</p>
          <p class="text-gray-600">Redirecting to sign in page in {{ countdown }} seconds...</p>
        </div>

        <div class="flex flex-col sm:flex-row gap-4 w-full">
          <button 
            @click="goToSignIn"
            class="flex-1 bg-gradient-to-r from-blue-500 to-purple-600 text-white px-8 py-4 rounded-2xl font-semibold hover:shadow-xl transform hover:-translate-y-1 transition-all duration-300 flex items-center justify-center gap-3 group"
          >
            <svg class="w-6 h-6 group-hover:rotate-12 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M11 16l-4-4m0 0l4-4m-4 4h14m-5 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h7a3 3 0 013 3v1"></path>
            </svg>
            Sign In Now
          </button>
          
          <a 
            href="/signin"
            class="flex-1 bg-white text-gray-700 px-8 py-4 rounded-2xl font-semibold border-2 border-gray-200 hover:bg-gray-50 hover:border-gray-300 transform hover:-translate-y-1 transition-all duration-300 flex items-center justify-center gap-3 group"
          >
            <svg class="w-6 h-6 group-hover:rotate-12 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14"></path>
            </svg>
            Sign In Link
          </a>
        </div>

        <button 
          @click="goToHome"
          class="w-full bg-gradient-to-r from-gray-500 to-gray-600 text-white px-8 py-3 rounded-2xl font-semibold hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-200 flex items-center justify-center gap-3 group"
        >
          <svg class="w-5 h-5 group-hover:rotate-12 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path>
          </svg>
          Go to Home
        </button>
      </div>
      
      <!-- Error State -->
      <div v-else-if="error" class="flex flex-col items-center space-y-8">
        <div class="relative">
          <div class="w-24 h-24 bg-gradient-to-br from-red-400 to-red-600 rounded-full flex items-center justify-center shadow-lg">
            <svg class="w-12 h-12 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="3" d="M6 18L18 6M6 6l12 12"></path>
            </svg>
          </div>
          <!-- Error animation rings -->
          <div class="absolute inset-0 w-24 h-24 border-4 border-red-300 rounded-full animate-ping opacity-75"></div>
          <div class="absolute inset-0 w-24 h-24 border-4 border-red-200 rounded-full animate-ping opacity-50" style="animation-delay: 0.5s;"></div>
        </div>
        
        <div class="space-y-4">
          <h2 class="text-4xl font-bold bg-gradient-to-r from-red-600 to-pink-600 bg-clip-text text-transparent">
            Verification Failed
          </h2>
          <p class="text-red-600 font-semibold text-lg">{{ errorMessage }}</p>
          <p class="text-gray-500">Please request a new verification email or contact support.</p>
        </div>

        <!-- Resend Verification Email Form -->
        <div class="w-full max-w-md mx-auto space-y-4">
          <div class="text-center">
            <p class="text-gray-600 mb-4">Enter your email to receive a new verification link:</p>
          </div>
          
          <div class="space-y-3">
            <input
              v-model="email"
              type="email"
              placeholder="Enter your email address"
              class="w-full px-4 py-3 border border-gray-300 rounded-xl focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent"
              :disabled="resending"
            />
            
            <button 
              @click="resendVerificationEmail"
              :disabled="resending || !email"
              class="w-full bg-gradient-to-r from-green-500 to-emerald-600 text-white px-6 py-3 rounded-xl font-semibold hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-200 flex items-center justify-center gap-3 group disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <svg v-if="resending" class="w-5 h-5 animate-spin" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"></path>
              </svg>
              <svg v-else class="w-5 h-5 group-hover:rotate-12 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 4.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"></path>
              </svg>
              {{ resending ? 'Sending...' : 'Resend Verification Email' }}
            </button>
          </div>
        </div>

        <div class="flex flex-col sm:flex-row gap-4 w-full">
          <button 
            @click="goToRegister"
            class="flex-1 bg-gradient-to-r from-blue-500 to-purple-600 text-white px-8 py-4 rounded-2xl font-semibold hover:shadow-xl transform hover:-translate-y-1 transition-all duration-300 flex items-center justify-center gap-3 group"
          >
            <svg class="w-6 h-6 group-hover:rotate-12 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M18 9v3m0 0v3m0-3h3m-3 0h-3m-2-5a4 4 0 11-8 0 4 4 0 018 0zM3 20a6 6 0 0112 0v1H3v-1z"></path>
            </svg>
            Register Again
          </button>
          
          <a 
            href="/register"
            class="flex-1 bg-white text-gray-700 px-8 py-4 rounded-2xl font-semibold border-2 border-gray-200 hover:bg-gray-50 hover:border-gray-300 transform hover:-translate-y-1 transition-all duration-300 flex items-center justify-center gap-3 group"
          >
            <svg class="w-6 h-6 group-hover:rotate-12 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M10 6H6a2 2 0 00-2 2v10a2 2 0 002 2h10a2 2 0 002-2v-4M14 4h6m0 0v6m0-6L10 14"></path>
            </svg>
            Register Link
          </a>
        </div>

        <button 
          @click="goToHome"
          class="w-full bg-gradient-to-r from-gray-500 to-gray-600 text-white px-8 py-3 rounded-2xl font-semibold hover:shadow-lg transform hover:-translate-y-0.5 transition-all duration-200 flex items-center justify-center gap-3 group"
        >
          <svg class="w-5 h-5 group-hover:rotate-12 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6"></path>
          </svg>
          Go to Home
        </button>
      </div>
      
      <!-- Default State -->
      <div v-else class="flex flex-col items-center space-y-8">
        <div class="w-24 h-24 bg-gradient-to-br from-gray-400 to-gray-600 rounded-full flex items-center justify-center shadow-lg">
          <svg class="w-12 h-12 text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 4.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z"></path>
          </svg>
        </div>
        <div class="space-y-3">
          <h2 class="text-3xl font-bold bg-gradient-to-r from-gray-600 to-gray-800 bg-clip-text text-transparent">
            Email Verification
          </h2>
          <p class="text-gray-600 text-lg">Please wait while we verify your email address...</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
@keyframes ping {
  75%, 100% {
    transform: scale(2);
    opacity: 0;
  }
}

.animate-ping {
  animation: ping 1s cubic-bezier(0, 0, 0.2, 1) infinite;
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(-25%);
    animation-timing-function: cubic-bezier(0.8, 0, 1, 1);
  }
  50% {
    transform: none;
    animation-timing-function: cubic-bezier(0, 0, 0.2, 1);
  }
}

.animate-bounce {
  animation: bounce 1s infinite;
}
</style>
