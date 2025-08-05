import { ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';

export function useMessage() {
  const router = useRouter();
  const route = useRoute();
  const message = ref('');

  const setMessage = (msg) => {
    message.value = msg;
  };

  const clearMessage = () => {
    message.value = '';
  };

  const setMessageFromQuery = () => {
    if (route.query.message) {
      message.value = route.query.message;
      // ลบ message จาก query เพื่อไม่ให้แสดงซ้ำ
      router.replace({ query: { ...route.query, message: undefined } });
    }
  };

  return {
    message,
    setMessage,
    clearMessage,
    setMessageFromQuery
  };
} 