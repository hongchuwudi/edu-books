import request from '@/utils/request'

//  传输对象
const bookDTO = {}

//  前缀URI
const adminMapping = "/admin/book";
const userMapping = "/user/book";

// 获取教材详情
export const getBookById = id => request.get(adminMapping + `/${id}`)

// 添加教材
export const addBook = bookDTO => request.post(adminMapping + '/add', bookDTO)

// 删除教材
export const deleteBook = id => request.delete(adminMapping + '/delete', { params: { id } })

// 更新教材
export const updateBook = bookDTO => request.put(adminMapping + '/update', bookDTO)

// 条件分页查询教材
export const queryBookByPage = BookQueryDTO => request.post(adminMapping + '/page', BookQueryDTO)
