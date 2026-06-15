<template>
  <div class="front-container">
    <div class="card" style="padding: 20px">
      <div style="margin-bottom: 20px; display: flex; gap: 10px;">
        <el-button
            @click="data.cartType = 'goods'; data.selectedServiceRows = []; calTotal()"
            :type="data.cartType === 'goods' ? 'primary' : 'default'"
        >
          商品购物车
        </el-button>
        <el-button
            @click="data.cartType = 'service'; data.selectedRows = []; calTotal()"
            :type="data.cartType === 'service' ? 'primary' : 'default'"
        >
          服务购物车
        </el-button>
      </div>

      <el-table
          v-if="data.cartType === 'goods'"
          :data="data.goodsCartData"
          stripe
          @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column label="商品图片">
          <template #default="scope">
            <img style="width: 50px; height: 50px; display: block" :src="scope.row.goodsImg" alt="">
          </template>
        </el-table-column>
        <el-table-column label="商品名称" prop="goodsName"></el-table-column>
        <el-table-column label="商品单价">
          <template #default="scope">
            <b style="color: red">￥{{ scope.row.goodsPrice }}</b>
          </template>
        </el-table-column>
        <el-table-column label="商品数量">
          <template #default="scope">
            <el-input-number @change="changeNum(scope.row)" v-model="scope.row.num" :min="1" style="width: 150px"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="100">
          <template #default="scope">
            <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-table
          v-if="data.cartType === 'service'"
          :data="data.serviceCartData"
          stripe
          @selection-change="handleServiceSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column label="服务图片">
          <template #default="scope">
            <img style="width: 50px; height: 50px; display: block" :src="scope.row.servicesImg" alt="">
          </template>
        </el-table-column>
        <el-table-column label="服务名称" prop="servicesName"></el-table-column>
        <el-table-column label="服务单价">
          <template #default="scope">
            <b style="color: red">￥{{ scope.row.servicesPrice }}</b>
          </template>
        </el-table-column>
        <el-table-column label="服务数量">
          <template #default="scope">
            <el-input-number v-model="scope.row.num" :min="1" style="width: 150px" @change="changeServiceNum(scope.row)"></el-input-number>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="100">
          <template #default="scope">
            <el-button type="danger" @click="handleDeleteService(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="text-align: right; margin-top: 20px; font-size: 20px">
        总价格：
        <b style="color: red; display: inline-block; min-width: 60px; text-align: left">{{ data.total }} 元</b>
        <div style="margin-top: 10px">
          <el-button :disabled="data.total === 0" @click="handleAddOrder" type="danger">立即下单</el-button>
        </div>
      </div>
    </div>

    <!-- 商品下单弹窗 -->
    <el-dialog v-if="data.cartType === 'goods'" title="下单信息" width="40%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.goodsRules" label-width="100px" style="padding-right: 30px">
        <el-form-item label="配送类型" prop="deliverType">
          <el-radio-group v-model="data.form.deliverType">
            <el-radio-button value="自提" label="自提"></el-radio-button>
            <el-radio-button value="外送" label="外送"></el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="data.form.contactName" placeholder="请输入联系人姓名"></el-input>
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="data.form.contactPhone" placeholder="请输入联系电话"></el-input>
        </el-form-item>

        <el-form-item label="收货地址" prop="address" v-if="data.form.deliverType === '外送'">
          <el-input v-model="data.form.address" type="textarea" :rows="3" placeholder="请输入外送接收地址"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.formVisible = false">取 消</el-button>
          <el-button type="primary" @click="addOrder">确 认</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-if="data.cartType === 'service'" title="服务预约" width="40%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.serviceRules" label-width="100px" style="padding-right: 30px">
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
import request from "@/utils/request";
import { reactive, ref } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";

const formRef = ref()
const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  total: 0,
  formVisible: false,
  form: {},
  cartType: 'goods',

  // 商品
  goodsCartData: [],
  selectedRows: [],
  goodsRules: {
    deliverType: [
      { required: true, message: '请选择配送类型', trigger: 'change' }
    ],
    contactName: [
      { required: true, message: '请输入联系人', trigger: 'blur' }
    ],
    contactPhone: [
      { required: true, message: '请输入联系电话', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确' }
    ],
    address: [
      { required: true, message: '请输入配送地址', trigger: 'blur' }
    ]
  },

  // 服务
  serviceCartData: [],
  selectedServiceRows: [],
  serviceRules: {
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

// 打开下单弹窗
const handleAddOrder = () => {
  if (data.cartType === 'goods') {
    data.form = {
      deliverType: '自提',
      address: '',
      contactName: '',
      contactPhone: ''
    }
  } else {
    data.form = {
      deliverType: '到店服务',
      address: '',
      contactName: '',
      contactPhone: '',
      pet: '',
      appointmentDate: ''
    }
  }
  data.formVisible = true
}

// 统一下单
const addOrder = () => {
  formRef.value.validate(valid => {
    if (!valid) return

    if (data.cartType === 'goods') {
      if (!data.selectedRows.length) {
        ElMessage.warning('请选择商品')
        return
      }

      const orderData = {
        ...data.form,
        userId: data.user.id,
        cartList: data.selectedRows
      }
      request.post('/orders/add', orderData).then(res => {
        if (res.code === '200') {
          ElMessage.success('商品下单成功')
          data.formVisible = false
          load()
        } else {
          ElMessage.error(res.msg)
        }
      })
    } else {
      if (!data.selectedServiceRows.length) {
        ElMessage.warning('请选择服务')
        return
      }
      const orderData = {
        ...data.form,
        userId: data.user.id,
        cartList: data.selectedServiceRows
      }
      request.post('/orderser/add', orderData).then(res => {
        if (res.code === '200') {
          ElMessage.success('服务预约成功')
          data.formVisible = false
          load()
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}

// 商品选中
const handleSelectionChange = (rows) => {
  data.selectedRows = rows
  data.selectedServiceRows = []
  calTotal()
}

// 服务选中
const handleServiceSelectionChange = (rows) => {
  data.selectedServiceRows = rows
  data.selectedRows = []
  calTotal()
}

// 计算总价
const calTotal = () => {
  data.total = 0
  if (data.cartType === 'goods') {
    data.selectedRows.forEach(item => {
      data.total += Number(item.goodsPrice || 0) * item.num
    })
  } else {
    data.selectedServiceRows.forEach(item => {
      data.total += Number(item.servicesPrice || 0) * item.num
    })
  }
  data.total = data.total > 0 ? data.total.toFixed(2) : 0
}

// 商品数量修改
const changeNum = (row) => {
  calTotal()
  request.put('/cart/update', row).then()
}

// 服务数量修改
const changeServiceNum = (row) => {
  calTotal()
  request.put('/cart/update', row).then()
}

// 加载购物车
const load = () => {
  request.get('/cart/selectAll', {
    params: { userId: data.user.id }
  }).then(res => {
    const list = res.data || []
    data.goodsCartData = list.filter(i => i.goodsId != null)
    data.serviceCartData = list.filter(i => i.servicesId != null)
    data.selectedRows = []
    data.selectedServiceRows = []
    data.total = 0
  })
}
load()

// 删除商品
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该商品吗？').then(() => {
    request.delete('/cart/delete/' + id).then(() => {
      ElMessage.success('删除成功')
      load()
    })
  })
}

// 删除服务
const handleDeleteService = (id) => {
  ElMessageBox.confirm('确定删除该服务吗？').then(() => {
    request.delete('/cart/delete/' + id).then(() => {
      ElMessage.success('删除成功')
      load()
    })
  })
}
</script>