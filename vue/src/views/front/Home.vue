<template>
  <div class="front-container">
    <!-- 第一行开始 -->
    <div style="display: flex; grid-gap: 13px; margin-bottom: 10px" >
      <div style="flex: 1">
        <el-carousel height="360px">
          <el-carousel-item v-for="item in data.carouselList"  :key="item.id">
            <img @click="router.push('/front/servicesDetail?id=' + item.servicesId)" :src="item.img" alt="" style="width: 100%; height:360px; cursor: pointer">
          </el-carousel-item>
        </el-carousel>
      </div>
      <div class="card" style="width: 260px">
        <div style=" display: flex; align-items: center; padding-bottom: 5px; border-bottom: 1px solid red">
          <img src="@/assets/imgs/love.png" alt="" style="width: 25px">
          <div style="color: #cf0f0f;font-weight: bold; font-size:18px; margin-left: 2px">服务推荐</div>
        </div>
        <div style="padding: 5px 0">
          <div class="top-item" @click="router.push('/front/servicesDetail?id=' + item.id)" style="cursor: pointer; display: flex; grid-gap: 10px; margin-bottom: 10px" v-for="item in data.recommendServices" :key="item.id">
            <img style="width: 90px; height: 90px" :src="item.img" alt="">
            <div>
              <div class="line2" style="margin-bottom: 8px; font-size: 17px">{{ item.name }}</div>
              <div style="color: red; font-size: 17px"><span>￥</span><b>{{ item.price }}</b></div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 第一行结束 -->

    <div class="card" style="padding: 20px">
      <!-- 第二行开始 -->
      <div style=" display: flex; align-items: flex-end; padding-bottom: 5px; border-bottom: 1px solid red; margin-bottom: 10px">
        <div style="flex: 1; display: flex; align-items: center">
          <img src="@/assets/imgs/fuwu.png" alt="" style="width: 25px">
          <div style="color: #cf0f0f;font-weight: bold; font-size:18px; margin-left: 2px">热销服务</div>
        </div>
        <div @click="router.push('/front/services')" style="cursor: pointer; font-size: 13px">查看最多</div>
      </div>
      <div style="margin-bottom: 20px">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.hotServices" :key="item.id">
            <div @click="router.push('/front/servicesDetail?id=' + item.id)" class="item" style="width: 100%;border-radius: 5px; height: 310px">
              <img :src="item.img" alt="" style="width: 100%; height: 220px; border-radius: 5px 5px 0 0">
              <div style="padding: 5px">
                <div class="line1" style="font-size: 16px">{{ item.name }}</div>
                <div>
                  <span style="color: red; font-size: 16px">￥</span> <b style="color: red; font-size: 20px">{{ item.price}}</b>
                  <span style="margin-left: 10px; color: #666">销量: {{ item.saleCount }}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
      <!-- 第二行结束 -->
      <!-- 第三行开始 -->
      <div style=" display: flex; align-items: flex-end; padding-bottom: 5px; border-bottom: 1px solid red; margin-bottom: 10px">
        <div style="flex: 1; display: flex; align-items: center">
          <img src="@/assets/imgs/hot.png" alt="" style="width: 25px">
          <div style="color: #cf0f0f;font-weight: bold; font-size:18px; margin-left: 2px">热销商品</div>
        </div>
        <div @click="router.push('/front/goods')" style="cursor: pointer; font-size: 13px">查看最多</div>
      </div>
      <div style="margin-bottom: 20px">
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.hotGoods" :key="item.id">
            <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="item" style="width: 100%;border-radius: 5px; height: 310px">
              <img :src="item.img" alt="" style="width: 100%; height: 220px; border-radius: 5px 5px 0 0">
              <div style="padding: 5px">
                <div class="line1" style="font-size: 16px">{{ item.name }}</div>
                <div>
                  <span style="color: red; font-size: 16px">￥</span> <b style="color: red; font-size: 20px">{{ item.price}}</b>
                  <span style="margin-left: 10px; color: #666">销量: {{ item.saleCount }}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
      <!-- 第三行结束 -->
      <!-- 第四行开始 -->
      <div style=" display: flex; align-items: flex-end; padding-bottom: 5px; border-bottom: 1px solid red; margin-bottom: 10px">
        <div style="flex: 1; display: flex; align-items: center">
          <img src="@/assets/imgs/shinshop.png" alt="" style="width: 25px">
          <div style="color: #cf0f0f; font-weight: bold; font-size:18px; margin-left: 2px">最新上架</div>
        </div>
        <div @click="router.push('/front/goods')" style="cursor: pointer; font-size: 13px">查看最多</div>
      </div>
      <div>
        <el-row :gutter="20">
          <el-col :span="6" v-for="item in data.newGoods" :key="item.id">
            <div @click="router.push('/front/goodsDetail?id=' + item.id)" class="item" style="width: 100%;border-radius: 5px; height: 320px ">
              <img :src="item.img" alt="" style="width: 100%; height: 220px; border-radius: 5px 5px 0 0">
              <div style="padding: 5px">
                <div class="line1" style="font-size: 16px">{{ item.name }}</div>
                <div>
                  <span style="color: red; font-size: 16px">￥</span> <b style="color: red; font-size: 20px">{{ item.price}}</b>
                  <span style="margin-left: 10px; color: #666">销量: {{ item.saleCount }}件</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
    <!-- 第四行结束 -->

  </div>
</template>

<script setup>
import {reactive} from "vue";
import request from "@/utils/request";
import router from "@/router";

const data = reactive({
  carouselList: [],
  hotServices: [],
  hotGoods: [],
  newGoods: [],
  recommendServices: [],
})


request.get('/carousel/selectAll').then(res => {
  data.carouselList = res.data
})

request.get('/services/selectAll',{
  params: {
    status: '上架'
  }
}).then(res => {
  data.hotServices = res.data.sort((v1,v2) => v2.saleCount - v1.saleCount).splice(0,4)
})
request.get('/goods/selectAll',{
  params: {
    status: '上架'
  }
}).then(res => {
  data.hotGoods = res.data.sort((v1,v2) => v2.saleCount - v1.saleCount).splice(0,4)
})

request.get('/goods/selectAll',{
  params: {
    status: '上架'
  }
}).then(res => {
  data.newGoods = res.data.splice(0,4)
})

request.get('/services/selectAll',{
  params: {
    status: '上架'
  }
}).then(res => {
  data.recommendServices = res.data.filter(v => v.recommend === '是').splice(0,3)
})
</script>

<style>
.item{
  cursor: pointer;
}
.item:hover{
  border: 1px solid red
}
.top-item:hover{
  color: red;
}
</style>