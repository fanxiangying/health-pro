<template>
    <div>
        <el-form :inline="true" size="small">
            <el-form-item label="科室名称">
                <el-input placeholder="请输入科室名称" v-model="queryParams.name" clearable></el-input>
            </el-form-item>
            <el-form-item>
                <el-col>
                    <el-button type="primary" @click="queryHandler" style="font-size: 14px;">查询</el-button>
                    <el-button type="info" @click="resetHandler" style="font-size: 14px;">重置</el-button>
                    <el-button type="primary" @click="addHandler" style="font-size: 14px;">添加科室</el-button>
                </el-col>
            </el-form-item>
        </el-form>

        <el-table :data="tableData" stripe style="width: 100%;font-size: 16px;" border size="small">
            <el-table-column prop="id" label="序号" width="80"></el-table-column>
            <el-table-column prop="name" label="科室名称"></el-table-column>
            <el-table-column label="操作" width="180">
                <template slot-scope="scope">
                    <el-button @click="showDialog(scope.row)" type="text" size="small" style="font-size: 14px;"
                        :disabled="scope.row.name.includes('[已删除]')">修改</el-button>
                    <el-button @click="deleteHandler(scope.row)" type="text" size="small" style="font-size: 14px;"
                        :disabled="scope.row.name.includes('[已删除]')">删除</el-button>
                </template>
            </el-table-column>
        </el-table>

        <el-pagination style="margin-top:15px; text-align:right" @size-change="handleSizeChange"
            @current-change="handleCurrentChange" :current-page="queryParams.currentPage" :page-sizes="[10, 20, 50]"
            :page-size="queryParams.pageSize" layout="total, sizes, prev, pager, next, jumper" :total="total">
        </el-pagination>

        <el-dialog :title="optionType === 'add' ? '添加科室' : '修改科室'" :visible.sync="DialogVisible" width="400px">
            <el-form ref="deptForm" :model="form" label-width="80px">
                <el-form-item label="科室名称" prop="name">
                    <el-input v-model="form.name" placeholder="请输入名称" autocomplete="off"></el-input>
                </el-form-item>
            </el-form>
            <span slot="footer">
                <el-button @click="DialogVisible = false">取消</el-button>
                <el-button type="primary" @click="submitHandler">确定</el-button>
            </span>
        </el-dialog>
    </div>
</template>
<script>
export default {
    data() {
        return {
            queryParams: {
                name: '',
                currentPage: 1,
                pageSize: 10,
            },
            total: 0,
            tableData: [],
            DialogVisible: false,
            optionType: 'add',
            form: {
                id: '',
                name: ''
            }
        }
    },
    methods: {
        // 列表查询
        queryHandler() {
            this.$axios.get('/department/list', { params: this.queryParams })
                .then(res => {
                    this.tableData = res.data.data.list;
                    this.total = res.data.data.total;
                });
        },
        resetHandler() {
            this.queryParams = { name: '', currentPage: 1, pageSize: 10 };
            this.queryHandler();
        },
        // 打开添加弹窗
        addHandler() {
            this.optionType = 'add';
            this.form = { id: '', name: '' };
            this.DialogVisible = true;
        },
        // 打开修改弹窗
        showDialog(row) {
            this.optionType = 'edit';
            this.form = { id: row.id, name: row.name };
            this.DialogVisible = true;
        },
        // 提交表单（添加或修改）
        submitHandler() {
            if (!this.form.name.trim()) {
                return this.$message.warning("请输入科室名称");
            }

            // 根据 optionType 决定调用哪个接口
            let url = this.optionType === 'add' ? '/department/add' : '/department/update';
            // 后端接收方式是 @RequestParam，所以使用 params 传参
            this.$axios.get(url, { params: this.form })
                .then(res => {
                    if (res.data.code === 1) {
                        this.$message.success(this.optionType === 'add' ? "添加成功" : "修改成功");
                        this.DialogVisible = false;
                        this.queryHandler();
                    } else {
                        // 这里会显示查重失败的消息，比如“该科室已存在”
                        this.$message.error(res.data.msg);
                    }
                });
        },
        // 删除逻辑（含校验）
        deleteHandler(row) {
            this.$confirm(`确定要删除科室 [${row.name}] 吗？`, '提示', {
                type: 'warning'
            }).then(() => {
                this.$axios.get("/department/deleteDept", { params: { id: row.id } })
                    .then(res => {
                        if (res.data.code === 1) {
                            this.$message.success("删除成功");
                            this.queryHandler();
                        } else {
                            // 关键：后端若判断有医生或项目，会返回 code!=1 和报错信息
                            this.$message({
                                message: res.data.msg || "删除失败，该科室下可能有医生或项目",
                                type: 'error',
                                duration: 5000 // 延长报错显示时间
                            });
                        }
                    });
            }).catch(() => {});
        },
        handleSizeChange(val) {
            this.queryParams.pageSize = val;
            this.queryHandler();
        },
        handleCurrentChange(val) {
            this.queryParams.currentPage = val;
            this.queryHandler();
        }
    },
    mounted() {
        this.queryHandler();
    }
}
</script>