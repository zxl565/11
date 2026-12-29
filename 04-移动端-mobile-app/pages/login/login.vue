<template>
    <view class="login-page">
        <!-- 顶部标题区 -->
        <view class="header">
            <view class="logo">填</view>
            <text class="title">数据填报统计系统</text>
            <text class="subtitle">UniApp + Vue3 + Spring Boot 跨端数据填报</text>
        </view>

        <!-- 登录表单 -->
        <view class="form-card">
            <view class="form-item">
                <text class="label">账号</text>
                <input class="input" v-model="form.username" placeholder="请输入账号"
                       placeholder-class="ph" />
            </view>
            <view class="form-item">
                <text class="label">密码</text>
                <input class="input" v-model="form.password" password placeholder="请输入密码"
                       placeholder-class="ph" />
            </view>

            <button class="login-btn" :loading="loading" :disabled="loading" @click="handleLogin">
                登 录
            </button>
            <view class="tip">测试账号：zhangsan / 123456</view>
        </view>
    </view>
</template>

<script setup>
import { ref } from 'vue'
import { request } from '@/utils/request.js'

const form = ref({ username: '', password: '' })
const loading = ref(false)

// 前端校验：账号、密码不能为空
function validate() {
    if (!form.value.username.trim()) {
        uni.showToast({ title: '账号不能为空', icon: 'none' })
        return false
    }
    if (!form.value.password.trim()) {
        uni.showToast({ title: '密码不能为空', icon: 'none' })
        return false
    }
    return true
}

async function handleLogin() {
    if (!validate()) return
    loading.value = true
    try {
        // 登录接口：POST /api/auth/login，返回 { token, username, role }
        const res = await request({
            url: '/api/auth/login',
            method: 'POST',
            data: {
                username: form.value.username.trim(),
                password: form.value.password.trim()
            }
        })
        if (res.code === 200) {
            uni.setStorageSync('token', res.data.token)
            uni.setStorageSync('user', {
                username: res.data.username,
                role: res.data.role
            })
            uni.showToast({ title: '登录成功', icon: 'success' })
            setTimeout(() => {
                uni.switchTab({ url: '/pages/index/index' })
            }, 500)
        } else {
            uni.showModal({
                title: '登录失败',
                content: res.msg || '账号或密码错误',
                showCancel: false
            })
        }
    } catch (e) {
        // 网络错误与 401 已在 request.js 中提示
    } finally {
        loading.value = false
    }
}
</script>

<style>
.login-page {
    min-height: 100vh;
    background: linear-gradient(180deg, #2b7cff 0%, #5aa0ff 38%, #f5f6fa 38%, #f5f6fa 100%);
    padding: 0 32rpx;
}

.header {
    padding: 90rpx 24rpx 70rpx;
    display: flex;
    flex-direction: column;
}

.logo {
    width: 120rpx;
    height: 120rpx;
    border-radius: 32rpx;
    background-color: rgba(255, 255, 255, 0.22);
    color: #ffffff;
    font-size: 60rpx;
    font-weight: bold;
    text-align: center;
    line-height: 120rpx;
    margin-bottom: 30rpx;
}

.title {
    color: #ffffff;
    font-size: 48rpx;
    font-weight: bold;
    letter-spacing: 4rpx;
}

.subtitle {
    color: rgba(255, 255, 255, 0.85);
    font-size: 26rpx;
    margin-top: 14rpx;
}

.form-card {
    background-color: #ffffff;
    border-radius: 24rpx;
    padding: 48rpx 36rpx 36rpx;
    box-shadow: 0 8rpx 30rpx rgba(43, 124, 255, 0.12);
}

.form-item {
    display: flex;
    align-items: center;
    border-bottom: 1rpx solid #eef0f4;
    padding-bottom: 22rpx;
    margin-bottom: 34rpx;
}

.label {
    width: 100rpx;
    color: #5a6472;
    font-size: 28rpx;
}

.input {
    flex: 1;
    height: 60rpx;
    font-size: 30rpx;
    color: #1f2329;
}

.ph {
    color: #b7bec9;
}

.login-btn {
    margin-top: 20rpx;
    height: 88rpx;
    line-height: 88rpx;
    border-radius: 44rpx;
    background-color: #2b7cff;
    color: #ffffff;
    font-size: 32rpx;
    letter-spacing: 6rpx;
}

.login-btn[disabled] {
    background-color: #9dc0ff;
}

.tip {
    margin-top: 24rpx;
    text-align: center;
    color: #9aa3b0;
    font-size: 24rpx;
}
</style>
