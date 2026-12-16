<template>
    <div class="doctor-check">
        <el-card class="card">
            <div slot="header"><span>接收项目</span></div>
            <el-form :inline="true" size="small">
                <el-form-item label="科室ID">
                    <el-input v-model.number="query.deptId" style="width:120px" placeholder="例如 2"></el-input>
                </el-form-item>
                <el-form-item label="导检单号">
                    <el-input v-model="query.number" style="width:220px" placeholder="DJ202601140001"></el-input>
                </el-form-item>
                <el-form-item label="手机号">
                    <el-input v-model="query.phone" style="width:160px" placeholder="可选"></el-input>
                </el-form-item>
                <el-form-item label="身份证号">
                    <el-input v-model="query.idcard" style="width:180px" placeholder="可选"></el-input>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" @click="doSearch">查询</el-button>
                    <el-button @click="reset">重置</el-button>
                </el-form-item>
            </el-form>
        </el-card>
        <el-card class="card" v-if="order">
            <div slot="header"><span>体检人信息</span></div>
            <el-descriptions :column="2" border size="small" class="desc-box">
                <el-descriptions-item label="订单号">
                    {{ order.orderNo }}
                </el-descriptions-item>
                <el-descriptions-item label="姓名">
                    {{ order.user?.name }}
                </el-descriptions-item>
                <el-descriptions-item label="手机号">
                    {{ order.user?.phone }}
                </el-descriptions-item>
                <el-descriptions-item label="身份证">
                    {{ order.user?.idcard }}
                </el-descriptions-item>
            </el-descriptions>
            <el-divider content-position="left">
                📋 本科室待检项目
            </el-divider>
            <!-- 二、待检项目 -->
            <el-table :data="order.projects" border stripe size="small" style="width:100%">
                <el-table-column type="index" label="#" width="50" align="center" />
                <el-table-column prop="projectName" label="项目名称" min-width="160" />
                <el-table-column label="包含细项" min-width="360">
                    <template slot-scope="scope">
                        <div v-if="scope.row.items && scope.row.items.length">
                            <el-tag v-for="it in scope.row.items" :key="it.id" size="mini"
                                :type="it.resumed ? 'info' : 'success'" :closable="!it.resumed"
                                @click="openResumeDialog(it, scope.row)">
                                {{ it.name }}
                                <i v-if="it.resumed" class="el-icon-check" style="margin-left:4px"></i>
                            </el-tag>
                        </div>
                        <span v-else style="color:#999">无</span>
                    </template>
                </el-table-column>
                <el-table-column label="价格" width="120" align="right">
                    <template slot-scope="scope">
                        ¥ {{ scope.row.price }}
                    </template>
                </el-table-column>
            </el-table>
            <el-dialog title="录入小结" :visible.sync="dialogVisible" width="500px">
                <el-form :model="resumeForm" label-width="80px">
                    <el-form-item label="项目名称">
                        <span>{{ resumeForm.projectName }}</span>
                    </el-form-item>
                    <el-form-item label="细项名称">
                        <span>{{ resumeForm.itemName }}</span>
                    </el-form-item>
                    <el-form-item label="小结内容">
                        <el-input type="textarea" v-model="resumeForm.resume" rows="4" placeholder="请输入体检小结" />
                    </el-form-item>
                </el-form>
                <div slot="footer" class="dialog-footer">
                    <el-button @click="dialogVisible = false">取消</el-button>
                    <el-button type="primary" @click="submitResume">保存</el-button>
                </div>
            </el-dialog>
        </el-card>
    </div>
</template>

<script>
export default {
    name: "DoctorCheck",
    data() {
        return {
            query: {
                deptId: 2,
                number: "",
                phone: "",
                idcard: ""
            },
            order: null,
            dialogVisible: false,
            resumeForm: {
                orderId: null,
                projectId: null,
                itemId: null,
                itemName: '',
                projectName: '',
                adminId: 2, // 可从登录用户中取，先写死也行
                resume: ''
            }
        };
    },
    methods: {
        openResumeDialog(item, project) {
            this.resumeForm = {
                orderId: this.order.id,
                projectId: project.projectId,
                itemId: item.id,
                itemName: item.name,
                projectName: project.projectName,
                resume: '',
                adminId: 2 // 当前登录医生ID
            };
            this.dialogVisible = true;
        },
        submitResume() {
            this.$axios.post("/doctor/check/item/save", this.resumeForm).then(res => {
                if (res.data.code === 1) {
                    this.$message.success("录入成功");
                    this.dialogVisible = false;
                } else {
                    this.$message.error(res.data.msg || "录入失败");
                }
            }).catch(err => {
                console.error(err);
                this.$message.error("录入失败，请看后端控制台");
            });
            this.doSearch();
        },
        reset() {
            this.query.number = "";
            this.query.phone = "";
            this.query.idcard = "";
            this.order = null;
        },
        doSearch() {
            if (!this.query.deptId) {
                this.$message.error("deptId 不能为空");
                return;
            }
            if (!this.query.number && !this.query.phone && !this.query.idcard) {
                this.$message.error("number/phone/idcard 至少填一个");
                return;
            }

            this.$axios.get("/doctor/check/search", { params: this.query }).then(res => {
                console.log("raw res =", res.data);
                console.log("order =", res.data.data);
                console.log("projects =", res.data.data && res.data.data.projects);
                if (res.data.code === 1) {
                    this.order = res.data.data;
                    console.log("doctor search resp =", this.order);
                } else {
                    this.$message.error(res.data.msg || "查询失败");
                }
            }).catch(err => {
                console.error(err);
                this.$message.error("查询失败，请看后端控制台");
            });
        }
    }
};
</script>

<style scoped>
.doctor-check {
    padding: 20px;
}

.card {
    margin-bottom: 20px;
}

.card-header {
    font-weight: 600;
    font-size: 20px;
}

.section-title {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    margin-bottom: 10px;
}

.desc-box {
    margin-bottom: 10px;
}
</style>
