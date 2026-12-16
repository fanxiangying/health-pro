<template>
  <div>
    <el-container>
      <el-header>
        <div class="header-right" style="float: right;">
          <el-popover placement="bottom-end" width="220" trigger="hover" :offset="10" popper-class="my-profile-popover">
            <div style="text-align: center; padding: 10px 0;">
              <el-avatar :size="60"
                src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"></el-avatar>
              <div style="margin-top: 15px; border-top: 1px solid #eee; padding-top: 10px;">
                <p style="margin: 5px 0;"><strong>姓名：</strong>{{ adminInfo ? adminInfo.name : '未知' }}</p>
                <p style="margin: 5px 0;"><strong>账号：</strong>{{ adminInfo ? adminInfo.account : '-' }}</p>
              </div>
            </div>

            <el-dropdown slot="reference" @command="handleCommand">
              <span class="user-dropdown">
                <el-avatar size="small"
                  src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png"></el-avatar>
                <span class="username">我的</span>
                <i class="el-icon-arrow-down"></i>
              </span>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item command="profile"><i class="el-icon-user"></i> 个人中心</el-dropdown-item>
                <el-dropdown-item command="password"><i class="el-icon-key"></i> 修改密码</el-dropdown-item>
                <el-dropdown-item divided command="logout"><i class="el-icon-switch-button"></i> 退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
          </el-popover>
        </div>
        <el-dialog title="修改密码" :visible.sync="pwdDialogVisible" width="400px" append-to-body>
          <el-form :model="pwdForm" label-width="80px">
            <el-form-item label="原密码">
              <el-input v-model="pwdForm.oldPwd" type="password" show-password></el-input>
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPwd" type="password" show-password></el-input>
            </el-form-item>
          </el-form>
          <div slot="footer">
            <el-button @click="pwdDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="submitPwdChange">确定</el-button>
          </div>
        </el-dialog>
      </el-header>
      <el-container>
        <el-aside width="200px">
          <el-menu router default-active="2" class="el-menu-vertical-demo" background-color="#545c64" text-color="#fff"
            active-text-color="#ffd04b" style="height: 100vh;">
            <el-submenu index="1">
              <template slot="title">
                <i class="el-icon-user" style="color: #FFD700;"></i>
                <span>人员管理</span>
              </template>
              <el-menu-item index="/main/user">
                <i class="el-icon-user-solid"></i>
                <span slot="title">用户管理</span>
              </el-menu-item>
              <el-menu-item index="/main/admin">
                <i class="el-icon-s-custom"></i>
                <span slot="title">管理员管理</span>
              </el-menu-item>
            </el-submenu>

            <el-submenu index="2">
              <template slot="title">
                <i class="el-icon-collection" style="color: #409EFF;"></i>
                <span>体检项目管理</span>
              </template>
              <el-menu-item index="/main/dept">
                <i class="el-icon-notebook-2"></i>
                <span slot="title">科室管理</span>
              </el-menu-item>
              <el-menu-item index="/main/project">
                <i class="el-icon-notebook-1"></i>
                <span slot="title">项目管理</span>
              </el-menu-item>
              <el-menu-item index="/main/item">
                <i class="el-icon-tickets"></i>
                <span slot="title">细项管理</span>
              </el-menu-item>
            </el-submenu>

            <el-submenu index="3">
              <template slot="title">
                <i class="el-icon-data-analysis" style="color: #42B983;"></i>
                <span>运营统计</span>
              </template>
              <el-menu-item index="/main/stat">
                <i class="el-icon-pie-chart"></i>
                <span slot="title">用户和体检数据</span>
              </el-menu-item>
            </el-submenu>
          </el-menu>
        </el-aside>
        <el-main>
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  data() {
    return {
      adminInfo: null,       // 存储当前管理员信息
      pwdDialogVisible: false, // 控制修改密码弹窗
      pwdForm: {
        oldPwd: '',
        newPwd: ''
      }
    }
  },
  methods: {
    handleCommand(command) {
      if (command === 'logout') {
        this.logout();
      } else if (command === 'password') {
        this.pwdDialogVisible = true; // 打开修改密码弹窗
      } else if (command === 'profile') {
        this.$message('个人中心功能开发中...');
      }
    },
    //退出登录
    logout() {
      this.$confirm('此操作将退出登录, 是否继续?', '提示', {
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('admin');
        this.$message.success('已退出登录');
        this.$router.push('/login');
      }).catch(() => { });
    },
    // 提交修改密码
    submitPwdChange() {
      if (!this.pwdForm.newPwd) {
        return this.$message.error('请输入新密码');
      }

      this.$axios.get('/admin/updatePwd', {
        params: {
          id: this.adminInfo.id,
          pwd: this.pwdForm.newPwd
        }
      }).then(res => {
        if (res.data.code === 1) {
          this.$message.success('密码修改成功，请重新登录');
          localStorage.removeItem('admin');
          this.$router.push('/login');
        } else {
          this.$message.error(res.data.msg || '修改失败');
        }
      })
    }
  },
  created() {
    // 页面加载时从本地获取管理员信息
    const adminStr = localStorage.getItem('admin');
    if (adminStr) {
      this.adminInfo = JSON.parse(adminStr);
    }
  }
}
</script>

<style>
html,
body {
  height: 100%;
  overflow: hidden;
}

.header {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  padding-right: 30px;
  background-color: #fff;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 20px;
  transition: all 0.2s;
}

.user-dropdown:hover {
  /* background-color: #faf5f9; */
  background-color: #d07aff;
}

.username {
  margin: 0 6px;
  font-size: 14px;
  color: #333;
}

.user-dropdown i {
  font-size: 12px;
  color: #999;
}

.el-header,
.el-footer {
  background-color: #B3C0D1;
  color: #333;
}

.el-aside {
  background-color: #D3DCE6;
  color: #333;
  height: 100vh;
  position: fixed;
}

.el-main {
  background-color: #E9EEF3;
  color: #333;
  margin-left: 200px;
  /* 等于 el-aside 宽度 */
  padding-top: 60px;
  height: calc(100vh - 60px);
  overflow-y: auto;
}

body>.el-container {
  margin-bottom: 40px;
}
</style>