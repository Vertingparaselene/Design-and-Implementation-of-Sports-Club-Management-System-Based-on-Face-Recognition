import request from './request'

export function checkIn(data) {
  return request({
    url: '/checkin',
    method: 'post',
    data
  })
}

export function getRecords(params) {
  return request({
    url: '/checkin/records',
    method: 'get',
    params
  })
}

export function getTodayRecords() {
  return request({
    url: '/checkin/today',
    method: 'get'
  })
}
