<template>
    <div class="order-list">
        <el-card class="card">
            <div class="header">
                <div>
                    <h3>我的体检</h3>
                    <p class="sub">
                        体检人：{{ user.name }} ｜ 手机号：{{ user.phone }}
                    </p>
                </div>
                <el-tag :type="statusTag.type" size="medium">
                    {{ statusTag.label }}
                </el-tag>
            </div>
        </el-card>

        <el-card class="card">
            <div slot="header"><span>订单详情</span></div>
            <el-descriptions :column="2" border>
                <el-descriptions-item label="订单编号">
                    {{ order.orderNo }}
                </el-descriptions-item>
                <el-descriptions-item label="支付状态">
                    <el-tag size="small" :type="order.payStatus === '1' ? 'success' : 'danger'">
                        {{ order.payStatus === '1' ? '已支付' : '未支付' }}
                    </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="支付方式">
                    <el-tag size="small" effect="plain">
                        {{ (order.payMethod || '1') === '1' ? '支付宝' : '微信支付' }}
                    </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="创建时间">
                    {{ formatTime(order.addTime || order.orderNo) }}
                </el-descriptions-item>
            </el-descriptions>

            <div class="order-footer">
                <div v-if="order.payStatus === '0'" class="price-box">
                    待付款：<span class="price-num">¥ {{ order.totalPrice }}</span>
                    <el-button type="primary" size="small" icon="el-icon-bank-card" style="margin-left: 20px;"
                        @click="goPay">去支付</el-button>
                </div>
                <div v-else class="price-box">
                    已实付：<span class="price-paid">¥ {{ order.totalPrice }}</span>
                </div>
            </div>
        </el-card>
        <el-card class="card" v-if="order.projects?.length">
            <div slot="header"><span>项目详情</span></div>
            <el-table :data="order.projects" border stripe style="width: 100%">
                <el-table-column type="index" label="#" width="50" align="center"></el-table-column>
                <el-table-column prop="projectName" label="体检项目名称"></el-table-column>
                <el-table-column label="已选细项" min-width="260">
                    <template slot-scope="scope">
                        <div v-if="scope.row.selectedItemNames && scope.row.selectedItemNames.length">
                            <el-tag v-for="(n, idx) in scope.row.selectedItemNames" :key="idx" size="mini"
                                style="margin-right:6px;margin-bottom:4px">
                                {{ n }}
                            </el-tag>
                        </div>
                        <span v-else style="color:#999">无</span>
                    </template>
                </el-table-column>

                <el-table-column label="价格" width="150" align="right">
                    <template slot-scope="scope">
                        <span style="color: #666">¥ {{ scope.row.price }}</span>
                    </template>
                </el-table-column>
            </el-table>
        </el-card>
        <el-card class="card">
            <h4>体检报告</h4>

            <div v-if="reportProjects.length">
                <div v-for="p in reportProjects" :key="p.projectId" style="margin-bottom:20px">
                    <h5>{{ p.projectName }}</h5>
                    <el-table :data="p.items" size="mini" border>
                        <el-table-column prop="name" label="细项" />
                        <el-table-column prop="resume" label="体检小结">
                            <template slot-scope="scope">
                                <span v-if="scope.row.resume">{{ scope.row.resume }}</span>
                                <span v-else style="color:#999">未录入</span>
                            </template>
                        </el-table-column>
                    </el-table>
                </div>
            </div>

            <el-empty v-else description="体检尚未完成，暂无报告" />
        </el-card>

    </div>
</template>

