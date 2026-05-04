import api from '@/utils/api'

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface PageData<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export interface LoginData {
  studentId: string
  password: string
}

export interface RegisterData {
  studentId: string
  name: string
  password: string
  email?: string
  phone?: string
}

export interface AuthResult {
  token: string
  user: UserInfo
}

export interface UserInfo {
  id: number
  studentId: string
  name: string
  email: string
  phone: string
  avatar: string
  balance: number
  role: string
  status: string
  createdAt: string
}

export interface BookInfo {
  id: number
  title: string
  author: string
  publisher: string
  isbn: string
  originalPrice: number
  sellingPrice: number
  conditionLevel: string
  images: string
  description: string
  tradeMethod: string
  contactInfo: string
  pickupMethod: string
  type: string
  status: string
  donateRewardCredit: number
  userId: number
  userName: string
  userStudentId: string
  userAvatar: string
  createdAt: string
}

export interface BookRequest {
  title: string
  author?: string
  publisher?: string
  isbn?: string
  originalPrice?: number
  sellingPrice: number
  conditionLevel?: string
  images?: string
  description?: string
  tradeMethod?: string
  contactInfo?: string
  pickupMethod?: string
  type: string
}

export interface OrderInfo {
  id: number
  orderNo: string
  buyerId: number
  buyerName: string
  sellerId: number
  sellerName: string
  bookId: number
  bookTitle: string
  bookImage: string
  orderAmount: number
  platformFee: number
  paymentMethod: string
  status: string
  createdAt: string
  paidAt: string
  completedAt: string
  cancelledAt: string
}

export interface MessageInfo {
  id: number
  bookId: number
  userId: number
  userName: string
  userAvatar: string
  parentId: number
  replyToId: number
  replyToName: string
  content: string
  createdAt: string
}

export interface TransactionInfo {
  id: number
  userId: number
  transactionType: string
  amount: number
  relatedId: number
  description: string
  createdAt: string
}

export const authApi = {
  login: (data: LoginData) => api.post<any, ApiResponse<AuthResult>>('/api/auth/login', data),
  register: (data: RegisterData) => api.post<any, ApiResponse<AuthResult>>('/api/auth/register', data),
  getMe: () => api.get<any, ApiResponse<UserInfo>>('/api/auth/me')
}

export const userApi = {
  getProfile: () => api.get<any, ApiResponse<UserInfo>>('/api/users/profile'),
  updateProfile: (data: Partial<UserInfo>) => api.put<any, ApiResponse<UserInfo>>('/api/users/profile', data),
  getAllUsers: (page: number, size: number) => api.get<any, ApiResponse<PageData<UserInfo>>>('/api/users', { params: { page, size } }),
  toggleUserStatus: (id: number) => api.put<any, ApiResponse<void>>(`/api/users/${id}/toggle-status`)
}

export const bookApi = {
  createBook: (data: BookRequest) => api.post<any, ApiResponse<BookInfo>>('/api/books', data),
  getBook: (id: number) => api.get<any, ApiResponse<BookInfo>>(`/api/books/${id}`),
  searchBooks: (params: { type?: string; keyword?: string; minPrice?: number; maxPrice?: number; conditionLevel?: string; page?: number; size?: number }) =>
    api.get<any, ApiResponse<PageData<BookInfo>>>('/api/books', { params }),
  getMyBooks: (params: { type?: string; page?: number; size?: number }) =>
    api.get<any, ApiResponse<PageData<BookInfo>>>('/api/books/my', { params }),
  deleteBook: (id: number) => api.delete<any, ApiResponse<void>>(`/api/books/${id}`),
  updateBookStatus: (id: number, status: string) => api.put<any, ApiResponse<BookInfo>>(`/api/books/${id}/status`, null, { params: { status } })
}

export const orderApi = {
  createOrder: (data: { bookId: number; paymentMethod: string }) => api.post<any, ApiResponse<OrderInfo>>('/api/orders', data),
  getOrder: (id: number) => api.get<any, ApiResponse<OrderInfo>>(`/api/orders/${id}`),
  getBuyerOrders: (page: number, size: number) => api.get<any, ApiResponse<PageData<OrderInfo>>>('/api/orders/buyer', { params: { page, size } }),
  getSellerOrders: (page: number, size: number) => api.get<any, ApiResponse<PageData<OrderInfo>>>('/api/orders/seller', { params: { page, size } }),
  getAllOrders: (page: number, size: number) => api.get<any, ApiResponse<PageData<OrderInfo>>>('/api/orders', { params: { page, size } }),
  completeOrder: (id: number) => api.put<any, ApiResponse<OrderInfo>>(`/api/orders/${id}/complete`),
  cancelOrder: (id: number) => api.put<any, ApiResponse<OrderInfo>>(`/api/orders/${id}/cancel`),
  forceRefund: (id: number) => api.put<any, ApiResponse<OrderInfo>>(`/api/orders/${id}/force-refund`)
}

export const messageApi = {
  createMessage: (data: { bookId: number; content: string; parentId?: number; replyToId?: number }) =>
    api.post<any, ApiResponse<MessageInfo>>('/api/messages', data),
  getBookMessages: (bookId: number, page: number, size: number) =>
    api.get<any, ApiResponse<PageData<MessageInfo>>>(`/api/messages/book/${bookId}`, { params: { page, size } }),
  getMyMessages: (page: number, size: number) =>
    api.get<any, ApiResponse<PageData<MessageInfo>>>('/api/messages/my', { params: { page, size } })
}

export const donationApi = {
  auditDonation: (data: { bookId: number; action: string; remark?: string }) =>
    api.post<any, ApiResponse<BookInfo>>('/api/donations/audit', data)
}

export const transactionApi = {
  getMyTransactions: (page: number, size: number) =>
    api.get<any, ApiResponse<PageData<TransactionInfo>>>('/api/transactions/my', { params: { page, size } }),
  recharge: (amount: number) => api.post<any, ApiResponse<void>>('/api/transactions/recharge', null, { params: { amount } }),
  getPlatformBalance: () => api.get<any, ApiResponse<number>>('/api/transactions/platform-balance'),
  getPlatformRecords: (page: number, size: number) =>
    api.get<any, ApiResponse<PageData<any>>>('/api/transactions/platform-records', { params: { page, size } })
}

export const uploadApi = {
  uploadFiles: (files: File[]) => {
    const formData = new FormData()
    files.forEach(file => formData.append('files', file))
    return api.post<any, ApiResponse<string[]>>('/api/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
