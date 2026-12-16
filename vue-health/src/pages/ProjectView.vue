<template>
    <div>
        <el-form>
            <el-row>
                <el-col :span="8">
                    <el-form-item label="项目名称">
                        <el-input style="width:240px;" placeholder="请输入项目名称" v-model="queryParams.name"></el-input>
                    </el-form-item>
                </el-col>
                <el-col :span="8">
                    <el-form-item label="科室名称">
                        <el-input style="width:240px;" placeholder="请输入科室名称" v-model="queryParams.deptName"></el-input>
                    </el-form-item>
                </el-col>
                <el-col :span="8">
                    <el-form-item label="价格区间">
                        <el-row type="flex" align="middle">
                            <el-col :span="10">
                                <el-input-number v-model="queryParams.minPrice" :min="0" placeholder="最低价"
                                    style="width: 100%;"></el-input-number>
                            </el-col>
                            <el-col :span="2" style="text-align:center;">-</el-col>
                            <el-col :span="10">
                                <el-input-number v-model="queryParams.maxPrice" :min="0" placeholder="最高价"
                                    style="width: 100%;"></el-input-number>
                            </el-col>
                        </el-row>
                    </el-form-item>

                </el-col>
            </el-row>

            <el-row>
                <el-col>
                    <el-button type="primary" @click="queryHandler">查询</el-button>
                    <el-button type="info" @click="resetHandler">重置</el-button>
                    <el-button type="primary" @click="addHandler">添加项目</el-button>
                </el-col>
            </el-row>
        </el-form>

        <!--表格数据-->
        <el-table :data="tableData" stripe style="width: 100%">
            <el-table-column prop="projectId" label="序号"></el-table-column>
            <el-table-column prop="name" label="项目名称"></el-table-column>
            <el-table-column prop="deptId" label="所属科室" :formatter="deptFormatter"></el-table-column>
            <el-table-column prop="price" label="价格"></el-table-column>
            <el-table-column prop="status" label="状态">
                <template slot-scope="scope">
                    <el-button size="mini" :type="scope.row.status == 1 ? 'success' : 'danger'" plain>
                        {{ scope.row.status == 1 ? "启用" : "禁用" }}
                    </el-button>
                </template>
            </el-table-column>

            <el-table-column label="操作">
                <template slot-scope="scope">
                    <el-button @click="changeStatusHandler(scope.row)" type="text" size="small">
                        {{ scope.row.status == 0 ? "启用" : "禁用" }}
                    </el-button>
                    <el-button @click="deleteHandler(scope.row)" type="text" size="small">删除</el-button>
                    <el-button @click="showDialog(scope.row)" type="text" size="small">修改</el-button>
                </template>
            </el-table-column>
        </el-table>

        <!--分页-->
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :current-page="queryParams.currentPage" :page-sizes="[10, 20, 30, 40]" :page-size="queryParams.pageSize"
            layout="total,sizes,prev, pager, next, jumper" :total="total">
        </el-pagination>

        <!--弹窗-->
        <el-dialog :title="optionType === 'add' ? '添加体检项目' : '修改体检项目'" :visible.sync="DialogVisible" width="800px">
            <el-form ref="addForm" :model="form">
                <el-form-item label="项目名称" prop="name" :label-width="formLabelWidth">
                    <el-input v-model="form.name" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item label="项目价格" prop="price" :label-width="formLabelWidth">
                    <el-input v-model="form.price" autocomplete="off"></el-input>
                </el-form-item>
                <el-form-item label="所属科室" :label-width="formLabelWidth">
                    <el-select v-model="form.deptId" placeholder="请选择科室">
                        <el-option v-for="dept in deptList" :key="dept.id" :label="dept.name" :value="dept.id">
                        </el-option>
                    </el-select>
                </el-form-item>

                <!--穿梭框-->
                <el-form-item label="细项" :label-width="formLabelWidth" v-if="optionType !== 'edit'">
                    <el-transfer v-model="form.changeItem" :data="itemData" :titles="titles"></el-transfer>
                </el-form-item>

                <!-- 仅编辑时显示 -->
                <div v-if="optionType === 'edit'" style="margin-top: 10px;">
                    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:10px;">
                        <span>已选细项</span>
                        <el-button type="primary" size="mini" @click="openPickItemDialog">添加细项</el-button>
                    </div>

                    <el-table :data="selectedItems" size="mini" border style="width:100%">
                        <el-table-column prop="id" label="ID" width="80" />
                        <el-table-column prop="name" label="细项名称" />
                        <el-table-column prop="unit" label="单位" width="120" />
                        <el-table-column label="操作" width="100">
                            <template slot-scope="scope">
                                <el-button type="text" size="small"
                                    @click="removeSelectedItem(scope.row)">移除</el-button>
                            </template>
                        </el-table-column>
                    </el-table>
                </div>
                <el-form-item label="是否启用" :label-width="formLabelWidth" v-if="optionType !== 'edit'">
                    <el-radio v-model="form.status" label="1">启用</el-radio>
                    <el-radio v-model="form.status" label="0">禁用</el-radio>
                </el-form-item>
            </el-form>
            <span slot="footer">
                <el-button>取消</el-button>
                <el-button type="primary" @click="submitHandler" native-type="button">确定</el-button>
            </span>
        </el-dialog>

        <!-- 添加细项弹窗 -->
        <el-dialog title="选择细项" :visible.sync="addItemDialogVisible" width="700px" append-to-body>
            <!-- 搜索区 -->
            <el-form inline>
                <el-form-item label="细项名称">
                    <el-input v-model="pickQuery.name" placeholder="请输入细项名称" clearable style="width: 200px;">
                    </el-input>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" size="mini" @click="loadPickItems">查询</el-button>
                </el-form-item>
            </el-form>
            <!-- 可选细项表格 -->
            <el-table :data="pickTableData" size="mini" border style="width:100%; margin-top:10px;">
                <el-table-column prop="id" label="ID" width="80" />
                <el-table-column prop="name" label="细项名称" />
                <el-table-column prop="unit" label="单位" width="120" />
                <el-table-column label="操作" width="100">
                    <template slot-scope="scope">
                        <el-button type="primary" size="mini" @click="addSelectedItem(scope.row)">
                            添加
                        </el-button>
                    </template>
                </el-table-column>
            </el-table>
            <!-- 分页 -->
            <el-pagination small layout="total, prev, pager, next" :current-page="pickPage.currentPage"
                :page-size="pickPage.pageSize" :total="pickTotal"
                @current-change="page => { pickPage.currentPage = page; loadPickItems(); }"
                style="margin-top:10px; text-align:right;">
            </el-pagination>
            <span slot="footer">
                <el-button @click="addItemDialogVisible = false">关闭</el-button>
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
                deptName: '',
                deptId: null,
                minPrice: undefined,
                maxPrice: undefined,
                currentPage: 1,
                pageSize: 10,
            },
            total: 0,
            optionType: 'add',
            DialogVisible: false,
            formLabelWidth: '100px',
            tableData: [],
            itemData: [],
            //科室列表
            deptList: [],
            titles: ['可选细项', '已选细项'],
            selectedItems: [],      // 当前项目已选细项（用于展示）
            addItemDialogVisible: false,
            pickQuery: { name: '' },
            pickTableData: [],      // 可选细项列表
            pickTotal: 0,
            pickPage: { currentPage: 1, pageSize: 10 },
            // 关键：增量更新用
            addItemIds: new Set(),
            removeItemIds: new Set(),
            form: {
                name: '',
                price: '',
                deptId: '',
                status: '1',
                changeItem: []
            }
        }
    },
    methods: {
        //查询
        queryHandler() {
            console.log('查询参数：', this.queryParams);
            this.$axios.get('/project/list', { params: this.queryParams })
                .then(res => {
                    //表格数据
                    this.tableData = res.data.data.list
                    //总条数
                    this.total = res.data.data.total
                })
        },
        //重置
        resetHandler() {
            this.queryParams = {
                name: '',
                deptName: '',
                deptId: null,
                minPrice: undefined,
                maxPrice: undefined,
                currentPage: 1,
                pageSize: 10,
            }
            this.queryHandler();
        },
        //添加项目
        addHandler() {
            this.optionType = 'add';
            this.DialogVisible = true;
            this.form = {
                name: '',
                price: '',
                deptId: '',
                status: '1',
                changeItem: []
            };
            if (this.$refs.addForm) {
                this.$refs.addForm.resetFields();
            }
        },
        async showDialog(row) {
            this.optionType = 'edit';
            this.DialogVisible = true;
            this.addItemIds = new Set();
            this.removeItemIds = new Set();
            // 基础信息回显
            this.form = {
                projectId: row.projectId,
                name: row.name,
                price: row.price,
                deptId: row.deptId,
                status: String(row.status),
            };
            // 细项回显（调用后端）
            const res = await this.$axios.get('/project/itemsByProjectId', {
                params: { projectId: row.projectId }
            });
            if (res.data.code === 1) {
                this.selectedItems = res.data.data || [];
            } else {
                this.selectedItems = [];
                this.$message.error(res.data.msg || '获取项目细项失败');
            }
        },
        removeSelectedItem(item) {
            // 如果是本次新增的，直接撤销新增
            if (this.addItemIds.has(item.id)) {
                this.addItemIds.delete(item.id);
            } else {
                this.removeItemIds.add(item.id);
            }
            this.selectedItems = this.selectedItems.filter(x => x.id !== item.id);
        },
        openPickItemDialog() {
            this.addItemDialogVisible = true;
            // 关键：每次打开都重置，避免显示上一次残留数据
            this.pickQuery = { name: '' };
            this.pickPage.currentPage = 1;
            this.pickTableData = [];
            this.pickTotal = 0;
            this.loadPickItems();
        },
        loadPickItems() {
            this.$axios.get('/item/query', {
                params: {
                    name: this.pickQuery.name,
                    currentPage: this.pickPage.currentPage,
                    pageSize: this.pickPage.pageSize
                }
            }).then(res => {
                console.log('【/item/query 返回】', res.data); // 必加：确认到底返回了什么

                const data = res.data && res.data.data ? res.data.data : {};
                this.pickTableData = data.list ? data.list : [];
                this.pickTotal = data.total ? data.total : 0;
            }).catch(err => {
                console.error('【/item/query 失败】', err);
                this.pickTableData = [];
                this.pickTotal = 0;
            });
        },


        addSelectedItem(item) {
            // 已存在就不添加
            if (this.selectedItems.some(x => x.id === item.id)) return;

            // 如果之前被标记移除，撤销移除
            if (this.removeItemIds.has(item.id)) this.removeItemIds.delete(item.id);

            this.addItemIds.add(item.id);
            this.selectedItems.push(item);
        },
        //切换状态
        changeStatusHandler(val) {
            this.$confirm(`此操作将${val.status == 1 ? '禁用' : '启用'}名称为:[${val.name}]项目, 是否继续?`, '温馨提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                //发送请求
                this.$axios.get("/project/updateStatus", { params: { id: val.projectId, status: val.status == 1 ? 0 : 1 } })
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
            this.$confirm(`此操作将删除名称为:[${val.name}]项目, 是否继续?`, '温馨提示', {
                confirmButtonText: '确定',
                cancelButtonText: '取消',
                type: 'warning'
            }).then(() => {
                //发送请求
                this.$axios.get("/project/deleteProject", { params: { id: val.projectId } })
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
        //取消按钮
        //确认按钮
        submitHandler() {
            console.log(this.form);
            let url = this.optionType === 'add' ? "/project/addProject" : "/project/updateProject";
            const payload = {
                ...this.form,
                addItemIds: Array.from(this.addItemIds),
                removeItemIds: Array.from(this.removeItemIds),
            };
            this.$axios.get(url, {
                params: payload
            })
                .then(res => {
                    if (res.data.code == 1) {
                        this.$message({
                            type: 'success',
                            message: this.optionType === 'add' ? '添加成功' : '修改成功'
                        })
                        //关闭弹窗
                        this.DialogVisible = false
                        //清空数据
                        if (this.$refs.addForm) {
                            this.$refs.addForm.resetFields();
                        }
                        this.form.changeItem = [];
                        this.form.deptId = '';
                        this.queryHandler()
                    } else {
                        this.$message({
                            type: 'error',
                            message: this.optionType === 'add' ? '添加失败' : '修改失败'
                        })
                    }
                })
        },
        //查询所有科室
        loadDeptList() {
            this.$axios.get('/department/queryAllDept')
                .then(res => {
                    this.deptList = res.data.data
                })
        },
        getAllItemList() {
            this.$axios.get('/project/getAllItemList')
                .then(res => {
                    this.itemData = res.data.data.map(item => ({
                        key: item.id,
                        label: item.name
                    }))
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
        //让所属科室从科室id变成科室名称
        deptFormatter(row) {
            const dept = this.deptList.find(d => d.id === row.deptId)
            return dept ? dept.name : ''
        }
    },
    mounted() {
        this.loadDeptList()//加载科室
        this.getAllItemList()
        this.queryHandler();
    }
}
</script>