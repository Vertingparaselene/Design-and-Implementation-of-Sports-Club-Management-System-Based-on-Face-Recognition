import request from './request'

export function list(params) {
  return request({
    url: '/members',
    method: 'get',
    params
  })
}

export function getById(id) {
  return request({
    url: `/members/${id}`,
    method: 'get'
  })
}

export function create(data) {
  return request({
    url: '/members',
    method: 'post',
    data
  })
}

export function update(id, data) {
  return request({
    url: `/members/${id}`,
    method: 'put',
    data
  })
}

export function remove(id) {
  return request({
    url: `/members/${id}`,
    method: 'delete'
  })
}

export function search(keyword) {
  return request({
    url: '/members/search',
    method: 'get',
    params: { keyword }
  })
}
