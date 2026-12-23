<template>
  <view class="page">
    <view class="band">
      <text class="eyebrow">MEMBERS / READING</text>
      <text class="head">知识圈子</text>
      <text class="text">先读一段，再决定是否加入。</text>
    </view>
    <view class="spread">
      <text class="hint">当前读者 · {{ reader==='lin'?'林青':'余夏' }}</text>
      <button class="btn" :disabled="busy" @click="switchUser">切换身份</button>
    </view>
    <view class="row">
      <button v-for="item in clubs" :key="item.id" :class="['btn',{on:item.id===club}]" :disabled="busy" @click="choose(item.id)">{{ item.name }}</button>
    </view>
    <text class="warn" v-if="error" @click="load">{{ error }} · 刷新</text>
    <view v-if="result">
      <view class="card">
        <text class="tag">{{ result.active ? '会员全文' : '免费试读' }}</text>
        <text class="title chapter">{{ result.lesson.title }}</text>
        <text class="text">{{ result.lesson.preview }}</text>
        <text class="text chapter" v-if="result.active">{{ result.lesson.article }}</text>
        <text class="hint" v-else>开通本圈后可阅读余下内容</text>
      </view>
      <view class="card">
        <text class="title">¥ {{ price }} / 30 天</text>
        <text class="hint">{{ result.active ? '有效期至 '+expiry : '每个圈子的会员资格独立计算' }}</text>
        <text class="warn">仅模拟订单，不会扣款。</text>
        <button v-if="!pending" :disabled="busy" class="btn on" @click="checkout">
          {{ result.active ? '模拟续期下单' : '模拟开通下单' }}
        </button>
        <button v-else class="btn on" :disabled="busy" @click="confirmOrder">模拟支付成功</button>
      </view>
      <view class="card">
        <text class="title">本圈订单</text>
        <text v-if="!result.orders.length" class="hint">暂无订单</text>
        <view v-for="order in result.orders" :key="order.id" class="spread">
          <text class="hint">#{{ order.id }} · ¥ {{ order.cents/100 }}</text>
          <text class="tag">{{ order.confirmed ? '模拟已支付' : '待确认' }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useScreen } from '../api.js'
const clubs = [{id:'photo',name:'摄影研习社'},{id:'writing',name:'写作练习室'}]
const reader = ref('lin')
const club = ref('photo')
const path = computed(() => '/demo/'+reader.value+'/'+club.value)
const { result, busy, error, post, load } = useScreen(() => [path.value])
const pending = computed(() => result.value?.orders.find(order => !order.confirmed))
const price = computed(() => (result.value?.lesson.cents/100).toFixed(2))
const expiry = computed(() => new Date(result.value?.until || 0).toLocaleString())
const requests = new Map()

function switchUser() {
  reader.value = reader.value==='lin' ? 'yu' : 'lin'
  load()
}
function choose(id) {
  club.value = id
  load()
}
function checkout() {
  const key = path.value
  if (!requests.has(key)) requests.set(key,Date.now()+'-'+Math.random().toString(36).slice(2))
  post(key+'/orders',{token:requests.get(key)},() => requests.delete(key))
}
function confirmOrder() {
  if (pending.value) post(path.value+'/orders/'+pending.value.id+'/simulate',{})
}
onMounted(load)
</script>

<style>
.chapter { margin:15px 0; }
</style>
