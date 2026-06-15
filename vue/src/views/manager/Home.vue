<template>
  <div class="home-container">
    <!-- 系统介绍卡片 -->
    <div class="card system-intro">
      <div class="card-title">🏠 养宜宠物店管理系统</div>
      <div class="card-content">
        <p>本系统基于 <b>SpringBoot3 + Vue3 + MySQL</b> 前后端分离架构开发，专为宠物店打造全流程管理解决方案。</p>
        <p>覆盖 <b>商品/服务管理、订单处理、用户管理、评价管理、收藏管理、充值管理</b> 等核心业务模块，助力宠物店高效运营。</p>
      </div>
    </div>

    <!-- 管理员须知卡片 -->
    <div class="card notice-card">
      <div class="card-title">⚠️ 管理员操作须知</div>
      <div class="card-content">
        <ul>
          <li>✅ <b>账号安全</b>：严禁泄露管理员账号密码，定期更换密码，禁止共享账号</li>
          <li>✅ <b>数据操作</b>：删除/修改订单、用户、商品数据前务必二次确认，避免误操作</li>
          <li>✅ <b>订单处理</b>：及时处理待接单/待上门订单，避免用户投诉，保障服务时效</li>
          <li>✅ <b>商品/服务管理</b>：上架商品/服务前严格审核信息准确性，确保价格、库存无误</li>
          <li>✅ <b>用户管理</b>：禁止随意修改用户信息、删除用户数据，严格保护用户隐私</li>
          <li>✅ <b>评价管理</b>：规范处理用户评价，禁止恶意删除真实评价，维护平台公信力</li>
          <li>✅ <b>系统维护</b>：定期备份数据库，监控系统运行状态，及时处理异常日志</li>
          <li>✅ <b>服务推荐</b>：新系统暂未更新，服务推荐暂时最多展示3个服务，避免用户选择</li>
        </ul>
      </div>
    </div>

    <!-- 常用操作指引卡片 -->
    <div class="card guide-card">
      <div class="card-title">📋 管理员常用操作指引</div>
      <div class="card-content">
        <div class="guide-grid">
          <div class="guide-item">
            <div class="item-title">订单管理</div>
            <div class="item-desc">处理商品/服务订单，确认订单状态，跟进上门服务</div>
          </div>
          <div class="guide-item">
            <div class="item-title">商品/服务管理</div>
            <div class="item-desc">上架/下架商品/服务，维护分类信息，更新库存</div>
          </div>
          <div class="guide-item">
            <div class="item-title">用户管理</div>
            <div class="item-desc">管理用户账号，处理用户反馈，维护用户权益</div>
          </div>
          <div class="guide-item">
            <div class="item-title">评价管理</div>
            <div class="item-desc">审核用户评价，处理违规评价，优化服务体验</div>
          </div>
          <div class="guide-item">
            <div class="item-title">轮播图管理</div>
            <div class="item-desc">维护首页轮播图，更新活动宣传，提升用户转化</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 数据安全提示卡片 -->
    <div class="card safety-card">
      <div class="card-title">🔒 数据安全与隐私保护</div>
      <div class="card-content">
        <p>1. 严格遵守《个人信息保护法》，禁止泄露、出售用户个人信息（联系方式、地址、宠物信息等）</p>
        <p>2. 定期备份数据库，防止数据丢失；禁止私自导出、拷贝系统核心数据</p>
        <p>3. 操作日志全程记录，所有管理员操作均可追溯，严禁违规操作</p>
        <p>4. 系统仅用于宠物店合法业务运营，禁止用于任何非法用途</p>
      </div>
    </div>

    <!-- 技术支持卡片 -->
    <div class="card support-card">
      <div class="card-title">💡 技术支持与维护</div>
      <div class="card-content">
        <p>技术栈：SpringBoot3 + Vue3 + Element Plus + MySQL + MyBatis</p>
        <p>若遇系统问题，请联系技术维护人员，禁止私自修改系统代码、数据库结构</p>
        <p>本系统为毕业设计项目，仅供学习交流使用</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
})
</script>

<style scoped>
.home-container {
  padding: 20px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.card {
  background: #fff;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
  line-height: 1.8;
}

.card-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 16px;
  padding-bottom: 8px;
  border-bottom: 2px solid #f0f0f0;
}

.card-content {
  color: #666;
  font-size: 15px;
}

.system-intro {
  grid-column: 1 / -1;
}

.notice-card ul {
  padding-left: 20px;
  margin: 0;
}

.notice-card li {
  margin-bottom: 8px;
}

.guide-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.guide-item {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 6px;
}

.item-title {
  font-weight: bold;
  color: #333;
  margin-bottom: 4px;
}

.item-desc {
  font-size: 14px;
  color: #666;
}

.safety-card, .support-card {
  grid-column: 1 / -1;
}

@media (max-width: 1200px) {
  .home-container {
    grid-template-columns: 1fr;
  }
}
</style>