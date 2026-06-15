<template>
  <div>
    <!-- 第一行：总销售额 + 今日总销售额 + 注册用户 -->
    <div style="display: flex; grid-gap: 10px; margin-bottom: 10px">
      <div class="card" style="padding: 20px; flex: 1; display: flex">
        <div style="flex: 1; font-size: 20px;">总销售额</div>
        <div style="flex: 1; font-size: 20px; font-weight: bold; color: red">￥{{ data.count.total }}</div>
      </div>
      <div class="card" style="padding: 20px; flex: 1; display: flex">
        <div style="flex: 1; font-size: 20px;">今日总销售额</div>
        <div style="flex: 1; font-size: 20px; font-weight: bold; color: #ff8200">￥{{ data.count.todayTotal }}</div>
      </div>
      <div class="card" style="padding: 20px; flex: 1; display: flex">
        <div style="flex: 1; font-size: 20px;">注册用户</div>
        <div style="flex: 1; font-size: 20px; font-weight: bold; color: #9b3cfd">{{ data.count.user }}</div>
      </div>
    </div>

    <!-- 总览图表：总额趋势 + 商品/服务占比饼图 -->
    <div style="display: flex; grid-gap: 10px; margin-bottom: 10px">
      <div id="totalLine" style="flex: 1; padding: 20px; height: 400px" class="card"></div>
      <div id="totalPie" style="flex: 1; padding: 20px; height: 400px" class="card"></div>
    </div>

    <!-- 第二行：商品统计 -->
    <div style="display: flex; grid-gap: 10px; margin-bottom: 10px">
      <div class="card" style="padding: 20px; flex: 1; display: flex">
        <div style="flex: 1; font-size: 20px;">商品总额</div>
        <div style="flex: 1; font-size: 20px; font-weight: bold; color: #00b0ef">￥{{ data.count.goodsTotal }}</div>
      </div>
      <div class="card" style="padding: 20px; flex: 1; display: flex">
        <div style="flex: 1; font-size: 20px;">今日商品销售额</div>
        <div style="flex: 1; font-size: 20px; font-weight: bold; color: #00b0ef">￥{{ data.count.goodsToday }}</div>
      </div>
      <div class="card" style="padding: 20px; flex: 1; display: flex">
        <div style="flex: 1; font-size: 20px;">商品总数</div>
        <div style="flex: 1; font-size: 20px; font-weight: bold; color: #00b0ef">{{ data.count.goods }}</div>
      </div>
    </div>

    <!-- 商品图表：近一周趋势 + 分类饼图 -->
    <div style="display: flex; grid-gap: 10px; margin-bottom: 10px">
      <div id="goodsLine" style="flex: 1; padding: 20px; height: 400px" class="card"></div>
      <div id="goodsPie" style="flex: 1; padding: 20px; height: 400px" class="card"></div>
    </div>

    <!-- 第三行：服务统计 -->
    <div style="display: flex; grid-gap: 10px; margin-bottom: 10px">
      <div class="card" style="padding: 20px; flex: 1; display: flex">
        <div style="flex: 1; font-size: 20px;">服务总额</div>
        <div style="flex: 1; font-size: 20px; font-weight: bold; color: #14c26f">￥{{ data.count.serviceTotal }}</div>
      </div>
      <div class="card" style="padding: 20px; flex: 1; display: flex">
        <div style="flex: 1; font-size: 20px;">今日服务销售额</div>
        <div style="flex: 1; font-size: 20px; font-weight: bold; color: #14c26f">￥{{ data.count.serviceToday }}</div>
      </div>
      <div class="card" style="padding: 20px; flex: 1; display: flex">
        <div style="flex: 1; font-size: 20px;">服务总数</div>
        <div style="flex: 1; font-size: 20px; font-weight: bold; color: #14c26f">{{ data.count.services }}</div>
      </div>
    </div>

    <!-- 服务图表：近一周趋势 + 服务分类饼图 -->
    <div style="display: flex; grid-gap: 10px">
      <div id="serviceLine" style="flex: 1; padding: 20px; height: 400px" class="card"></div>
      <div id="servicePie" style="flex: 1; padding: 20px; height: 400px" class="card"></div>
    </div>

  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request";
