import request from '@/utils/request'
const orderDTO = {
  orderQuantity: null, //  下单数量 
  bookId: null,        //  教材id
  orderUserId: null,  //  下单用户id
  orderType: null      //  下单类型
}
const userMapping = "/user/order"
const adminMapping = "/admin/order"
//  下单
export const orderBook = orderDTO => request.post(userMapping + '/place', orderDTO)

//  取消订单
export const cancelOrder = orderId => request.post(userMapping + '/cancel' + `/${orderId}`)

// 完成订单
export const completeOrder = orderId => request.post(userMapping + `/complete/${orderId}`)

// 获取我的订单
export const getMyOrders = () => request.get(userMapping + "/my")

// 分页查询订单
export const queryOrders = (params) => request.get(adminMapping + '/list', { params })