<script>
export default {
    name: 'OrderList',
    data() {
        return {
            user: {},
            reportProjects: [],
            // 初始数据保持与页面渲染结构一致，避免初次渲染报错
            order: {
                orderNo: '',
                addTime: null,
                payStatus: '0',
                payMethod: '1',
                projects: [],
                totalPrice: 0,
                status: '0'
            }
        }
    },
    methods: {
        // 格式化时间戳
        formatTime(orderNo) {
            if (!orderNo) return '-';
            // 简单处理：如果是13位时间戳字符串转数字
            const date = new Date(Number(orderNo));
            return isNaN(date.getTime()) ? orderNo : date.toLocaleString();
        },
        // 拉取“项目->细项列表”的映射（一次请求，后续用 map 合并）
        loadProjectItemsMap() {
            return this.$axios.get('/project/listWithItems', {
                params: { currentPage: 1, pageSize: 9999, status: 1 }
            }).then(res => {
                const list = res.data?.data?.list || [];
                // 你的 listWithItems 若已做成“每个项目带 items[]”，这里就直接用
                // 目标：map[projectId] = ["血压","心率",...]
                const map = new Map();
                list.forEach(p => {
                    const pid = String(p.projectId || p.id);
                    // 兼容 items / selectedItems 两种字段名
                    const items = p.items || p.selectedItems || [];
                    const names = items
                        .map(it => it.name)   // ItemVO 里 name
                        .filter(Boolean);
                    map.set(pid, names);
                });
                return map;
            });
        },

        loadOrder() {
            // userId 为空时不发送请求
            if (!this.user.id) return;
            Promise.all([
                this.$axios.get('/order/getByUserId', { params: { userId: this.user.id } }),
                this.loadProjectItemsMap()
            ]).then(([orderRes, itemMap]) => {
                // 简化判断逻辑
                const list = orderRes.data?.data;
                if (orderRes.data.code === 1 && list?.length) {
                    const rawOrder = list[0];
                    // 先设置订单（后端数据）
                    this.order = {
                        ...rawOrder,
                        status: rawOrder.payStatus || '0',
                        projects: rawOrder.projects || []
                    };
                    this.order.projects = (this.order.projects || []).map(p => {
                        const pid = String(p.projectId || p.id);
                        const names = itemMap.get(pid) || [];
                        return { ...p, selectedItemNames: names };
                    });
                    this.loadReport();
                } else {
                    this.$message.warning('暂无体检订单');
                }
            }).catch(err => {
                console.error(err);
                this.$message.error('加载订单失败');
            });
        },
        loadReport() {
            if (!this.order.id) return;
            this.$axios.get('/order/report', {
                params: { orderId: this.order.id }
            }).then(res => {
                if (res.data.code === 1) {
                    this.reportProjects = res.data.data || [];
                }
            });
        },
        //支付
        goPay() {
            const { orderNo, totalPrice } = this.order;
            if (!orderNo || !totalPrice || Number(totalPrice) <= 0) {
                this.$message.error('订单信息有误，无法支付');
                return;
            }
            // 跳转到支付页面，并把订单信息带过去
            this.$router.push({
                path: '/pay',
                query: {
                    orderNo,
                    amount: Number(totalPrice)
                }
            });
        },
    },
    computed: {
        statusTag() {
            const map = {
                "0": { label: '待体检', type: 'info' },
                "1": { label: '体检中', type: 'warning' },
                "2": { label: '已完成', type: 'success' }
            };
            // 使用 this.order.status 统一控制
            return map[this.order.status] || map["0"];
        }
    },
    created() {
        const userStr = localStorage.getItem('user');
        if (userStr) {
            this.user = JSON.parse(userStr);
            this.loadOrder();
        } else {
            this.$message.error('用户信息失效，请重新登录');
        }
    }
}
</script>

<style scoped>
.order-list {
    padding: 20px;
}

.card {
    margin-bottom: 20px;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.sub {
    color: #888;
    margin-top: 6px;
    font-size: 13px;
}

.total {
    text-align: right;
    margin-top: 15px;
    font-size: 16px;
}

.order-footer {
    margin-top: 20px;
    padding-top: 15px;
    border-top: 1px dashed #eee;
    text-align: right;
}

.price-box {
    font-size: 16px;
    color: #606266;
}

.total span {
    color: #f56c6c;
    font-weight: bold;
}

.price-num {
    color: #f56c6c;
    font-weight: bold;
    font-size: 20px;
}

.price-paid {
    color: #67c23a;
    font-weight: bold;
}
</style>
