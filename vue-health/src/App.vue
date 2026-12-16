<template>
  <div id="app">
    <!-- <test-component></test-component> -->
     <router-view></router-view>

     <!-- <router-link to="/login">去登录</router-link><br>
     <router-link to="/enroll">去注册</router-link><br>
     <button @click="toMainHandler">跳转到主页面</button> -->
  </div>
</template>


<script>
import TestComponent from './components/TestComponent.vue';
import AgePieChart from './components/AgePieChart.vue';
export default {
  name: 'App',
  components:{
    TestComponent,
    AgePieChart
  },
  methods:{
    toMainHandler(){
      this.$router.push('/main')
    }
  }
}
</script>

<style>
*{
  margin: 0;
  padding: 0;
}
</style>
