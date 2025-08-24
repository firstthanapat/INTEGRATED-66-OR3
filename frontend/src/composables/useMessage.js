import { ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';

export function useMessage() {
  const router = useRouter();
  const route = useRoute();
  const message = ref('');
  const messageType = ref('info'); // 'info', 'success', 'error', 'warning'

  const setMessage = (msg) => {
    message.value = msg;
  };

  const clearMessage = () => {
    message.value = '';
    messageType.value = 'info';
  };

  const setMessageFromQuery = () => {
    if (route.query.message) {
      message.value = route.query.message;
      // ลบ message จาก query เพื่อไม่ให้แสดงซ้ำ
      router.replace({ query: { ...route.query, message: undefined } });
    }
  };

  const setMessageWithTimeout = (msg, timeout = 3000) => {
    setMessage(msg);
    setTimeout(() => {
      clearMessage();
    }, timeout);
  };

  const redirectWithMessage = (path, msg) => {
    router.push({ path, query: { message: msg } });
  };

  const showMessage = (msg, type = 'info', timeout = 3000) => {
    message.value = msg;
    messageType.value = type;
    
    if (timeout > 0) {
      setTimeout(() => {
        clearMessage();
      }, timeout);
    }
  };

  return {
    message,
    messageType,
    setMessage,
    clearMessage,
    setMessageFromQuery,
    setMessageWithTimeout,
    redirectWithMessage,
    showMessage
  };
} 