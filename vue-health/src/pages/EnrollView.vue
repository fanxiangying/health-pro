<template>
    <div class="login-container"> <div class="login-box enroll-box"> <h2 class="title">用户注册</h2>

            <el-form :model="enrollForm" :rules="rules" ref="enrollForm" label-width="70px" size="small">
                <el-form-item label="手机号" prop="phone">
                    <el-input v-model="enrollForm.phone" placeholder="请输入手机号"></el-input>
                </el-form-item>
                
                <el-form-item label="身份证" prop="idcard">
                    <el-input v-model="enrollForm.idcard" placeholder="请输入身份证号"></el-input>
                </el-form-item>

                <el-row>
                    <el-col :span="13">
                        <el-form-item label="姓名" prop="name">
                            <el-input v-model="enrollForm.name" placeholder="请输入姓名"></el-input>
                        </el-form-item>
                    </el-col>
                    <el-col :span="11">
                        <el-form-item label="性别" label-width="50px">
                            <el-radio-group v-model="enrollForm.sex">
                                <el-radio label="男">男</el-radio>
                                <el-radio label="女">女</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </el-col>
                </el-row>

                <el-form-item label="账号" prop="account">
                    <el-input v-model="enrollForm.account" placeholder="请输入账号"></el-input>
                </el-form-item>

                <el-form-item label="密码" prop="pwd">
                    <el-input v-model="enrollForm.pwd" type="password" placeholder="请输入密码"></el-input>
                </el-form-item>

                <el-form-item label="再确认" prop="rePwd">
                    <el-input v-model="enrollForm.rePwd" type="password" placeholder="请再次输入密码"></el-input>
                </el-form-item>

                <el-form-item label="生日" prop="birthday">
                    <el-date-picker v-model="enrollForm.birthday" type="date" placeholder="选择日期"
                        value-format="yyyy-MM-dd" style="width: 100%;">
                    </el-date-picker>
                </el-form-item>

                <el-form-item label-width="0" style="margin-top: 20px;">
                    <el-button type="primary" @click="submitForm" style="width: 100%;">
                        立即注册
                    </el-button>
                </el-form-item>

                <div style="text-align: center; font-size: 13px; color: #999;">
                    已有账号？
                    <el-link type="primary" :underline="false" @click="$router.push('/login')"
                        style="font-size: 13px; vertical-align: baseline;">
                        去登录
                    </el-link>
                </div>
            </el-form>
        </div>
    </div>
</template>

<script>
export default {
    data() {
        const validatePass2 = (rule, value, callback) => {
            if (value !== this.enrollForm.pwd) {
                callback(new Error('两次输入密码不一致!'));
            } else {
                callback();
            }
        };
        return {
            enrollForm: {
                phone: '',
                idcard: '',
                name: '',
                account: '',
                pwd: '',
                rePwd: '',
                sex: '男',
                birthday: ''
            },
            rules: {
                phone: [
                    { required: true, message: '请输入手机号', trigger: 'blur' },
                    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式错误', trigger: 'blur' }
                ],
                idcard: [
                    { required: true, message: '请输入身份证号', trigger: 'blur' },
                    { pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/, message: '身份证格式错误', trigger: 'blur' }
                ],
                name: [
                    { required: true, message: '请输入姓名', trigger: 'blur' }
                ],
                pwd: [
                    { required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '长度至少6位', trigger: 'blur' }
                ],
                rePwd: [
                    { required: true, message: '请确认密码', trigger: 'blur' }, { validator: validatePass2, trigger: 'blur' }
                ]
            }
        };
    },
    methods: {
        submitForm() {
            this.$refs.enrollForm.validate((valid) => {
                if (valid) {
                    this.$axios.post('/user/addUser', this.enrollForm)
                        .then(res => {
                            if (res.data.code == 1) {
                                this.$message.success('注册成功，请登录');
                                this.$router.push('/login');
                            } else {
                                this.$message.error(res.data.msg);
                            }
                        })
                }
            })
        }
    }
}
</script>

<style scoped>
/* 1. 完全复用登录页的缩放逻辑和背景设置 */
.login-container {
    height: 100vh;
    background-color: #f5f7fa;
    display: flex;
    justify-content: center;
    align-items: center; /* 垂直居中，解决缩放跑偏问题 */
    background-image: url('@/assets/hzhf.jpg');
    background-size: cover;
    background-position: center;
    background-repeat: no-repeat;
}

/* 2. 统一盒子样式 */
.login-box {
    width: 360px; /* 与登录页宽度一致 */
    padding: 25px 35px;
    background-color: #fff;
    border-radius: 6px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

/* 3. 压缩表单高度的核心设置 */
.enroll-box .el-form-item {
    margin-bottom: 12px; /* 减小每个输入框的下间距 */
}

.title {
    text-align: center;
    margin-bottom: 20px;
    color: #333;
    font-size: 20px;
    font-weight: bold;
}

/* 调整单选框组的高度对齐 */
.el-radio-group {
    display: flex;
    align-items: center;
    height: 32px; /* Element small 尺寸的高度 */
}
</style>