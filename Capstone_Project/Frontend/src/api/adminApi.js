import { authApi } from './client'

// ==========================================
// ADMIN ORDER MANAGEMENT
// ==========================================

export async function getAdminOrders(params = {}) {

  const response = await authApi.get(
    '/orders/admin',
    { params }
  )

  return response.data
}

export async function getAdminOrder(orderId) {

  const response = await authApi.get(
    `/orders/admin/${orderId}`
  )

  return response.data
}

export async function updateAdminOrderStatus(orderId, request) {

  const response = await authApi.patch(
    `/orders/admin/${orderId}/status`,
    request
  )

  return response.data
}

// ==========================================
// ADMIN PAYMENT MANAGEMENT
// ==========================================

export async function getAdminPayments(params = {}) {

  const response = await authApi.get(
    '/payments/admin',
    { params }
  )

  return response.data
}

export async function getAdminPayment(orderId) {

  const response = await authApi.get(
    `/payments/admin/orders/${orderId}`
  )

  return response.data
}

export async function getAdminPaymentTransactions(orderId) {

  const response = await authApi.get(
    `/payments/admin/orders/${orderId}/transactions`
  )

  return response.data
}

export async function retryAdminPaymentSync(orderId) {

  const response = await authApi.post(
    `/payments/admin/orders/${orderId}/retry-sync`
  )

  return response.data
}

// ==========================================
// ADMIN DELIVERY MANAGEMENT
// ==========================================

export async function getAdminShipments(params = {}) {

  const response = await authApi.get(
    '/delivery/admin',
    { params }
  )

  return response.data
}

export async function getPendingShipments(params = {}) {

  const response = await authApi.get(
    '/delivery/admin/pending',
    { params }
  )

  return response.data
}

export async function getAdminShipment(orderId) {

  const response = await authApi.get(
    `/delivery/admin/orders/${orderId}`
  )

  return response.data
}

export async function getAdminTrackingHistory(orderId) {

  const response = await authApi.get(
    `/delivery/admin/orders/${orderId}/history`
  )

  return response.data
}

export async function createShipment(request) {

  const response = await authApi.post(
    '/delivery/admin/shipments',
    request
  )

  return response.data
}

export async function updateShipmentStatus(orderId, request) {

  const response = await authApi.patch(
    `/delivery/admin/orders/${orderId}/status`,
    request
  )

  return response.data
}

export async function retryDeliverySync(orderId) {

  const response = await authApi.post(
    `/delivery/admin/orders/${orderId}/retry-sync`
  )

  return response.data
}

// ==========================================
// ADMIN NOTIFICATIONS
// ==========================================

export async function getAdminNotifications(params = {}) {

  const response = await authApi.get(
    '/notifications/admin',
    { params }
  )

  return response.data
}

// ==========================================
// ADMIN PRODUCT MANAGEMENT
// ==========================================

export async function getAdminProducts(params = {}) {
  const response = await authApi.get(
    '/products/admin',
    { params }
  )

  return response.data
}

export async function getAdminProduct(id) {
  const response = await authApi.get(
    `/products/admin/${id}`
  )

  return response.data
}

export async function createProduct(request) {
  const response = await authApi.post(
    '/products',
    request
  )

  return response.data
}

export async function updateProduct(id, request) {
  const response = await authApi.put(
    `/products/${id}`,
    request
  )

  return response.data
}

export async function deleteProduct(id) {
  const response = await authApi.delete(
    `/products/${id}`
  )

  return response.data
}

// ==========================================
// CATEGORY MANAGEMENT
// ==========================================

export async function getAdminCategories() {
  const response = await authApi.get('/categories')

  return response.data
}

export async function createCategory(request) {
  const response = await authApi.post(
    '/categories',
    request
  )

  return response.data
}

export async function updateCategory(id, request) {
  const response = await authApi.put(
    `/categories/${id}`,
    request
  )

  return response.data
}

export async function deleteCategory(id) {
  const response = await authApi.delete(
    `/categories/${id}`
  )

  return response.data
}

// ==========================================
// INVENTORY MANAGEMENT
// ==========================================

export async function getAdminInventory(params = {}) {
  const response = await authApi.get(
    '/inventory',
    { params }
  )

  return response.data
}

export async function getLowStockProducts(params = {}) {
  const response = await authApi.get(
    '/inventory/admin/low-stock',
    { params }
  )

  return response.data
}

export async function getOutOfStockProducts(params = {}) {
  const response = await authApi.get(
    '/inventory/admin/out-of-stock',
    { params }
  )

  return response.data
}

export async function getStockTransactions(params = {}) {
  const response = await authApi.get(
    '/inventory/admin/transactions',
    { params }
  )

  return response.data
}

export async function updateProductStatus(id, active) {

  const response = await authApi.patch(
    `/products/${id}/status`,
    null,
    {
      params: {
        active
      }
    }
  )

  return response.data
}


// ==========================================
// ADMIN STOCK OPERATIONS
// ==========================================

export async function createInventory(request) {

  const response = await authApi.post(
    '/inventory',
    request
  )

  return response.data
}

export async function getProductInventory(productId) {

  const response = await authApi.get(
    `/inventory/product/${productId}`
  )

  return response.data
}

export async function addStock(productId, request) {

  const response = await authApi.patch(
    `/inventory/product/${productId}/add`,
    request
  )

  return response.data
}

export async function removeStock(productId, request) {

  const response = await authApi.patch(
    `/inventory/product/${productId}/remove`,
    request
  )

  return response.data
}

export async function adjustStock(productId, request) {

  const response = await authApi.put(
    `/inventory/product/${productId}/adjust`,
    request
  )

  return response.data
}

export async function updateStockThreshold(productId, request) {

  const response = await authApi.patch(
    `/inventory/product/${productId}/threshold`,
    request
  )

  return response.data
}