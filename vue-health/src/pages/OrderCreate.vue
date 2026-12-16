<template>
  <div class="order-create">
    <el-card>
      <div slot="header">
        <span>体检开单</span>
      </div>
      <!-- 体检项目列表 -->
      <el-table ref="projectTable" :data="projectList" border @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column label="序号" width="70">
          <template slot-scope="scope">{{ scope.$index + 1 }}</template>
        </el-table-column>
        <el-table-column prop="name" label="项目名称" />
        <el-table-column prop="price" label="价格（元）" width="120" />
        <el-table-column label="包含细项">
          <template slot-scope="scope">
            <div v-if="scope.row.items && scope.row.items.length">
              <el-tag v-for="it in scope.row.items" :key="it.id" size="mini" style="margin-right:4px">
                {{ it.name }}
              </el-tag>
            </div>
            <span v-else style="color:#999">无</span>
          </template>
        </el-table-column>

      </el-table>
      <!-- 底部操作区 -->
      <div class="footer">
        <div class="total">
          已选 {{ selectedProjects.length }} 项，
          总价：<span class="price">¥ {{ totalPrice }}</span>
        </div>
        <el-button type="primary" @click="submitOrder">提交开单</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'OrderCreate',
  data() {
    return {
      projectList: [],        // 所有体检项目
      selectedProjects: [],    // 选中的项目
      queryParams: {
        currentPage: 1,
        pageSize: 10,
        status: 1,
      },
      deptList: []
    }
  },
  computed: {
    // 计算总价
    totalPrice() {
      return this.selectedProjects.reduce((sum, item) => sum + item.price, 0);
    }
  },
  created() {
    //this.loadDeptList();
    this.loadProjectList();
  },
  methods: {
    // 查询体检项目
    loadProjectList() {
      this.$axios.get('/project/listWithItems', { params: this.queryParams }).then(res => {
        // 根据你后端返回结构调整
        if (res.data.code === 1) {
          this.projectList = res.data.data.list || []
        } else {
          this.$message.error(res.data.msg || "获取数据失败");
        }
      }).catch(err => {
        console.error(err);
        this.$message.error("获取项目列表失败，请检查后端控制台日志");
      });
    },
    
    // 勾选变化
    handleSelectionChange(val) {
      this.selectedProjects = val
    },
    // 提交开单
    submitOrder() {
      const user = JSON.parse(localStorage.getItem('user'));
      if (!user) {
        this.$message.error('请先登录');
        return;
      }
      const orderData = {
        userId: user.id,
        totalPrice: this.totalPrice,
        payStatus: "0",
        payMethod: "1",
        projects: this.selectedProjects.map(p => ({
          projectId: p.id || p.projectId,
          projectName: p.name || p.projectName,
          price: p.price,
          selectedItemIds: (p.selectedItemIds || []).map(x => Number(x))
        }))
      }
      this.$axios.post('/order/create', orderData)
        .then(res => {
          if (res.data.code === 1) {
            // 1) 构造本次开单的“回显数据”（包含细项名）
            const cache = {
              userId: user.id,
              orderNo: null,
              ts: Date.now()
            };
            // 2) 存入 localStorage（建议按用户隔离）
            localStorage.setItem(`order_preview_${user.id}`, JSON.stringify(cache));
            this.$message.success('体检开单成功');
            this.$router.push({ path: '/order/list', query: { userId: user.id } });
          }
          else {
            this.$message.error(res.data.msg || '开单失败');
          }
        })
        .catch(err => {
          console.error('创建订单失败:', err);
          this.$message.error('创建订单失败，请检查控制台错误');
        });
    }
  }
}
</script>

<style scoped>
.order-create {
  padding: 20px;
}

.footer {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  color: #f56c6c;
  font-weight: bold;
}
</style>
