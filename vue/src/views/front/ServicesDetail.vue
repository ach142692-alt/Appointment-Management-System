<template>
  <div class="front-container" style="width: 50%">
    <div class="card" style="padding: 20px; display: flex; grid-gap: 20px; margin-bottom: 10px">
      <img :src="data.services.img" alt="" style="width: 300px; height: 300px">
      <div style="flex: 1">
        <div style="display: flex; align-items: flex-start; grid-gap: 20px; margin-bottom: 10px">
          <div style="font-size: 22px; font-weight: bold; line-height: 25px; flex: 1">
            <el-tag style="margin-right: 5px; float: left; background-color: red; color: white" type="danger" v-if="data.services.recommend === '是'">推荐</el-tag>
            {{ data.services.name }}
          </div>
          <div style="width: 60px; cursor: pointer; color: #666" @click="addCollect" v-if="!data.userCollect?.id" >
            <el-icon style="position: relative; top: 3px" size="18"><Star /></el-icon>收藏
          </div>
          <div style="width: 100px; cursor: pointer; color: orange" @click="removeCollect" v-if="data.userCollect?.id">
            <el-icon style="position: relative; top: 3px" size="18"><StarFilled /></el-icon>取消收藏
          </div>
        </div>
        <div style="margin-bottom: 20px">
          <span style="color: red; font-size: 18px">￥</span><b style="color: red; font-size: 30px">{{ data.services.price }}</b>
          <span style="color: #666; margin-left: 20px">累计销量 {{ data.services.saleCount }}</span>
        </div>
        <div style="margin-bottom: 20px; padding: 10px; border-radius: 5px; background-color: #e8e4e4; line-height: 25px; text-align: justify">{{ data.services.description }}</div>
        <div>
          <el-input-number style="width: 150px; height: 40px" :min="1" v-model="data.num"></el-input-number>
          <el-button @click="addCart" style="height: 40px; margin-left: 5px" type="danger">加入购物车</el-button>
          <el-button @click="handleAddOrder" style="height: 40px; margin-left: 5px" type="danger">立即下单</el-button>
        </div>
        <div style="margin-top: 10px; color: #666">养宜宠物店提供服务，发票与售后服务请放心购买！</div>
      </div>
    </div>

    <div class="card" style="padding: 20px; margin-bottom: 50px">
      <div style="font-size: 20px; padding-bottom: 10px; border-bottom: 1px solid #ddd">
        <span @click="changeTab('服务详情')" style="cursor: pointer" :class="{'current-active': data.current === '服务详情' }">服务详情</span>
        <span @click="changeTab('服务评价')" :class="{'current-active': data.current === '服务评价' }" style="cursor: pointer; margin-left: 20px">服务评价</span>
      </div>
      <div v-if="data.current === '服务详情'" style="padding: 10px" v-html="data.services.content"></div>
      <div v-if="data.current === '服务评价'" style="min-height: 700px">
        <div v-if="data.commentList.length === 0" style="padding: 50px; text-align: center; color: #666">暂无评价...</div>
        <div v-if="data.commentList.length > 0" style="padding: 20px;">
          <!-- 服务评论列表 -->
          <div v-for="(item, index) in data.commentList" :key="item.id" style="display: flex; grid-gap: 10px; padding: 10px 0;
          border-bottom: 1px solid #ddd" :style="{ 'borderWidth': index === data.commentList.length - 1 ? 0 : '1px' }">
            <img :src="item.userAvatar" alt="" style="width: 70px; height: 70px; border-radius: 50%">
            <div style="flex: 1">
              <div>
                <span>{{ item.userName }}</span>
                <span style="color: #666; margin-left: 10px; font-size: 13px">{{ item.time }}</span>
              </div>
              <div style="margin-bottom: 5px"><el-rate v-model="item.score" show-score allow-half disabled></el-rate></div>
              <div>{{ item.content }}</div>
            </div>
          </div>

          <!-- 分页 -->
          <div style="margin-top: 20px; text-align: right;">
            <el-pagination @current-change="loadComment"  layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
          </div>
        </div>
      </div>
    </div>

    <!-- 服务下单弹窗 -->
    <el-dialog title="下单信息" width="40%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="100px" style="padding-right: 30px">
        <el-form-item label="服务类型" prop="deliverType">
          <el-radio-group v-model="data.form.deliverType">
            <el-radio-button value="到店服务" label="到店服务"></el-radio-button>
            <el-radio-button value="上门服务" label="上门服务"></el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="服务地址" prop="address" v-if="data.form.deliverType === '上门服务'">
          <el-input v-model="data.form.address" type="textarea" :rows="3" placeholder="请输入服务地址"></el-input>
        </el-form-item>

        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="data.form.contactName" placeholder="请输入联系人姓名"></el-input>
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="data.form.contactPhone" placeholder="请输入联系电话"></el-input>
        </el-form-item>
        <el-form-item label="宠物信息" prop="pet">
          <el-input v-model="data.form.pet" placeholder="如：豆豆-猫"></el-input>
        </el-form-item>
        <el-form-item label="预约日期" prop="appointmentDate">
          <el-date-picker
              v-model="data.form.appointmentDate"
              type="datetime"
              placeholder="选择预约时间"
              value-format="YYYY-MM-DD HH:mm"
              style="width: 100%"
          />
        </el-form-item>

      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="addOrder">确 认</el-button>
      </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import router from "@/router";
