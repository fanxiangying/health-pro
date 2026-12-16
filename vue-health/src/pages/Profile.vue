<template>
  <div class="profile">
    <el-card>
      <h2>个人信息</h2>

      <el-descriptions :column="1" border>
        <el-descriptions-item label="姓名">
          {{ user.name }}
        </el-descriptions-item>

        <el-descriptions-item label="手机号">
          {{ user.phone }}
        </el-descriptions-item>

        <el-descriptions-item label="身份证号">
          {{ user.idCard }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      user: {}
    }
  },
  created() {
    const userStr = localStorage.getItem('user')
    if (userStr) {
      this.user = JSON.parse(userStr)
    } else {
      this.$router.push('/login')
    }
  }
}
</script>
