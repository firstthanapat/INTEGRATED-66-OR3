<script setup>
import SaleItemForm from '@/components/shared/SaleItemForm.vue'
import { useRouter } from 'vue-router'
import fetcher from '@/libs/fetcher'

const router = useRouter()

const handleAdd = async (formData) => {
  // แปลงข้อมูลถ้าจำเป็น
  const payload = {
    ...formData,
    price: parseInt(formData.price),
    ramGb: formData.ramGb ? parseInt(formData.ramGb) : null,
    screenSizeInch: formData.screenSizeInch ? Number(formData.screenSizeInch) : null,
    storageGb: formData.storageGb ? parseInt(formData.storageGb) : null,
    quantity: formData.quantity ? parseInt(formData.quantity) : 1,
    brand: { id: parseInt(formData.brand) }
  }
  try {
    await fetcher.saleitems.addSaleItem(payload)
    router.push({ name: 'sale-items-list', query: { message: 'Added successfully' } })
  } catch (e) {
    // handle error
  }
}
const handleCancel = () => {
  router.push({ name: 'sale-items-list' })
}
</script>

<template>
  <SaleItemForm :mode="'add'" :isAdmin="true" @submit="handleAdd" @cancel="handleCancel" />
</template>