import request from "@/utils/request";
import { ElMessage } from "element-plus";
import { Star, StarFilled } from '@element-plus/icons-vue'

const formRef = ref()
const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  id: router.currentRoute.value.query.id,
  services: {},
  num: 1,
  current: '服务详情',
  commentList: [],
  pageNum: 1,
  pageSize: 5,
  total: 0,
  userCollect: {},
  form: {},
  formVisible: false,
  rules: {
    deliverType: [
      { required: true, message: '请选择服务类型', trigger: 'change' }
    ],
    address: [
      { required: true, message: '请输入服务地址', trigger: 'blur' }
    ],
    contactName: [
      { required: true, message: '请输入联系人', trigger: 'blur' }
    ],
    contactPhone: [
      { required: true, message: '请输入联系电话', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }
    ],
    pet: [
      { required: true, message: '请输入宠物信息', trigger: 'blur' }
    ],
    appointmentDate: [
      { required: true, message: '请选择预约日期', trigger: 'change' }
    ]
  }
})

// 加载服务评论
const loadComment = () => {
  request.get('/commentser/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      servicesId: data.id,
    }
  }).then(res => {
    data.commentList = res.data?.list
    data.total = res.data?.total
  })
}
loadComment()

// 打开下单弹窗
const handleAddOrder = () => {
  data.form = {
    deliverType: '到店服务',
    address: '',
    contactName: '',
    contactPhone: '',
    pet: '',
    appointmentDate: ''
  }
  data.formVisible = true
}

// 提交服务订单
const addOrder = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.userId = data.user.id
      data.form.cartList = [{ servicesId: data.id, num: data.num }]
      request.post('/orderser/add', data.form).then(res => {
        if (res.code === '200') {
          ElMessage.success('预约成功')
          load()
          data.formVisible = false
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}

// 加入购物车
const addCart = () => {
  request.post('/cart/add', {
    servicesId: data.id,
    num: data.num,
    userId: data.user.id
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('加入购物车成功')
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 加载收藏状态
const loadCollect = () => {
  request.get('/collectser/selectAll', {
    params: {
      servicesId: data.id,
      userId: data.user.id
    }
  }).then(res => {
    if (res.data?.length > 0) {
      data.userCollect = res.data[0]
    } else {
      data.userCollect = {}
    }
  })
}
loadCollect()

// 取消收藏
const removeCollect = () => {
  request.delete('/collectser/delete/' + data.userCollect.id).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadCollect()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 添加收藏
const addCollect = () => {
  request.post('/collectser/add', {
    servicesId: data.id,
    userId: data.user.id
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      loadCollect()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const changeTab = (tabName) => {
  data.current = tabName
}

const load = () => {
  request.get('/services/selectById/' + data.id).then(res => {
    data.services = res.data
  })
}
load()
</script>

<style>
.current-active {
  color: red;
  border-bottom: 2px solid red;
  padding-bottom: 10px
}
</style>