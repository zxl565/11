// Spring Boot 后端根地址（真机调试时改成电脑的局域网 IP，如 http://192.168.1.10:8080）
export const BASE_URL = 'http://localhost:8080'

export function getToken() {
    return uni.getStorageSync('token') || ''
}

/**
 * 统一网络请求封装：自动携带 JWT 令牌，处理 401 跳转登录
 * @param {Object} options { url, method, data, header }
 */
export function request(options) {
    const header = Object.assign(
        { 'Content-Type': 'application/json' },
        getToken() ? { Authorization: 'Bearer ' + getToken() } : {},
        options.header || {}
    )
    return new Promise((resolve, reject) => {
        uni.request({
            url: BASE_URL + options.url,
            method: options.method || 'GET',
            data: options.data || {},
            header,
            timeout: 8000,
            success(res) {
                const body = res.data || {}
                if (res.statusCode === 401) {
                    uni.removeStorageSync('token')
                    uni.removeStorageSync('user')
                    uni.showToast({ title: '登录已失效，请重新登录', icon: 'none' })
                    setTimeout(() => uni.reLaunch({ url: '/pages/login/login' }), 600)
                    reject(body)
                    return
                }
                resolve(body)
            },
            fail(err) {
                uni.showToast({ title: '网络请求失败，请检查后端服务', icon: 'none' })
                reject(err)
            }
        })
    })
}

/**
 * 填报提交（含图片上传）：multipart/form-data 上传到 POST /api/report/submit
 */
export function submitReport({ title, content, filePath }) {
    if (filePath) {
        return new Promise((resolve, reject) => {
            uni.uploadFile({
                url: BASE_URL + '/api/report/submit',
                filePath,
                name: 'file',
                formData: { title: title, content: content || '' },
                header: getToken() ? { Authorization: 'Bearer ' + getToken() } : {},
                success(res) {
                    try {
                        resolve(JSON.parse(res.data))
                    } catch (e) {
                        reject(e)
                    }
                },
                fail(err) {
                    uni.showToast({ title: '图片上传失败，请检查后端服务', icon: 'none' })
                    reject(err)
                }
            })
        })
    }
    // 不进图片时用表单方式提交，后端 @RequestParam 才能正确接收
    return request({
        url: '/api/report/submit',
        method: 'POST',
        data: { title: title, content: content || '' },
        header: { 'Content-Type': 'application/x-www-form-urlencoded' }
    })
}
