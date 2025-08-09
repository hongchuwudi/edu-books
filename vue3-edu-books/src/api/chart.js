import request from '@/utils/request'

export  const countInBound = () => request.get('/admin/chart/inbound')

//  获取存储过程统计
export const getTextbookStatistics = (startDate, endDate, bookId) => {
  return request.get('/admin/chart/statistics', {
    params: {
      startDate,
      endDate,
      bookId
    }
  })
}