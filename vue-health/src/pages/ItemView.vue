<template>
    <div>
        <el-form>
            <el-row>
                <el-col :span="8">
                    <el-form-item label="细项名称">
                        <el-input style="width:240px;" placeholder="请输入细项名称" v-model="queryParams.name"></el-input>
                    </el-form-item>
                </el-col>
            </el-row>
            <el-row>
                <el-col>
                    <el-button type="primary" @click="queryHandler">查询</el-button>
                    <el-button type="info" @click="resetHandler">重置</el-button>
                    <el-button type="primary" @click="addHandler">添加细项</el-button>
                </el-col>
            </el-row>
        </el-form>

        <!--表格数据-->
        <el-table :data="tableData" stripe style="width: 100%">
            <el-table-column prop="id" label="序号"></el-table-column>
            <el-table-column prop="name" label="细项名称"></el-table-column>
            <el-table-column prop="deptName" label="所属科室"></el-table-column>
            <el-table-column prop="maxVal" label="最大值"></el-table-column>
            <el-table-column prop="minVal" label="最小值"></el-table-column>
            <el-table-column prop="unit" label="单位"></el-table-column>
            <el-table-column prop="status" label="状态">
                <template slot-scope="scope">
                    <el-button size="mini" :type="scope.row.status == 1 ? 'success' : 'danger'" plain>
                        {{ scope.row.status == 1 ? "启用" : "禁用" }}
                    </el-button>
                </template>
            </el-table-column>

            <el-table-column label="操作">
                <template slot-scope="scope">
                    <el-button type="text" size="small" @click="changeStatusHandler(scope.row)">
                        {{ scope.row.status == 0 ? "启用" : "禁用" }}
                    </el-button>
                    <el-button type="text" size="small" @click="deleteHandler(scope.row)">删除</el-button>
                    <el-button type="text" size="small" @click="modifyHandler(scope.row)">修改</el-button>
                </template>
            </el-table-column>
        </el-table>

        <!--分页-->
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :current-page="queryParams.currentPage" :page-sizes="[10, 20, 30, 40]" :page-size="queryParams.pageSize"
            layout="total,sizes,prev, pager, next, jumper" :total="total">
        </el-pagination>

        <!--弹窗-->
        <el-dialog :title="optionType === 'add' ? '添加细项' : '修改细项'" :visible.sync="DialogVisible">
            <el-form ref="Form" :model="form">
                <el-form-item label="细项名称" prop="name" :label-width="formLabelWidth">
                    <el-input v-model="form.name" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item label="最小值" prop="minVal" :label-width="formLabelWidth">
                    <el-input v-model="form.minVal" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item label="最大值" prop="maxVal" :label-width="formLabelWidth">
                    <el-input v-model="form.maxVal" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item label="单位" prop="unit" :label-width="formLabelWidth">
                    <el-input v-model="form.unit" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item label="所属科室" :label-width="formLabelWidth" v-if="optionType === 'add'">
                    <el-select v-model="form.deptId" placeholder="请选择科室">
                        <el-option v-for="dept in deptList" :key="dept.id" :label="dept.name" :value="dept.id">
                        </el-option>
                    </el-select>
                </el-form-item>

                <el-form-item label="是否启用" :label-width="formLabelWidth" v-if="optionType !== 'edit'">
                    <el-radio v-model="form.status" label="1">启用</el-radio>
                    <el-radio v-model="form.status" label="0">禁用</el-radio>
                </el-form-item>
            </el-form>
            <span slot="footer">
                <el-button @click="cancel">取消</el-button>
                <el-button type="primary" @click="submitHandler" native-type="button">确定</el-button>
            </span>
        </el-dialog>
    </div>
</template>
<script>
export default {
    data() {
        return {
            DialogVisible: false,
            optionType: 'add',
            deptList: [],
            form: {
                name: '',
                maxVal: '',
                minVal: '',
                unit: '',
                status: '1'
            },
            queryParams: {
                name: '',
                deptId: null,
                status: null,
                currentPage: 1,
                pageSize: 10
            },
            total: 0,
            tableData: []
        }
    },
    methods: {
        //查询
        queryHandler() {
            this.$axios.get('/item/query', {
                params: this.queryParams
            }).then(res => {
                this.tableData = res.data.data.list
                this.total = res.data.data.total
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
        //重置
        resetHandler() {
            this.queryParams = {
                name: '',
                status: null,
                deptId: null,
                currentPage: 1,
                pageSize: 10,
            }
            this.queryHandler();
        },
        //添加细项
        addHandler() {
            this.optionType = 'add';
            this.DialogVisible = true;
            this.form = {
                name: '',
                minVal: '',
                maxVal: '',
                unit: '',
                status: '1',
                deptId: null,
                changeItem: []
            };
            this.$nextTick(() => {
                this.$refs.Form && this.$refs.Form.resetFields();
            });
        },
        //状态改变
        changeStatusHandler(row) {
            this.$confirm(
                `此操作将${row.status == 1 ? '禁用' : '启用'}细项【${row.name}】，是否继续？`,
                '提示',
                { type: 'warning' }
            ).then(() => {
                this.$axios.get('/item/updateStatus', {
                    params: {
                        id: row.id,
                        status: row.status == 1 ? 0 : 1
                    }
                }).then(res => {
                    if (res.data.code === 1) {
                        this.$message.success('操作成功')
                        this.queryHandler()
                    }
                })
            })
        },
        //删除
        deleteHandler(row) {
            this.$confirm(`确定删除细项【${row.name}】吗?`, '提示', { type: 'warning' })
                .then(() => {
                    this.$axios.get("/item/delete", { params: { id: row.id } })
                        .then(res => {
                            if (res.data.code === 1) {
                                this.$message.success('删除成功!');
                                this.queryHandler();
                            } else {
                                this.$message.error(res.data.msg);
                            }
                        })
                }).catch(() => { })
        },
        //修改
        modifyHandler(row) {
            this.optionType = 'edit';
            this.DialogVisible = true;
            this.form = {
                id: row.id,
                name: row.name,
                minVal: row.minVal,
                maxVal: row.maxVal,
                unit: row.unit,
                deptId: row.deptId,
                status: String(row.status)
            };
        },
        //弹窗里的科室列表下拉框
        // 新增：获取科室列表
        getDeptList() {
            this.$axios.get('/department/queryAllDept').then(res => {
                this.deptList = res.data.data; // 假设返回的是科室数组
            });
        },
        //弹窗的取消
        initAddForm() {
            this.Form = {
                name: '',
                maxVal: '',
                minVal: '',
                unit: '',
                status: '1'
            };
        },
        cancel() {
            this.DialogVisible = false;
            this.optionType = 'add';
            this.$nextTick(() => {
                this.$refs.Form && this.$refs.Form.resetFields();
            });
            this.optionType = 'add';
        },
        //弹窗的确认
        submitHandler() {
            const url = this.optionType === 'add'
                ? '/item/insert'
                : '/item/update'
            this.$axios.get(url, { params: this.form })
                .then(res => {
                    if (res.data.code === 1) {
                        this.$message.success(
                            this.optionType === 'add' ? '添加成功' : '修改成功'
                        )
                        this.DialogVisible = false
                        this.queryHandler()
                    }
                })
        }

    },
    mounted() {
        //使页面一刷新就出现数据
        this.queryHandler()
        this.getDeptList()
    }
}
</script>