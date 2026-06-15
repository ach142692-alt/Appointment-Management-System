<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.orderNo" style="width: 300px; margin-right: 10px" placeholder="请输入订单编号查询"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe :cell-style="{'backgroundColor': '#e8efff'}" default-expand-all>
        <el-table-column type="expand">
          <template #default="props">
            <div style="padding: 10px">
              <el-table :data="props.row.orderDetailList" border>
                <el-table-column label="服务图片" prop="servicesImg" width="100">
                  <template #default="scope">
                    <img :src="scope.row.servicesImg" alt="" style="width: 50px; height: 50px">
                  </template>
                </el-table-column>
                <el-table-column label="服务名称" prop="servicesName" show-overflow-tooltip></el-table-column>
                <el-table-column label="服务单价" prop="servicesPrice" width="100"></el-table-column>
                <el-table-column label="数量" prop="num" width="100">
                  <template #default="scope">
                    X {{ scope.row.num }}
                  </template>
                </el-table-column>
                <el-table-column label="小计" width="150">
                  <template #default="scope">
                    <b style="color: red">{{ (scope.row.servicesPrice * scope.row.num).toFixed(2) }} 元</b>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="订单编号">
          <template #default="scope">
            <b style="color: #333">{{ scope.row.orderNo }}</b>
          </template>
        </el-table-column>
        <el-table-column prop="total" label="总价格">
          <template #default="scope">
            <b style="color: red">{{ scope.row.total }}元</b>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="下单人"></el-table-column>
        <el-table-column prop="deliverType" label="服务类型"></el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag type="danger" v-if="scope.row.status === '已取消'">已取消</el-tag>
            <el-tag type="warning" v-if="scope.row.status === '待接单'">待接单</el-tag>
            <el-tag type="primary" v-if="scope.row.status === '已上门'">已上门</el-tag>
            <el-tag type="primary" v-if="scope.row.status === '已使用'">已使用</el-tag>
            <el-tag type="success" v-if="scope.row.status === '已完成'">已完成</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="下单时间" width="100"></el-table-column>

        <!-- 联系人 + 电话 + 宠物信息 + 预约日期 -->
        <el-table-column prop="contactName" label="联系人" width="80"></el-table-column>
        <el-table-column prop="contactPhone" label="联系电话" width="110"></el-table-column>
        <el-table-column prop="pet" label="宠物信息" width="100"></el-table-column>
        <el-table-column prop="appointmentDate" label="预约日期" width="100"></el-table-column>

        <el-table-column prop="address" label="地址" width="160"></el-table-column>
        <el-table-column prop="deliver" label="上门信息" width="140"></el-table-column>
        <el-table-column label="订单操作" align="center" width="100">
          <template #default="scope">
            <el-button v-if="scope.row.deliverType === '到店服务' && scope.row.status === '待接单'" type="primary" @click="out(scope.row)">使用</el-button>
            <el-button v-if="scope.row.deliverType === '上门服务' && scope.row.status === '待接单'" type="primary" @click="handleDeliver(scope.row)">上门</el-button>
          </template>
        </el-table-column>
        <el-table-column label="删除" align="center" width="100">
          <template #default="scope">
            <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination @current-change="load" background layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
    </div>

    <el-dialog title="订单信息" width="30%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="上门信息" prop="deliver">
          <el-input placeholder="请输入上门服务员名称、联系方式" type="textarea" :rows="3" v-model="data.form.deliver" autocomplete="off" />
        </el-form-item>
      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </span>
      </template>
    </el-dialog>

  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, ref} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

const formRef = ref()
const data = reactive({
  pageNum: 1,
  pageSize: 3,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  orderNo: null,
  rules: {
    deliver: [
      { required: true, message: '请输入上门信息', trigger: 'blur' },
    ]
  }
})

// 分页查询
const load = () => {
  request.get('/orderser/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      orderNo: data.orderNo
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

// 新增
const handleAdd = () => {
  data.form = {}
  data.formVisible = true
}

// 编辑
const handleDeliver = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
}

// 新增保存
const add = () => {
  request.post('/orderser/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const out = (row) => {
  ElMessageBox.confirm('您确认订单已到店吗?', '二次确认', { type: 'warning' }).then(res => {
    data.form = row
    data.form.status = '已使用'
    request.put('/orderser/update', data.form).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
        data.formVisible = false
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 编辑保存
const update = () => {
  if (data.form.deliverType === '到店服务') {
    data.form.status = '已使用'
  }
  if (data.form.deliverType === '上门服务') {
    data.form.status = '已上门'
  }
  request.put('/orderser/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 弹窗保存
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.id ? update() : add()
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/orderser/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

// 重置
const reset = () => {
  data.orderNo = null
  load()
}
</script>

<style scoped>
.el-tag {
  font-weight: bold;
}
.el-tag--warning {
  color: orange;
  background-color: #fff2de;
}
</style>