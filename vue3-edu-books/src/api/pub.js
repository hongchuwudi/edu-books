import request from '@/utils/request'

//  前缀URI
const mapping = "/admin/publisher";

// 获取出版社详情
export const getPubById = id => request.get(mapping + '/detail'+ `/${id}`)

// 添加教材
export const addPub = pubDTO => request.post(mapping + '/add', pubDTO)

// 删除教材
export const deletePub = pubId => request.delete(mapping + '/delete', { params: { pubId } })

// 更新教材
export const updatePub = pubDTO => request.put(mapping + '/update', pubDTO)

// 条件分页查询教材
export const querypubByPage = pubQueryDTO => request.get(mapping + '/list', { params: pubQueryDTO })

//  获取所有出版社
export const getAllPub = () => request.get(mapping + '/listAll')

//  获取出版社数量
export const getPubCount = () => request.get(mapping + '/total')
