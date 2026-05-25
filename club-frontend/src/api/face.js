import request from './request'

export function registerFace(data) {
  return request({
    url: '/face/register',
    method: 'post',
    data
  })
}

export function detectFace(data) {
  return request({
    url: '/face/detect',
    method: 'post',
    data
  })
}

export function deleteFace(faceId) {
  return request({
    url: `/face/${faceId}`,
    method: 'delete'
  })
}
