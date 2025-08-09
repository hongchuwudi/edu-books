import request from '@/utils/request'

const loginMapping = '/login'
const userMapping = '/user/user'
const adminMapping = '/admin/user'
const loginData = {
  username:'', 
  password:'' 
}

//  注册接口
export const userRegisterService = ({ username, password, repassword }) => request.post(mapping + '/reg', { username, password, repassword })

//  登录接口
export const userLoginService = loginData => request.post(loginMapping + '/login',loginData)

//  获取用户基本信息 formData
export const userGetInfoService = () => request.get('/login/my/info')

//  获取所有用户
export const userGetAllService = () => request.get('/admin/user/getAll')

// 分页条件查询用户
export const getUsersByPageApi = (params) => request.get('/admin/user/page', { params })

// 根据ID查询用户
export const getUserByIdApi = (id) => request.get(`/admin/user/${id}`)

// 添加用户
export const createUserApi = (data) => request.post('/admin/user', data)

// 更新用户信息
export const updateUserApi = (id, data) => request.put(`/admin/user/${id}`, data)

// 删除用户
export const deleteUserApi = (id) => request.delete(`/admin/user/${id}`)

// 修改密码
export const changePasswordApi = (data) => request.put('/login/editPassword', data)

// 上传头像接口
export const uploadAvatar = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}



