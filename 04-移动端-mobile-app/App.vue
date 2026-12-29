<script>
export default {
    onLaunch() {
        // 应用启动时先判断本地是否保存了登录状态，未登录直接进入登录页
        const isLogin = uni.getStorageSync('isLogin')
        if (!isLogin) {
            uni.reLaunch({ url: '/pages/login/login' })
        }
        console.log('App Launch，当前登录状态：', isLogin)
    },
    onShow() {
        console.log('App Show')
    }
}
</script>

<style>
/* 全局公共样式 */
page {
    background-color: #f5f6fa;
    font-family: -apple-system, "PingFang SC", "Microsoft YaHei", sans-serif;
    font-size: 14px;
    color: #1f2329;
}

view, text, input, button {
    box-sizing: border-box;
}
</style>
