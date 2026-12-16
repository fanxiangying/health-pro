<template>
    <div>
        <!--条件查询-->
        <el-form ref="form" label-width="80px">
            <el-row>
                <el-col :span="4">
                    <el-form-item label="账号">
                        <el-input placeholder="请输入账号" v-model="queryParams.account" class="query-input"></el-input>
                    </el-form-item>
                </el-col>
                <el-col :span="4">
                    <el-form-item label="用户名">
                        <el-input placeholder="请输入用户名" v-model="queryParams.name" class="query-input"></el-input>
                    </el-form-item>
                </el-col>
                <el-col :span="4">
                    <el-form-item label="角色">
                        <el-select placeholder="请选择角色" v-model="queryParams.roleId" style="width: 120px;">
                            <el-option label="收费人员" value="1"></el-option>
                            <el-option label="医生" value="2"></el-option>
                            <el-option label="管理员" value="3"></el-option>
                        </el-select>
                    </el-form-item>
                </el-col>
                <el-col :span="4">
                    <el-form-item label="科室">
                        <el-select placeholder="请选择科室" v-model="queryParams.deptId" style="width: 120px;">
                            <el-option v-for="dept in deptList" :key="dept.id" :label="dept.name" :value="dept.id"></el-option>
                        </el-select>
                    </el-form-item>
                </el-col>
                <el-col :span="4">
                    <el-form-item label="用户状态">
                        <el-select placeholder="请选择用户状态" v-model="queryParams.status" style="width: 120px;">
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
                    <el-button type="danger" @click="openAddDialog">添加管理员</el-button>
                </el-col>
            </el-row>
        </el-form>

        <!--表格 数据展示-->
        <el-table :data="tableData" stripe style="width: 100%">
            <el-table-column prop="id" label="序号"></el-table-column>
            <el-table-column prop="account" label="账号"></el-table-column>
            <el-table-column prop="name" label="姓名"></el-table-column>
            <el-table-column prop="roleName" label="角色"></el-table-column>
            <el-table-column prop="deptName" label="所属科室"></el-table-column>
            <el-table-column prop="status" label="状态">
                <template slot-scope="scope">
                    <el-button size="mini" :type="scope.row.status == 1 ? 'success' : 'danger'" plain>
                        {{ scope.row.status == 1 ? "启用" : "禁用" }}
                    </el-button>
                </template>
            </el-table-column>
            <el-table-column label="操作">
                <template slot-scope="scope">
                    <el-button @click="changeStatusHandler(scope.row)" type="text" size="small">{{ scope.row.status == 0
                        ? "启用" : "禁用" }}</el-button>
                    <el-button @click="deleteHandler(scope.row)" type="text" size="small">删除</el-button>
                    <el-button @click="modifyHandler(scope.row)" type="text" size="small">修改</el-button>
                </template>
            </el-table-column>
        </el-table>

        <!--分页-->
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :current-page="queryParams.currentPage" :page-sizes="[10, 20, 30, 40]" :page-size="queryParams.pageSize"
            layout="total,sizes,prev, pager, next, jumper" :total="total">
        </el-pagination>

        <!--弹窗-->
        <el-dialog :title="optionType == 'add' ? '添加管理员' : '修改管理员'" :visible.sync="DialogVisible" width="500px"
            :close-on-click-modal="false" :close-on-press-escape="false">
            <el-form label-width="80px" :rules="rules" ref="FormRef" :model="Form">
                <el-form-item label="姓名" prop="name">
                    <el-input v-model="Form.name"></el-input>
                </el-form-item>
                <el-form-item label="账号" prop="account">
                    <el-input v-model="Form.account" :disabled="optionType === 'edit'"></el-input>
                </el-form-item>
                <el-form-item label="密码" prop="pwd">
                    <el-input v-model="Form.pwd" type="password"></el-input>
                </el-form-item>
                <el-form-item label="角色" prop="roleId">
                    <el-input v-model="Form.roleId"></el-input>
                </el-form-item>
                <el-form-item label="所属科室" prop="deptName">
                    <el-input v-model="Form.deptId"></el-input>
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
            DialogVisible: false,
            //1.定义查询参数，和后端AdminVO对应 2.输入框加上v-model绑定queryParams.account...
            queryParams: {
                id: '',
                account: '',
                pwd: '',
                name: '',
                roleId: '',
                deptId: '',
                roleName: '',
                deptName: '',
                status: '1',
                currentPage: 1,
                pageSize: 10
            },
            Form: {
                id: '',
                account: '',
                name: '',
                pwd: '',
                roleId: '',
                deptId: '',
                roleName: '',
                deptName: '',
                status: '1',
            },
            rules: {
                account: [{ required: true, message: '请输入账号', trigger: 'blur' }],
                name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
                pwd: [{ required: true, message: '请输入密码', trigger: 'blur' }],
                roleId: [{ required: true, message: '请选择角色', trigger: 'blur' }],
                deptId: [{ required: true, message: '请选择科室', trigger: 'blur' }]
            },
            total: 0,
            tableData: [],
            deptList: [],
            optionType: 'add',
            DialogVisible: false,
        }
    },
    methods: {
        //查询
        queryHandler() {
            this.$axios.get('/admin/queryAdminByInfo', {
                params: this.queryParams
            }).then(res => {
                //表格数据
                this.tableData = res.data.data.list
                //总条数
                this.total = res.data.data.total
            })
        },
        loadDeptList() {
            this.$axios.get('/department/queryAllDept').then(res => {
                if (res.data.code === 1) {
                    this.deptList = res.data.data || [];
                } else {
                    this.$message.error(res.data.msg || '获取科室列表失败');
                }
            }).catch(() => {
                this.$message.error('获取科室列表失败');
            });
        },
        // 重置
        resetHandler() {
            this.queryParams = {
                account: '',
                name: '',
                status: '',
                currentPage: 1,
                pageSize: 10
            };
            this.queryHandler();
        },
        //添加管理员
        openAddDialog() {
            this.optionType = 'add';
            this.initAddForm(); // 清空表单
            this.DialogVisible = true; // 显示弹窗
        },
        addHandler() {
            this.$axios.get("/admin/addAdmin", {
                params: this.Form
            }).then(res => {
                if (res.data.code === 1) {
                    this.$message.success("添加成功");
                    this.DialogVisible = false;
                    this.queryHandler();
                } else {
                    this.$message.error(res.data.msg);
                }
            })
        },
        //分页
        handleSizeChange(val) {
            this.queryParams.pageSize = val
            this.queryHandler()
        },
        handleCurrentChange(val) {
            //把改变的当前页赋值给data
            this.queryParams.currentPage = val
            //重新调用查询
            this.queryHandler()
        },
        //禁用 删除 修改
        //切换状态
        changeStatusHandler(val) {
            this.$confirm(`此操作将${val.status == 1 ? '禁用' : '启用'}姓名为:[${val.name}]管理员, 是否继续?`, '温馨提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                //发送请求
                this.$axios.get("/admin/updateStatus", { params: { id: val.id, status: val.status == 1 ? 0 : 1 } })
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
                    message: '已取消'
                });
            });
        },
        //删除
        deleteHandler(val) {
            this.$confirm(`此操作将删除名称为:[${val.name}]管理员, 是否继续?`, '温馨提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                //发送请求
                this.$axios.get("/admin/deleteAdmin", { params: { id: val.id } })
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
        //修改
        modifyHandler(row) {
            this.optionType = 'edit';
            this.DialogVisible = true;
            this.Form = {
                id: row.id,
                account: row.account,
                name: row.name,
                pwd: '',
                status: row.status,
                roleId: row.roleId,
                deptId: row.deptId
            }
        },
        //初始化表单
        initAddForm() {
            this.Form = {
                id: null,
                account: '',
                name: '',
                pwd: '',
                status: 1
            };
        },
        //取消
        cancelAdd() {
            this.DialogVisible = false;
            this.initAddForm();
            this.$nextTick(() => {
                this.$refs.FormRef && this.$refs.FormRef.resetFields();
            });
            this.optionType = 'add';
        },
        //确定
        submitAddHandler() {
            this.$refs.FormRef.validate(valid => {
                if (!valid) return;
                if (this.optionType === 'add') {
                    this.addHandler(); // 这里你原来的 addHandler 是 get 请求，建议保持一致
                } else {
                    // 修正：增加修改请求逻辑
                    this.$axios.post("/admin/updateAdmin", this.Form).then(res => {
                        if (res.data.code === 1) {
                            this.$message.success("修改成功");
                            this.DialogVisible = false;
                            this.queryHandler();
                        } else {
                            this.$message.error(res.data.msg);
                        }
                    }).catch(err => {
                        this.$message.error("修改失败，请检查网络");
                    });
                }
            })
        }
    },
    mounted() {
        this.queryHandler();
        this.loadDeptList();
    }
}
</script>

<style></style>