import * as echarts from 'echarts'

const data = reactive({
  count: {}
})

// 总销售趋势（商品+服务）
const totalLineOption = {
  title: { text: '近一周总销售趋势', left: 'center' },
  tooltip: { trigger: 'axis' },
  legend: { data: ['总销售额'], top: '5%' },
  xAxis: { name: '日期', type: 'category', data: [] },
  yAxis: { name: '销售额', type: 'value' },
  series: [{
    data: [], type: 'line', smooth: true,
    areaStyle: { color: 'rgb(185,190,255)', opacity: 0.6 }
  }]
}

// 总占比饼图：商品总额 vs 服务总额
const totalPieOption = {
  title: { text: '商品/服务总额占比', left: 'center' },
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie', radius: '50%', center: ['50%', '60%'],
    data: [],
    label: { formatter: '{b}: {d}%' }
  }]
}

// 商品销售趋势
const goodsLineOption = {
  title: { text: '近一周商品销售趋势', left: 'center' },
  tooltip: { trigger: 'axis' },
  xAxis: { name: '日期', type: 'category', data: [] },
  yAxis: { name: '销售额', type: 'value' },
  series: [{
    data: [], type: 'line', smooth: true,
    areaStyle: { color: 'rgb(135,200,255)', opacity: 0.6 }
  }]
}

// 商品分类饼图
const goodsPieOption = {
  title: { text: '分类商品销售额统计', left: 'center' },
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie', radius: '50%', center: ['50%', '60%'],
    data: [], label: { formatter: '{b} ({d}%)' }
  }]
}

// 服务销售趋势
const serviceLineOption = {
  title: { text: '近一周服务销售趋势', left: 'center' },
  tooltip: { trigger: 'axis' },
  xAxis: { name: '日期', type: 'category', data: [] },
  yAxis: { name: '销售额', type: 'value' },
  series: [{
    data: [], type: 'line', smooth: true,
    areaStyle: { color: 'rgb(144,238,144)', opacity: 0.6 }
  }]
}

// 服务分类饼图
const servicePieOption = {
  title: { text: '分类服务销售额统计', left: 'center' },
  tooltip: { trigger: 'item' },
  series: [{
    type: 'pie', radius: '50%', center: ['50%', '60%'],
    data: [], label: { formatter: '{b} ({d}%)' }
  }]
}

// 加载统计数字
request.get('/count').then(res => {
  data.count = res.data
})

onMounted(() => {
  // 总趋势
  let totalLineChart = echarts.init(document.getElementById('totalLine'))
  request.get('/selectTotalLine').then(res => {
    totalLineOption.xAxis.data = res.data.date
    totalLineOption.series[0].data = res.data.count
    totalLineChart.setOption(totalLineOption)
  })

  // 总占比饼图
  let totalPieChart = echarts.init(document.getElementById('totalPie'))
  request.get('/selectTotalPie').then(res => {
    totalPieOption.series[0].data = res.data
    totalPieChart.setOption(totalPieOption)
  })

  // 商品趋势
  let goodsLineChart = echarts.init(document.getElementById('goodsLine'))
  request.get('/selectLine').then(res => {
    goodsLineOption.xAxis.data = res.data.date
    goodsLineOption.series[0].data = res.data.count
    goodsLineChart.setOption(goodsLineOption)
  })

  // 商品分类饼图
  let goodsPieChart = echarts.init(document.getElementById('goodsPie'))
  request.get('/selectPie').then(res => {
    goodsPieOption.series[0].data = res.data
    goodsPieChart.setOption(goodsPieOption)
  })

  // 服务趋势
  let serviceLineChart = echarts.init(document.getElementById('serviceLine'))
  request.get('/selectServiceLine').then(res => {
    serviceLineOption.xAxis.data = res.data.date
    serviceLineOption.series[0].data = res.data.count
    serviceLineChart.setOption(serviceLineOption)
  })

  // 服务分类饼图
  let servicePieChart = echarts.init(document.getElementById('servicePie'))
  request.get('/selectServicePie').then(res => {
    servicePieOption.series[0].data = res.data
    servicePieChart.setOption(servicePieOption)
  })
})
</script>