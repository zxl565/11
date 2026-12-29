<template>
    <view class="mine-page">
        <view class="page-header">
            <text class="page-title">我的填报</text>
            <text class="page-sub">{{ username || '未登录' }} · 共 {{ total }} 条记录</text>
        </view>

        <!-- 状态筛选 -->
        <view class="filter-bar">
            <view v-for="tab in tabs" :key="tab.value" class="filter-item"
                  :class="{ active: currentStatus === tab.value }" @click="switchStatus(tab.value)">
                {{ tab.label }}
            </view>
        </view>

        <scroll-view class="list-scroll" scroll-y>
            <view v-if="loading" class="state-box">
                <text class="state-text">数据加载中…</text>
            </view>
            <view v-else-if="list.length === 0" class="state-box">
                <text class="state-text">暂无填报记录，去首页提交一条吧</text>
            </view>
            <view v-else class="record-list">
                <view class="record-item" v-for="item in list" :key="item.id">
                    <view class="record-top">
                        <text class="record-title">{{ item.title }}</text>
                        <text class="status-tag" :class="'status-' + item.status">
                            {{ STATUS_TEXT[item.status] }}
                        </text>
                    </view>
                    <text v-if="item.content" class="record-content">{{ item.content }}</text>
                    <image v-if="item.imageUrl" class="record-image" :src="BASE_URL + item.imageUrl"
                           mode="aspectFill" />
                    <text class="record-time">提交时间：{{ item.createTime }}</text>
                </view>
            </view>

            <button class="logout-btn" @click="handleLogout">退出登录</button>
        </scroll-view>
    </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { request, BASE_URL } from '@/utils/request.js'

const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const tabs = [
    { label: '全部', value: '' },
    { label: '待审核', value: 0 },
    { label: '已通过', value: 1 },
    { label: '已驳回', value: 2 }
]

const username = ref('')
const list = ref([])
const total = ref(0)
const loading = ref(false)
const currentStatus = ref('')

function checkLogin() {
    if (!uni.getStorageSync('token')) {
        uni.reLaunch({ url: '/pages/login/login' })
        return false
    }
    return true
}

onShow(() => {
    if (!checkLogin()) return
    const user = uni.getStorageSync('user')
    username.value = (user && user.username) || ''
    loadList()
})

async function loadList() {
    loading.value = true
    try {
        const query = { pageNum: 1, pageSize: 20 }
        if (currentStatus.value !== '') query.status = currentStatus.value
        const res = await request({ url: '/api/report/mine', method: 'GET', data: query })
        if (res.code === 200 && res.data) {
            list.value = res.data.list || []
            total.value = res.data.total || 0
        }
    } catch (e) {
        // 错误提示已在 request.js 中统一处理
    } finally {
        loading.value = false
    }
}

function switchStatus(value) {
    if (currentStatus.value === value) return
    currentStatus.value = value
    loadList()
}

function handleLogout() {
    uni.removeStorageSync('token')
    uni.removeStorageSync('user')
    uni.reLaunch({ url: '/pages/login/login' })
}
</script>

<style>
.mine-page {
    height: 100vh;
    display: flex;
    flex-direction: column;
    background-color: #f5f6fa;
}

.page-header {
    padding: 26rpx 32rpx 22rpx;
    background-color: #2b7cff;
    display: flex;
    flex-direction: column;
}

.page-title {
    color: #ffffff;
    font-size: 40rpx;
    font-weight: bold;
}

.page-sub {
    color: rgba(255, 255, 255, 0.82);
    font-size: 24rpx;
    margin-top: 10rpx;
}

.filter-bar {
    display: flex;
    background-color: #ffffff;
    padding: 16rpx 20rpx;
}

.filter-item {
    flex: 1;
    text-align: center;
    font-size: 26rpx;
    color: #5a6472;
    padding: 12rpx 0;
    border-radius: 30rpx;
}

.filter-item.active {
    color: #2b7cff;
    background-color: #eef5ff;
    font-weight: bold;
}

.list-scroll {
    flex: 1;
    height: 0;
}

.state-box {
    padding: 90rpx 0;
    text-align: center;
}

.state-text {
    color: #b0b7c3;
    font-size: 26rpx;
}

.record-list {
    padding: 20rpx;
}

.record-item {
    background-color: #ffffff;
    border-radius: 20rpx;
    padding: 24rpx 26rpx;
    margin-bottom: 16rpx;
}

.record-top {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.record-title {
    flex: 1;
    font-size: 28rpx;
    font-weight: bold;
    color: #1f2329;
    margin-right: 16rpx;
}

.status-tag {
    font-size: 22rpx;
    padding: 4rpx 14rpx;
    border-radius: 20rpx;
    flex-shrink: 0;
}

.status-0 {
    color: #e6a23c;
    background-color: #fdf6ec;
}

.status-1 {
    color: #67c23a;
    background-color: #f0f9eb;
}

.status-2 {
    color: #f56c6c;
    background-color: #fef0f0;
}

.record-content {
    display: block;
    margin-top: 12rpx;
    font-size: 26rpx;
    color: #5a6472;
    line-height: 1.5;
}

.record-image {
    display: block;
    width: 220rpx;
    height: 220rpx;
    border-radius: 14rpx;
    margin-top: 16rpx;
}

.record-time {
    display: block;
    margin-top: 14rpx;
    font-size: 22rpx;
    color: #a8b0bd;
}

.logout-btn {
    margin: 30rpx 20rpx 60rpx;
    height: 84rpx;
    line-height: 84rpx;
    border-radius: 42rpx;
    background-color: #ffffff;
    color: #f56c6c;
    font-size: 30rpx;
    border: 1rpx solid #f3d4d4;
}
</style>
