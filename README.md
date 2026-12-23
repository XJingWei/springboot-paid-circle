# 知识付费圈子源码 · 付费社群、会员专栏与内容试读

读者先试读，再选择加入摄影或写作圈。开通后可以阅读全文、查订单、续期，切换到另一个圈子仍需单独开通。适合验证知识付费、会员专栏、课程社群和私域内容平台的核心流程。

**本仓库能跑通的流程**　免费试读 → 创建模拟订单 → 模拟支付成功 → 解锁全文 → 续期或切换圈子

uni-app · Vue 3 · 微信小程序 · H5 · Java 17 · Spring Boot · H2

[快速开始](#快速开始) · [技术说明](docs/design.md) · [GitHub](https://github.com/XJingWei/springboot-paid-circle) · [Gitee](https://gitee.com/hjw_Blog/springboot-paid-circle) · [English](README.en.md)

## 友猫产品演示与体验

[直接打开 H5](https://m.youmao.pro/) · [下载友猫 App](https://app.youmao.pro/) · [友猫 Web 入口](https://www.youmao.pro/) · [产品官网](https://www.chongyou.info/) · [功能文档](https://www.yuque.com/ecvnlg/bi6m7t)

<table>
  <thead>
    <tr>
      <th>App 体验（Android / iOS）</th>
      <th>手机 H5 体验</th>
      <th>微信小程序体验</th>
      <th>微信联系</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td align="center"><a href="https://app.youmao.pro/"><img src="./docs/product/app-qr.png" alt="友猫 App 下载与体验二维码" width="126"></a></td>
      <td align="center"><a href="https://m.youmao.pro/"><img src="./docs/product/h5-qr.png" alt="友猫 H5 体验二维码" width="126"></a></td>
      <td align="center"><img src="./docs/product/mini-qr.jpg" alt="友猫微信小程序体验码" width="126"></td>
      <td align="center"><img src="./docs/product/wechat.png" alt="友猫微信联系二维码" width="144"></td>
    </tr>
  </tbody>
</table>

**体验建议**　打开 H5 后按页面提示登录。进入友猫的圈子和话题，体验内容浏览、成员交流与消息互动。下方本地示例演示会员权限和订单状态，体验过程无需付款。

友猫完整产品使用 uni-app 前端与 Java Spring Boot 微服务架构，覆盖社区动态、话题圈子、问答、互动消息与 IM 即时通讯。上方体验入口和下方产品图展示友猫。本仓库是独立编写的单服务教学示例，不包含友猫商业系统源码。

![友猫真实产品首页，展示发现入口、社区内容流、常用功能和底部导航](./docs/product/youmao-preview.webp)

## 快速开始

准备 JDK 17、Maven 和 Node.js 22 或更高版本。先启动后端。

```bash
git clone https://github.com/XJingWei/springboot-paid-circle.git
cd springboot-paid-circle
mvn spring-boot:run
```

在项目根目录另开一个终端，启动 uni-app 页面。

```bash
npm ci
npm run dev:h5
```

打开 [本地 H5](http://127.0.0.1:4186/)。后端只监听本机 `127.0.0.1:8096`，H2 数据保存在项目的 `data/` 下。示例不用注册账号，也不连接友猫线上服务。

## 动手体验

1. 进入「摄影研习社」，未开通时只能看到试读段落。点击「模拟开通下单」，订单显示待确认，正文仍未解锁。
2. 点击「模拟支付成功」，页面出现会员全文、订单状态与到期时间，增加 30 天有效期。
3. 切到「写作练习室」，或换成另一位读者，页面恢复免费试读。
4. 回到原来的身份和圈子，创建新续期订单并确认，检查有效期是否从原到期日再顺延 30 天。

> 示例价格和文章均为虚构，模拟确认按钮只更新本地数据库。没有真实支付渠道、自动扣费、退款或结算功能。演示身份由界面切换，请勿将模拟确认接口暴露到公网。

## 功能与接口

| 操作 | 实现 |
| --- | --- |
| GET /api/demo/{reader}/{club} | 查询当前圈子的试读、有效期和订单，未开通或过期时 article 为空 |
| POST /api/demo/{reader}/{club}/orders | 使用 token 创建订单，价格取自服务端，重复请求返回相同订单号 |
| POST /api/demo/{reader}/{club}/orders/{id}/simulate | 在本机模拟确认，首次确认才增加时长 |
| 有效期计算 | 已过期从当前时间开始，仍有效从原到期日开始，每次增加 30 天 |

**[会员专栏如何避免重复开通，并隔离不同圈子的正文？](docs/design.md)**

[前端页面](src/pages/index.vue) · [服务端实现](src/main/java/dev/samples/circle/CircleApi.java) · [数据表](src/main/resources/schema.sql) · [自动化测试](src/test/java/dev/samples/circle/CircleApiTest.java)

## 测试与多端构建

```bash
mvn verify
npm run build:h5
npm run build:mp-weixin
```

H5 构建目录为 `dist/build/h5`。用微信开发者工具导入 `dist/build/mp-weixin`，填入自己的 AppID。真机调试时，先配置自己的 HTTPS 接口地址（环境变量 `VITE_API`，含 `/api`）和小程序合法域名，再重新构建。正式部署需要改造演示身份、权限与服务端来源配置。

## 更多社区开发示例

- IM 即时通讯源码 · WebSocket 单聊与群聊 · [GitHub](https://github.com/XJingWei/uniapp-websocket-im) · [Gitee](https://gitee.com/hjw_Blog/uniapp-websocket-im)
- 校园墙小程序源码 · 表白墙、失物招领与匿名投稿 · [GitHub](https://github.com/XJingWei/uniapp-campus-wall) · [Gitee](https://gitee.com/hjw_Blog/uniapp-campus-wall)
- 校园二手交易平台源码 · 闲置发布与校内面交 · [GitHub](https://github.com/XJingWei/campus-secondhand-market) · [Gitee](https://gitee.com/hjw_Blog/campus-secondhand-market)

## 许可

本仓库示例代码采用 [MIT 许可](LICENSE)。产品名称、图片、二维码及线上产品的相关权利由原权利人保留。

## 友猫 V2 完整产品界面

两张长图直接展示首页、动态广场、圈子、个人中心、即时通讯与运营模块。

![友猫社区 V2 产品界面长图一，包括首页、动态广场、话题与圈子](./docs/product/youmao-v2-1.webp)

![友猫社区 V2 产品界面长图二，包括个人中心、消息、即时通讯和运营模块](./docs/product/youmao-v2-2.webp)
