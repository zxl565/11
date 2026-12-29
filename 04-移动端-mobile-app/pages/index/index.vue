<template>
    <view class="index-page">
        <view class="page-header">
            <text class="page-title">数据填报</text>
            <text class="page-sub">当前用户：{{ username || '未登录' }}</text>
        </view>

        <scroll-view class="body-scroll" scroll-y>
            <!-- 填报表单 -->
            <view class="form-card">
                <view class="form-item column">
                    <text class="label">填报标题</text>
                    <input class="input" v-model="form.title" maxlength="100"
                           placeholder="请输入标题（100 字以内）" placeholder-class="ph" />
                </view>
                <view class="form-item column">
                    <text class="label">填报内容</text>
                    <textarea class="textarea" v-model="form.content" maxlength="500"
                              placeholder="请输入填报内容（500 字以内）" placeholder-class="ph" />
                </view>
                <view class="form-item column">
                    <text class="label">现场图片（可选）</text>
                    <view class="image-row">
                        <view v-if="form.imagePath" class="image-box">
                            <image class="preview" :src="form.imagePath" mode="aspectFill" />
                            <view class="remove" @click="form.imagePath = ''">×</view>
                        </view>
                        <view v-else class="image-add" @click="chooseImage">
                            <text class="plus">+</text>
                            <text class="add-text">选择图片</text>
                        </view>
                    </view>
                </view>
                <button class="submit-btn" :loading="submitting" :disabled="submitting"
                        @click="handleSubmit">提交填报</button>
            </view>

            <!-- 我的最近填报 -->
            <view class="section">
                <view class="section-head">
                    <text class="section-title">我的最近填报</text>
                    <text class="section-link" @click="goMine">查看全部</text>
                </view>
                <view v-if="!myList.length" class="empty-box">
                    <text class="empty-text">暂无填报记录</text>
                </view>
                <view v-else class="record-list">
                    <view class="record-item" v-for="item in myList" :key="item.id">
                        <view class="record-top">
                            <text class="record-title">{{ item.title }}</text>
                            <text class="status-tag" :class="'status-' + item.status">
                                {{ STATUS_TEXT[item.status] }}
                            </text>
                        </view>
                        <text class="record-time">{{ item.createTime }}</text>
                    </view>
                </view>
            </view>
        </scroll-view>
    </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { request, submitReport } from '@/utils/request.js'

const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }

const username = ref('')
const form = ref({ title: '', content: '', imagePath: '' })
const submitting = ref(false)
const myList = ref([])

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
    loadMine()
})

// 我的最近 3 条填报记录
async function loadMine() {
    try {
        const res = await request({
            url: '/api/report/mine',
            method: 'GET',
            data: { pageNum: 1, pageSize: 3 }
        })
        if (res.code === 200 && res.data) {
            myList.value = res.data.list || []
        }
    } catch (e) {
        // 错误提示已在 request.js 中统一处理
    }
}

function chooseImage() {
    uni.chooseImage({
        count: 1,
        sizeType: ['compressed'],
        sourceType: ['album', 'camera'],
        success(res) {
            const file = res.tempFiles && res.tempFiles[0]
            if (file && file.size > 5 * 1024 * 1024) {
                uni.showToast({ title: '图片不能超过 5MB', icon: 'none' })
                return
            }
            form.value.imagePath = res.tempFilePaths[0]
        }
    })
}

async function handleSubmit() {
    const title = form.value.title.trim()
    if (!title) {
        uni.showToast({ title: '请填写标题', icon: 'none' })
        return
    }
    if (title.length > 100) {
        uni.showToast({ title: '标题不能超过 100 字', icon: 'none' })
        return
    }
    if (form.value.content.length > 500) {
        uni.showToast({ title: '内容不能超过 500 字', icon: 'none' })
        return
    }
    submitting.value = true
    try {
        // POST /api/report/submit：带图片走 uni.uploadFile，不带图片走表单请求
        const res = await submitReport({
            title,
            content: form.value.content.trim(),
            filePath: form.value.imagePath
        })
        if (res.code === 200) {
            uni.showToast({ title: '提交成功，等待审核', icon: 'success' })
            form.value = { title: '', content: '', imagePath: '' }
            loadMine()
        } else {
            uni.showModal({ title: '提交失败', content: res.msg || '请稍后重试', showCancel: false })
        }
    } catch (e) {
        // 网络错误已提示
    } finally {
        submitting.value = false
    }
}

