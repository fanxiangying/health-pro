<template>
    <div>
        <div>哟西{{msg}}</div>
        <!-- v-bind单向数据绑定，只能从data流向页面 简写是: -->
        <a :href="url">gogogo</a>

        <!-- v-model双向数据绑定 --><br>
        账号：<input v-model="account" type="text"><br>

        <!-- v-show显示隐藏 --><hr>
        <div v-show="flag">lool my eyes</div>
        <hr>
        <!-- <button v-on:click="testHandler"></button> -->
        <button @click="testHandler">点点点</button>
        
        <hr>
        <ul>
            <li v-for="(item,i) in testData" :key="i">{{ item }}</li>
        </ul>

        <!-- 
        1.插值语法：{{ }} 
        2.指令语法：
         数据绑定：v-bind(data=>页面) v-model(data<=>页面) 
         条件渲染：v-show v-if
         事件绑定：v-on
         数据渲染：v-for
        -->

        
    </div>
</template>

<script>
export default {
    data(){
        return{
            msg:"我是你爹",
            url:"https://www.baidu.com",
            account:null,
            flag:true,
            testData:["java","c","c++","python"]
        }
    },
    methods:{
        testHandler(){
            alert(1)
        }
    }
}
</script>

<style>

</style>