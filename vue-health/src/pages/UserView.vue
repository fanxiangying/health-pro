<template>
    <div>
        <!--条件查询-->
        <el-form ref="form" label-width="80px">
            <el-row>
                <el-col :span="8">
                    <el-form-item label="账号">
                        <el-input style="width:240px;" placeholder="请输入账号" v-model="queryParams.account"></el-input>
                    </el-form-item>
                </el-col>
                <el-col :span="8">
                    <el-form-item label="用户名">
                        <el-input style="width:240px;" placeholder="请输入用户名" v-model="queryParams.name"></el-input>
                    </el-form-item>
                </el-col>
                <el-col :span="8">
                    <el-form-item label="用户状态">
                        <el-select placeholder="请选择用户状态" v-model="queryParams.status">
                            <el-option label="禁用" value="0"></el-option>
                            <el-option label="启用" value="1"></el-option>
                        </el-select>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row>
                <el-col>
                    <el-button type="primary" @click="queryHandler">查询</el-button>
                    <el-button type="info" @click="resetHandler">重置</el-button>
                    <el-button type="danger" @click="addHandler">添加用户</el-button>
                </el-col>
            </el-row>
        </el-form>
        <!--表格 数据展示-->
        <el-table :data="tableData" stripe style="width: 100%">
            <el-table-column prop="id" label="序号"></el-table-column>
            <el-table-column prop="account" label="账号"></el-table-column>
            <el-table-column prop="name" label="姓名"></el-table-column>
            <el-table-column prop="phone" label="手机号码"></el-table-column>
            <el-table-column prop="idcard" label="身份证"></el-table-column>
            <el-table-column prop="sex" label="性别">
                <template slot-scope="scope">
                    {{ scope.row.sex === '1' ? '男' : '女' }}
                </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
                <template slot-scope="scope">
                    <el-button size="mini" :type="scope.row.status == 1 ? 'success' : 'danger'" plain>
                        {{ scope.row.status == 1 ? "启用" : "禁用" }}
                    </el-button>
                </template>
            </el-table-column>

            <el-table-column label="操作">
                <template slot-scope="scope">
                    <el-button @click="resetPwdHandler(scope.row)" type="text" size="small">重置密码</el-button>
                    <el-button @click="changeStatusHandler(scope.row)" type="text" size="small">{{ scope.row.status == 0
                        ? "启用" : "禁用" }}</el-button>
                    <el-button @click="deleteHandler(scope.row)" type="text" size="small">删除</el-button>
                    <el-button @click="showDialog(scope.row)" type="text" size="small">修改</el-button>
                </template>
            </el-table-column>
        </el-table>
        <!--分页-->
        <!--
        @size-change：每页大小改变会触发的函数
        @current-change：当前页改变会触发的函数
        current-page：当前页
        page-size：每页大小
        page-sizes：可选择的每页大小
        layout：控制分页的结构
        total：总条数
        -->
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :current-page="queryParams.currentPage" :page-sizes="[10, 20, 30, 40]" :page-size="queryParams.pageSize"
            layout="total,sizes,prev, pager, next, jumper" :total="total">
        </el-pagination>

        <!--弹窗-->
        <el-dialog :title="optionType == 'add' ? '添加用户' : '修改用户'" :visible.sync="addDialogVisible" width="500px"
            :close-on-click-modal="false" :close-on-press-escape="false">
            <el-form label-width="80px" :rules="rules" ref="addFormRef" :model="addForm">
                <el-form-item label="账号" prop="account">
                    <el-input v-model="addForm.account" :disabled="optionType === 'edit'"></el-input>
                </el-form-item>

                <el-form-item label="密码" prop="pwd" v-if="optionType === 'edit'">
                    <el-input v-model="addForm.pwd"></el-input>
                </el-form-item>

                <el-form-item label="姓名" prop="name">
                    <el-input v-model="addForm.name"></el-input>
                </el-form-item>

                <el-form-item label="手机" prop="phone">
                    <el-input v-model="addForm.phone"></el-input>
                </el-form-item>

                <el-form-item label="身份证" prop="idcard">
                    <el-input v-model="addForm.idcard"></el-input>
                </el-form-item>

                <el-form-item label="性别" prop="sex">
                    <el-select v-model="addForm.sex" placeholder="请选择性别">
                        <el-option label="女" value="0"></el-option>
                        <el-option label="男" value="1"></el-option>
                    </el-select>
                </el-form-item>

                <el-form-item label="出生日期" prop="birthday">
                    <el-date-picker v-model="addForm.birthday" type="date" placeholder="选择出生日期"
                        value-format="yyyy-MM-dd" format="yyyy-MM-dd" style="width: 100%;">
                    </el-date-picker>
                </el-form-item>

            </el-form>

            <span slot="footer">
                <el-button @click="cancelAdd">取消</el-button>
                <el-button type="primary" @click="submitAddHandler">确定</el-button>
            </span>
        </el-dialog>

    </div>