function goMine() {
    uni.switchTab({ url: '/pages/mine/mine' })
}
</script>

<style>
.index-page {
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

.body-scroll {
    flex: 1;
    height: 0;
}

.form-card {
    margin: 24rpx;
    background-color: #ffffff;
    border-radius: 24rpx;
    padding: 28rpx 28rpx 30rpx;
    box-shadow: 0 4rpx 18rpx rgba(43, 124, 255, 0.08);
}

.form-item {
    margin-bottom: 26rpx;
}

.form-item.column {
    display: flex;
    flex-direction: column;
}

.label {
    color: #5a6472;
    font-size: 26rpx;
    margin-bottom: 14rpx;
}

.input {
    height: 76rpx;
    padding: 0 20rpx;
    border-radius: 14rpx;
    background-color: #f5f7fa;
    font-size: 28rpx;
    color: #1f2329;
}

.textarea {
    width: 100%;
    height: 180rpx;
    padding: 16rpx 20rpx;
    box-sizing: border-box;
    border-radius: 14rpx;
    background-color: #f5f7fa;
    font-size: 28rpx;
    color: #1f2329;
}

.ph {
    color: #b7bec9;
}

.image-row {
    display: flex;
    align-items: center;
}

.image-add {
    width: 160rpx;
    height: 160rpx;
    border-radius: 16rpx;
    border: 2rpx dashed #c3cbd8;
    background-color: #f8f9fb;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
}

.plus {
    font-size: 52rpx;
    color: #9aa7ba;
    line-height: 56rpx;
}

.add-text {
    font-size: 22rpx;
    color: #9aa7ba;
    margin-top: 6rpx;
}

.image-box {
    position: relative;
    width: 160rpx;
    height: 160rpx;
}

.preview {
    width: 160rpx;
    height: 160rpx;
    border-radius: 16rpx;
}

.remove {
    position: absolute;
    top: -12rpx;
    right: -12rpx;
    width: 40rpx;
    height: 40rpx;
    line-height: 36rpx;
    text-align: center;
    border-radius: 50%;
    background-color: #f56c6c;
    color: #ffffff;
    font-size: 28rpx;
}

.submit-btn {
    margin-top: 8rpx;
    height: 88rpx;
    line-height: 88rpx;
    border-radius: 44rpx;
    background-color: #2b7cff;
    color: #ffffff;
    font-size: 32rpx;
    letter-spacing: 4rpx;
}

.submit-btn[disabled] {
    background-color: #9dc0ff;
}

.section {
    margin: 4rpx 24rpx 40rpx;
}

.section-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16rpx;
    padding: 0 6rpx;
}

.section-title {
    font-size: 30rpx;
    font-weight: bold;
    color: #1f2329;
}

.section-link {
    font-size: 26rpx;
    color: #2b7cff;
}

.empty-box {
    padding: 50rpx 0;
    text-align: center;
    background-color: #ffffff;
    border-radius: 20rpx;
}

.empty-text {
    color: #b0b7c3;
    font-size: 26rpx;
}

.record-list {
    display: flex;
    flex-direction: column;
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
    color: #1f2329;
    margin-right: 16rpx;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
}

.status-tag {
    font-size: 22rpx;
    padding: 4rpx 14rpx;
    border-radius: 20rpx;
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

.record-time {
    display: block;
    margin-top: 10rpx;
    font-size: 22rpx;
    color: #a8b0bd;
}
</style>
