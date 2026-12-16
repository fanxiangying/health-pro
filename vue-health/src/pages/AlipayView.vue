<template>
    <div>
        <h1>支付宝沙箱支付</h1> <br> <br>
        <div>
            <el-input style="width: 300px;" placeholder="请输入要支付的金额" v-model="pay.totalAmount" disabled>
                <template slot="prepend">支付金额</template>
            </el-input>
        </div>
        <div>
            <el-input style="width: 300px;" placeholder="请输入支付主题" v-model="pay.subject">
                <template slot="prepend">订单号</template>
            </el-input>
        </div>
        <el-button type="primary" @click="payHandler">点击支付</el-button>
        <div v-html="alipayForm"></div>
    </div>
</template>

<script>
export default {
    data() {
        return {
            pay: {
                orderNo: '',
                totalAmount: 0,//总金额
                subject: '',//主题，我把订单号写入这个位置
                returnUrl: ''//回调地址 , 当前的地址
            },
            // 调用成功支付表的回调表单
            alipayForm: null
        }
    },
    methods: {
        //支付的接口
        payHandler() {
            this.$axios.post("/alipay/pay", this.pay).then(res => {
                // 用户跳转到支付宝支付页面或显示支付二维码
                console.log(res.data);
                if (res.data.code == 1) {
                    console.log(res);
                    //创建一个窗口提交支付表单
                    const newWin = window.open("", "_blank");
                    newWin.document.write(res.data.data);
                    newWin.document.close();
                }
            })
        }
    },
    created() {
        const { orderNo, amount } = this.$route.query;
        console.log('接收到的参数:', orderNo, amount);
        if (orderNo && amount) {
            this.pay.orderNo = orderNo;
            this.pay.totalAmount = amount; // 对应页面上的 v-model="pay.totalAmount"
            this.pay.subject = orderNo; // 订单号
        }
        this.pay.returnUrl = "http://localhost:8081/alipay/return";
    }
}
</script>

<style></style>