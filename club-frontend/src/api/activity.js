import request from './request'

export function list(params) {
  return request({
    url: '/activities',
    method: 'get',
    params
  })
}

export function getById(id) {
  return request({
    url: `/activities/${id}`,
    method: 'get'
  })
}

export function create(data) {
  return request({
    url: '/activities',
    method: 'post',
    data
  })
}

export function update(id, data) {
  return request({
    url: `/activities/${id}`,
    method: 'put',
    data
  })
}

export function remove(id) {
  return request({
    url: `/activities/${id}`,
    method: 'delete'
  })
}

export function register(id) {
  return request({
    url: `/activities/${id}/register`,
    method: 'post'
  })
}

export function cancelRegister(id) {
  return request({
    url: `/activities/${id}/cancel`,
    method: 'post'
  })
}
