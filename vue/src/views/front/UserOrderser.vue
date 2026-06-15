<template>
  <div class="front-container" style="width: 95%">
    <div style="margin-bottom: 10px;">
      <el-input clearable @clear="load" v-model="data.orderNo" style="width: 400px; height: 40px; margin-right: 10px" placeholder="请输入订单编号查询"></el-input>
      <el-input clearable @clear="load" v-model="data.servicesName" style="width: 400px; height: 40px; margin-right: 10px" placeholder="请输入服务名称查询"></el-input>
      <el-button style="height: 40px" type="primary" @click="load">查 询</el-button>
      <!-- 重置按钮 -->
      <el-button style="height: 40px; margin-left: 10px" type="info" @click="reset">重 置</el-button>
    </div>

    <div class="card">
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

                <el-table-column label="操作" width="120">
                  <template #default="scope">
                    <el-button @click="handleAddComment(scope.row)" type="success" v-if="props.row.status === '已完成'">评价</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="订单编号" width="160">
          <template #default="scope">
            <b style="color: #333">{{ scope.row.orderNo }}</b>
          </template>
        </el-table-column>
        <el-table-column prop="total" label="总价格" width="90">
          <template #default="scope">
            <b style="color: red">{{ scope.row.total }}元</b>
          </template>
        </el-table-column>
        <el-table-column prop="deliverType" label="配送类型" width="100"></el-table-column>
        <el-table-column prop="status" label="状态" width="90">
          <template #default="scope">
            <el-tag type="danger" v-if="scope.row.status === '已取消'">已取消</el-tag>
            <el-tag type="warning" v-if="scope.row.status === '待接单'">待接单</el-tag>
            <el-tag type="primary" v-if="scope.row.status === '已上门'">已上门</el-tag>
            <el-tag type="primary" v-if="scope.row.status === '已使用'">已使用</el-tag>
            <el-tag type="success" v-if="scope.row.status === '已完成'">已完成</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="time" label="下单时间" width="150"></el-table-column>

        <!-- 联系人 + 电话 + 宠物 + 预约日期 -->
        <el-table-column prop="contactName" label="联系人" width="90"></el-table-column>
        <el-table-column prop="contactPhone" label="联系电话" width="100"></el-table-column>
        <el-table-column prop="pet" label="宠物信息" width="150"></el-table-column>
        <el-table-column prop="appointmentDate" label="预约日期" width="120"></el-table-column>

        <el-table-column prop="address" label="地址" width="180"></el-table-column>
        <el-table-column prop="deliver" label="上门信息" width="180"></el-table-column>
        <el-table-column label="订单操作" align="center" width="120">
          <template #default="scope">
            <el-button @click="cancel(scope.row)"  type="danger" v-if="scope.row.status === '待接单'">取消</el-button>
            <el-button @click="done(scope.row)" type="primary" v-if="scope.row.status === '已使用' || scope.row.status === '已上门'">确认完成</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 20px">
        <el-pagination @current-change="load" layout="total, prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total"/>
      </div>

    </div>

    <!--  服务评价弹窗  -->
    <el-dialog title="评价信息" width="40%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" style="padding-right: 30px; padding-top: 20px">
        <el-form-item label="评分" prop="score">
          <el-rate show-score allow-half v-model="data.form.score"></el-rate>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" :rows="3" v-model="data.form.content" autocomplete="off" placeholder="请输入评价内容" />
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
import { reactive, ref } from "vue";
import { ElMessageBox, ElMessage } from "element-plus";
import dayjs from "dayjs";

const formRef = ref()
const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  pageNum: 1,
  pageSize: 3,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  orderNo: null,
  servicesName: null,
  rules: {
    score: [
      { required: true, message: '请输入评分', trigger: 'change' },
    ],
    content: [
      { required: true, message: '请输入内容', trigger: 'blur' },
    ],
  }
})

// 分页查询
const load = () => {
  request.get('/orderser/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      orderNo: data.orderNo,
      servicesName: data.servicesName,
      userId: data.user.id
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}
load()

const cancel = (row) => {
  ElMessageBox.confirm('您确认取消订单吗?', '二次确认', { type: 'warning' }).then(res => {
    data.form = row
    data.form.status = '已取消'
    update()
  }).catch(err => {})
}

const done = (row) => {
  ElMessageBox.confirm('您确认订单服务已经完成了吗?', '二次确认', { type: 'warning' }).then(res => {
    data.form = row
    data.form.status = '已完成'
    update()
  }).catch(err => {})
}

// 编辑保存
const update = () => {
  request.put('/orderser/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 服务评价核心
// 打开评价弹窗
const handleAddComment = (row) => {
  request.get('/commentser/selectAll', {
    params: {
      orderId: row.orderId,
      servicesId: row.servicesId
    }
  }).then(res => {
    data.form = res.data?.length > 0 ? res.data[0] : {
      orderId: row.orderId,
      servicesId: row.servicesId,
      userId: data.user.id,
      score: 5,
      content: ''
    }
    data.formVisible = true
  })
}

// 新增评价
const addComment = () => {
  data.form.time = dayjs().format('YYYY-MM-DD HH:mm:ss')
  request.post('/commentser/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('评价成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 修改评价
const updateComment = () => {
  request.put('/commentser/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('修改成功')
      data.formVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

// 保存
const save = () => {
  formRef.value.validate(valid => {
    if (valid) {
      data.form.id ? updateComment() : addComment()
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
  data.servicesName = null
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