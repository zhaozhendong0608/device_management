import request from '@/utils/request'

// 查询实验室管理列表
export function listLab(query) {
  return request({
    url: '/equipment/lab/list',
    method: 'get',
    params: query
  })
}

// 查询实验室管理详细
export function getLab(labId) {
  return request({
    url: '/equipment/lab/' + labId,
    method: 'get'
  })
}

// 新增实验室管理
export function addLab(data) {
  return request({
    url: '/equipment/lab',
    method: 'post',
    data: data
  })
}

// 修改实验室管理
export function updateLab(data) {
  return request({
    url: '/equipment/lab',
    method: 'put',
    data: data
  })
}

// 删除实验室管理
export function delLab(labId) {
  return request({
    url: '/equipment/lab/' + labId,
    method: 'delete'
  })
}
