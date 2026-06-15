<template>
  <div class="front-container">
    <!-- 外层左右布局 -->
    <div style="display: flex; gap: 20px;">

      <!-- 服务收藏 -->
      <div style="flex: 1;">
        <div style="font-size: 20px; font-weight: bold; margin-bottom: 20px">
          我收藏的服务（{{ servicesTotal }}）
        </div>
        <el-row :gutter="20">
          <el-col :span="12" v-for="item in servicesList" :key="item.id">
            <div @click="router.push('/front/servicesDetail?id=' + item.servicesId)" class="card"
                 style="cursor: pointer; width: 100%; padding: 0; border-radius: 5px; margin-bottom: 20px">
              <img :src="item.servicesImg" alt="" style="width: 100%; height: 230px; border-radius: 5px 5px 0 0">
              <div style="padding: 5px">
                <div class="line1" style="font-size: 18px; margin-bottom: 10px">{{ item.servicesName }}</div>
                <div style="display: flex; align-items: center">
                  <div style="flex: 1; color: red">￥<b style="font-size: 20px">{{ item.servicesPrice }}</b></div>
                  <el-button type="danger" @click.stop="cancelServices(item.id)">取消收藏</el-button>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>

        <div v-if="servicesTotal > 0">
          <el-pagination
              style="background-color: white; width: fit-content; padding: 5px 10px; border-radius: 5px"
              @current-change="loadServices"
              layout="total, prev, pager, next"
              v-model:page-size="pageSize"
              v-model:current-page="servicesPage"
              :total="servicesTotal"/>
        </div>
      </div>

      <!-- 商品收藏 -->
      <div style="flex: 1;">
        <div style="font-size: 20px; font-weight: bold; margin-bottom: 20px">
          我收藏的商品（{{ goodsTotal }}）
        </div>
        <el-row :gutter="20">
          <el-col :span="12" v-for="item in goodsList" :key="item.id">
            <div @click="router.push('/front/goodsDetail?id=' + item.goodsId)" class="card"
                 style="cursor: pointer; width: 100%; padding: 0; border-radius: 5px; margin-bottom: 20px">
              <img :src="item.goodsImg" alt="" style="width: 100%; height: 230px; border-radius: 5px 5px 0 0">
              <div style="padding: 5px">
                <div class="line1" style="font-size: 18px; margin-bottom: 10px">{{ item.goodsName }}</div>
                <div style="display: flex; align-items: center">
                  <div style="flex: 1; color: red">￥<b style="font-size: 20px">{{ item.goodsPrice }}</b></div>
                  <el-button type="danger" @click.stop="cancelGoods(item.id)">取消收藏</el-button>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>

        <div v-if="goodsTotal > 0">
          <el-pagination
              style="background-color: white; width: fit-content; padding: 5px 10px; border-radius: 5px"
              @current-change="loadGoods"
              layout="total, prev, pager, next"
              v-model:page-size="pageSize"
              v-model:current-page="goodsPage"
              :total="goodsTotal"/>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import request from "@/utils/request";
import router from "@/router";
import { ElMessage } from "element-plus";

const user = JSON.parse(localStorage.getItem('system-user') || '{}')
const pageSize = ref(4)

// 商品收藏
const goodsPage = ref(1)
const goodsTotal = ref(0)
const goodsList = ref([])

const loadGoods = () => {
  request.get('/collect/selectPage', {
    params: {
      pageNum: goodsPage.value,
      pageSize: pageSize.value,
      userId: user.id
    }
  }).then(res => {
    goodsList.value = res.data?.list
    goodsTotal.value = res.data?.total
  })
}

const cancelGoods = (collectId) => {
  request.delete('/collect/delete/' + collectId).then(res => {
    if (res.code === '200') {
      ElMessage.success('取消收藏成功')
      loadGoods()
    }
  })
}

//服务收藏
const servicesPage = ref(1)
const servicesTotal = ref(0)
const servicesList = ref([])

const loadServices = () => {
  request.get('/collectser/selectPage', {
    params: {
      pageNum: servicesPage.value,
      pageSize: pageSize.value,
      userId: user.id
    }
  }).then(res => {
    servicesList.value = res.data?.list
    servicesTotal.value = res.data?.total
  })
}

const cancelServices = (collectId) => {
  request.delete('/collectser/delete/' + collectId).then(res => {
    if (res.code === '200') {
      ElMessage.success('取消收藏成功')
      loadServices()
    }
  })
}

// 初始化加载
loadGoods()
loadServices()
</script>