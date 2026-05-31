import req from '../utils/request'

export const authApi = {
  login: (data) => req.post('/auth/login', data),
  register: (data) => req.post('/auth/register', data)
}

export const adminApi = {
  me: () => req.get('/admin/me'),
  update: (data) => req.put('/admin', data),
  changePwd: (data) => req.post('/admin/password', data),
  stats: () => req.get('/admin/stats')
}

export const userApi = {
  page: (params) => req.get('/user/page', { params }),
  add: (data) => req.post('/user', data),
  update: (data) => req.put('/user', data),
  delete: (id) => req.delete('/user/' + id),
  me: () => req.get('/user/me'),
  changePwd: (data) => req.post('/user/password', data)
}

export const coachApi = {
  page: (params) => req.get('/coach/page', { params }),
  list: () => req.get('/coach/list'),
  get: (id) => req.get('/coach/' + id),
  add: (data) => req.post('/coach', data),
  update: (data) => req.put('/coach', data),
  delete: (id) => req.delete('/coach/' + id),
  me: () => req.get('/coach/me')
}

export const messageApi = {
  page: (params) => req.get('/message/page', { params }),
  add: (data) => req.post('/message', data),
  reply: (data) => req.put('/message/reply', data),
  delete: (id) => req.delete('/message/' + id)
}

export const ratingApi = {
  page: (params) => req.get('/rating/page', { params }),
  add: (data) => req.post('/rating', data),
  delete: (id) => req.delete('/rating/' + id)
}

export const equipmentApi = {
  page: (params) => req.get('/equipment/page', { params }),
  get: (id) => req.get('/equipment/' + id),
  add: (data) => req.post('/equipment', data),
  update: (data) => req.put('/equipment', data),
  delete: (id) => req.delete('/equipment/' + id)
}

export const rentalApi = {
  page: (params) => req.get('/rental/page', { params }),
  apply: (data) => req.post('/rental', data),
  audit: (data) => req.put('/rental/audit', data),
  returnRental: (id) => req.put('/rental/return/' + id),
  delete: (id) => req.delete('/rental/' + id)
}

export const courseApi = {
  page: (params) => req.get('/course/page', { params }),
  get: (id) => req.get('/course/' + id),
  add: (data) => req.post('/course', data),
  update: (data) => req.put('/course', data),
  delete: (id) => req.delete('/course/' + id)
}

export const selectionApi = {
  page: (params) => req.get('/course-selection/page', { params }),
  select: (data) => req.post('/course-selection', data),
  drop: (id) => req.put('/course-selection/drop/' + id),
  complete: (id) => req.put('/course-selection/complete/' + id),
  delete: (id) => req.delete('/course-selection/' + id)
}

export const apptApi = {
  page: (params) => req.get('/appointment/page', { params }),
  book: (data) => req.post('/appointment', data),
  confirm: (id) => req.put('/appointment/confirm/' + id),
  complete: (id) => req.put('/appointment/complete/' + id),
  delete: (id) => req.delete('/appointment/' + id)
}

export const cancelApi = {
  page: (params) => req.get('/appointment-cancel/page', { params }),
  apply: (data) => req.post('/appointment-cancel', data),
  audit: (data) => req.put('/appointment-cancel/audit', data),
  delete: (id) => req.delete('/appointment-cancel/' + id)
}

export const scheduleApi = {
  page: (params) => req.get('/schedule-change/page', { params }),
  apply: (data) => req.post('/schedule-change', data),
  audit: (data) => req.put('/schedule-change/audit', data),
  delete: (id) => req.delete('/schedule-change/' + id)
}

export const productTypeApi = {
  page: (params) => req.get('/product-type/page', { params }),
  list: () => req.get('/product-type/list'),
  add: (data) => req.post('/product-type', data),
  update: (data) => req.put('/product-type', data),
  delete: (id) => req.delete('/product-type/' + id)
}

export const productApi = {
  page: (params) => req.get('/product/page', { params }),
  get: (id) => req.get('/product/' + id),
  add: (data) => req.post('/product', data),
  update: (data) => req.put('/product', data),
  delete: (id) => req.delete('/product/' + id)
}

export const cartApi = {
  list: () => req.get('/cart/list'),
  add: (data) => req.post('/cart', data),
  update: (data) => req.put('/cart', data),
  delete: (id) => req.delete('/cart/' + id),
  clear: () => req.delete('/cart/clear')
}

export const orderApi = {
  page: (params) => req.get('/order/page', { params }),
  detail: (id) => req.get('/order/' + id),
  create: (data) => req.post('/order', data),
  pay: (id) => req.put('/order/pay/' + id),
  ship: (id) => req.put('/order/ship/' + id),
  complete: (id) => req.put('/order/complete/' + id),
  cancel: (id) => req.put('/order/cancel/' + id),
  delete: (id) => req.delete('/order/' + id),
  export: async (params) => {
    const clean = {}
    Object.keys(params || {}).forEach(k => {
      const v = params[k]
      if (v !== undefined && v !== null && v !== '' && k !== 'pageNum' && k !== 'pageSize') clean[k] = v
    })
    const qs = new URLSearchParams(clean).toString()
    const token = localStorage.getItem('token') || ''
    const resp = await fetch('/api/order/export' + (qs ? '?' + qs : ''), { headers: { token } })
    if (!resp.ok) {
      let msg = '导出失败 (' + resp.status + ')'
      try { const j = await resp.json(); if (j && j.msg) msg = j.msg } catch (e) {}
      throw new Error(msg)
    }
    const blob = await resp.blob()
    const cd = resp.headers.get('content-disposition') || ''
    const m = cd.match(/filename\*?=(?:UTF-8'')?"?([^";]+)"?/i)
    const fn = m ? decodeURIComponent(m[1]) : 'orders.csv'
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url; a.download = fn
    document.body.appendChild(a); a.click()
    document.body.removeChild(a); URL.revokeObjectURL(url)
  }
}

export const newsApi = {
  page: (params) => req.get('/news/page', { params }),
  get: (id) => req.get('/news/' + id),
  add: (data) => req.post('/news', data),
  update: (data) => req.put('/news', data),
  delete: (id) => req.delete('/news/' + id)
}

export const frontApi = {
  home: () => req.get('/front/home'),
  coachPage: (params) => req.get('/front/coach/page', { params }),
  coachDetail: (id) => req.get('/front/coach/' + id),
  equipmentPage: (params) => req.get('/front/equipment/page', { params }),
  equipmentDetail: (id) => req.get('/front/equipment/' + id),
  coursePage: (params) => req.get('/front/course/page', { params }),
  courseDetail: (id) => req.get('/front/course/' + id),
  productPage: (params) => req.get('/front/product/page', { params }),
  productDetail: (id) => req.get('/front/product/' + id),
  typeList: () => req.get('/front/product-type/list'),
  newsPage: (params) => req.get('/front/news/page', { params }),
  newsDetail: (id) => req.get('/front/news/' + id),
  ratings: (params) => req.get('/front/rating/list', { params })
}
