<template>
    <div class="home">
        <el-card class="welcome-card">
            <h2>欢迎使用体检预约系统</h2>
            <p class="sub-title">请通过下方功能入口开始您的体检流程</p>
        </el-card>
        <el-row :gutter="20" class="entry-list">
            <el-col :span="6">
                <el-card class="entry-card" @click.native="goCreate">
                    <i class="el-icon-edit-outline icon"></i>
                    <div class="title">体检开单</div>
                    <div class="desc">选择体检项目，生成体检订单</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-card class="entry-card" @click.native="goOrderList">
                    <i class="el-icon-document icon"></i>
                    <div class="title">我的体检</div>
                    <div class="desc">查看体检进度与报告</div>
                </el-card>
            </el-col>
            <el-col :span="6">
                <el-popover placement="top" width="260" trigger="hover">
                    <div class="user-popover-content">
                        <h3 style="margin-top: 0;">账户详情</h3>
                        <p><strong>姓名：</strong>{{ user ? user.name : '未登录' }}</p>
                        <p><strong>手机号：</strong>{{ user ? user.phone : '-' }}</p>
                    </div>
                    <el-card slot="reference" class="entry-card">
                        <i class="el-icon-user icon"></i>
                        <div class="title">个人信息</div>
                        <div class="desc">鼠标悬停查看详情</div>
                    </el-card>
                </el-popover>
            </el-col>
            <el-col :span="6">
                <el-card class="entry-card logout" @click.native="logout">
                    <i class="el-icon-switch-button icon"></i>
                    <div class="title">退出登录</div>
                    <div class="desc">安全退出当前账号</div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script>
export default {
    name: 'Home',
    data() {
        return {
            user: null
        }
    },
    methods: {
        goCreate() {
            this.$router.push('/order/create')
        },
        goOrderList() {
            this.$router.push({
                path: '/order/list',
                query: {
                    userId: this.user.id
                }
            });
        },
        logout() {
            this.$confirm('您确定要安全退出系统吗？', '提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                // 2. 清理数据：只删除普通用户的缓存
                localStorage.removeItem('user');
                // 3. 成功提示
                this.$message.success('已退出登录');
                // 4. 路由跳转：回到登录页
                // replace 比 push 更好，因为它不会在浏览器留下历史记录，防止点击“后退”回到主页
                this.$router.replace('/login');
            }).catch(() => {
                // 用户点击取消，什么也不做
            });
        }
    },
    created() {
        const userStr = localStorage.getItem('user');
        const adminStr = localStorage.getItem('admin');
        if (userStr) {
            this.user = JSON.parse(userStr)
        } else if (adminStr) {
            this.$message.warning('管理员请使用后台管理界面');
            this.$router.push('/main');
        } else {
            this.$router.push('/login')
        }
    }
}
</script>

<style scoped>
/* 原有样式保持不变 */
.home {
    padding: 30px;
}

.welcome-card {
    margin-bottom: 30px;
}

.sub-title {
    color: #888;
    margin-top: 10px;
}

.entry-list {
    margin-top: 20px;
}

.entry-card {
    cursor: pointer;
    text-align: center;
    padding: 20px;
    transition: all 0.3s;
    height: 160px;
}

.entry-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.icon {
    font-size: 32px;
    color: #409EFF;
    margin-bottom: 10px;
}

.title {
    font-size: 16px;
    font-weight: bold;
}

.desc {
    font-size: 13px;
    color: #888;
    margin-top: 5px;
}

.logout .icon {
    color: #f56c6c;
}

/* 浮窗自定义样式 */
.user-popover-content p {
    margin: 10px 0;
    font-size: 14px;
    color: #606266;
    line-height: 1.6;
}

.user-popover-content strong {
    color: #333;
    width: 70px;
    display: inline-block;
}
</style>