</template>

<script>
export default {
    data() {
        return {
            // 控制弹窗显示
            addDialogVisible: false,
            optionType: 'add',
            // 添加表单数据
            addForm: {
                account: '',
                name: '',
                phone: '',
                idcard: '',
                sex: '',
                birthday: '',
                pwd: '',
                status: 1
            },
            queryParams: {
                account: null,
                name: null,
                status: null,
                currentPage: 1,
                pageSize: 10,
            },
            total: null,
            tableData: [],
            rules: {
                account: [
                    { required: true, message: '请输入账号', trigger: 'blur' }
                ],
                name: [
                    { required: true, message: '请输入姓名', trigger: 'blur' }
                ],
                phone: [
                    { required: true, message: '请输入手机号', trigger: 'blur' },
                    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
                ],
                idcard: [
                    { required: true, message: '请输入身份证号', trigger: 'blur' },
                    {
                        pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/,
                        message: '身份证格式不正确', trigger: 'blur'
                    }
                ],
                sex: [
                    { required: true, message: '请选择性别', trigger: 'change' }
                ],
                birthday: [
                    { required: true, message: '请选择出生日期', trigger: 'change' }
                ],
                pwd: [
                    {
                        validator: (rule, value, callback) => {
                            // 新增时不校验密码
                            if (this.optionType === 'add') {
                                callback();
                            }
                            // 修改时：填了就校验长度，不填直接通过
                            else {
                                if (!value) {
                                    callback();
                                } else if (value.length < 6) {
                                    callback(new Error('密码长度不能小于6位'));
                                } else {
                                    callback();
                                }
                            }
                        },
                        trigger: 'blur'
                    }
                ]
            }
        }
    },
    methods: {
        cleanParams(obj) {
            const params = { ...obj };
            Object.keys(params).forEach(k => {
                const v = params[k];
                if (v === null || v === undefined || v === '') delete params[k];
            });
            return params;
        },

        initAddForm() {
            this.addForm = {
                id: null,
                account: '',
                name: '',
                phone: '',
                idcard: '',
                sex: '',
                birthday: '',
                pwd: '',
                status: 1
            };
        },

        addUser() {
            const params = this.cleanParams(this.addForm);
            this.$axios.get("/user/addUser", { params })
                .then(res => {
                    if (res.data.code === 1) {
                        this.$message.success("添加成功");
                        this.addDialogVisible = false;
                        this.queryHandler();
                    } else {
                        this.$message.error(res.data.msg);
                    }
                }).catch(err => {
                    console.log("status:", err.response?.status);
                    console.log("data:", err.response?.data);
                });
        },
        updateUser() {
            const params = this.cleanParams(this.addForm);
            this.$axios.get("/user/updateUser", { params })
                .then(res => {
                    if (res.data.code === 1) {
                        this.$message.success("修改成功");
                        this.addDialogVisible = false;
                        this.queryHandler();
                    } else {
                        this.$message.error(res.data.msg);
                    }
                }).catch(err => {
                    console.log("status:", err.response?.status);
                    console.log("data:", err.response?.data);
                });
        },

        showDialog(row) {
            this.optionType = 'edit';
            this.addDialogVisible = true;
            this.addForm = {
                id: row.id,
                account: row.account,
                name: row.name,
                phone: row.phone,
                idcard: row.idcard,
                sex: row.sex,
                birthday: row.birthday,
                pwd: '',
                status: row.status
            }
        },

        cancelAdd() {
            this.addDialogVisible = false;
            this.initAddForm();
            this.$nextTick(() => {
                this.$refs.addFormRef && this.$refs.addFormRef.resetFields();
            });
            this.optionType = 'add';
        },

        //清空
        resetAddForm() {
            this.addForm = {
                account: '',
                name: '',
                phone: '',
                idcard: '',
                sex: '',
                status: 1
            };
        },

        //重置密码
        resetPwdHandler(val) {
            this.$confirm(`此操作将重置id为：[${val.id}]名称为:[${val.name}]用户的密码, 是否继续?`, '温馨提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                //发送请求
                this.$axios.get("/user/resetPassword", { params: { id: val.id, password: '123456' } })
                    .then(res => {
                        if (res.data.code == 1) {
                            this.$message({
                                type: 'success',
                                message: '密码已重置'
                            });
                        } else {
                            this.$message({
                                type: 'error',
                                message: '重置失败！'
                            });
                        }
                    })
            }).catch(() => {
                this.$message({
                    type: 'info',
                    message: '已取消重置'
                });
            });
        },

        //删除
        deleteHandler(val) {
            this.$confirm(`此操作将删除id为：[${val.id}]名称为:[${val.name}]用户, 是否继续?`, '温馨提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                //发送请求
                this.$axios.get("/user/deleteUser", { params: { id: val.id } })
                    .then(res => {
                        console.log(res.data);
                        if (res.data.code == 1) {
                            this.$message({
                                type: 'success',
                                message: '删除成功!'
                            });
                            this.queryHandler()
                        } else {
                            this.$message({
                                type: 'error',
                                message: '删除失败！'
                            });
                        }
                    })
            }).catch(() => {
                this.$message({
                    type: 'info',
                    message: '已取消删除'
                });
            });
        },

        //切换状态
        changeStatusHandler(val) {
            this.$confirm(`此操作将${val.status == 1 ? '禁用' : '启用'}id为：[${val.id}]名称为:[${val.name}]用户, 是否继续?`, '温馨提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                //发送请求
                this.$axios.get("/user/updateStatus", { params: { id: val.id } })
                    .then(res => {
                        console.log(res.data);
                        if (res.data.code == 1) {
                            this.$message({
                                type: 'success',
                                message: '切换成功!'
                            });
                            this.queryHandler()
                        } else {
                            this.$message({
                                type: 'error',
                                message: '切换失败！'
                            });
                        }
                    })
            }).catch(() => {
                this.$message({
                    type: 'info',
                    message: '已取消删除'
                });
            });
        },

        //添加
        addHandler() {
            this.optionType = 'add';
            this.initAddForm();
            this.addDialogVisible = true;
            this.$nextTick(() => {
                this.$refs.addFormRef && this.$refs.addFormRef.resetFields();
            });
        },
        submitAddHandler() {
            this.$refs.addFormRef.validate(valid => {
                if (!valid) {
                    this.$message.error("表单填写有误，请检查");
                    return;
                }
                if (this.optionType === 'add') {
                    this.addUser();
                } else {
                    this.updateUser();
                }
                // this.$axios.get("/user/addUser", {
                //     params: {
                //         account: this.addForm.account,
                //         name: this.addForm.name,
                //         phone: this.addForm.phone,
                //         idcard: this.addForm.idcard,
                //         sex: this.addForm.sex,
                //         birthday: this.addForm.birthday
                //     }
                // }).then(res => {
                //     if (res.data.code === 1) {
                //         this.$message.success("添加成功");
                //         this.addDialogVisible = false;
                //         this.$refs.addFormRef.resetFields();
                //         this.queryHandler();
                //     } else {
                //         this.$message.error(res.data.msg);
                //         this.$refs.addFormRef.resetFields();//失败也清空
                //     }
                // })
            })
        },

        //重置
        resetHandler() {
            this.queryParams = {
                account: null,
                name: null,
                status: null,
                currentPage: 1,
                pageSize: 10,
            }
            this.queryHandler();
        },
        //查询
        queryHandler() {
            console.log(this.queryParams)
            this.$axios.get("/user/queryUserByInfo", { params: this.queryParams })
                .then(res => {
                    console.log(res.data.data.list);
                    //表格数据
                    this.tableData = res.data.data.list
                    //总条数
                    this.total = res.data.data.total
                })
        },
        handleSizeChange(val) {
            this.queryParams.pageSize = val
            this.queryHandler()
        },
        handleCurrentChange(val) {
            //把改变的当前页赋值给data
            this.queryParams.currentPage = val
            //重新调用查询
            this.queryHandler()
        }
    },
    mounted() {
        this.queryHandler()
    }
}
</script>

<style></style>