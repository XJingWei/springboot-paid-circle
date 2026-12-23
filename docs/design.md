# 会员专栏如何避免重复开通，并隔离不同圈子的正文？

## 读取权限和订单状态分别判断

读者和圈子共同确定一条会员记录。订单已创建时，页面可展示待确认订单，正文仍然为空。服务端只有在到期时间晚于当前时间时才返回完整文章。

| 请求情形 | 预期结果 |
| --- | --- |
| 相同读者、圈子和 token 重复下单 | 返回同一个订单号 |
| 同一订单重复确认 | 只增加一次有效期 |
| 将摄影圈订单放到写作圈确认 | 找不到对应订单 |
| 会员期内新购一期 | 原到期时间增加 30 天 |
| 会员过期后重新购买 | 从本次确认时刻增加 30 天 |

## 本地接口验证

```bash
curl 'http://127.0.0.1:8096/api/demo/lin/photo'
curl -X POST 'http://127.0.0.1:8096/api/demo/lin/photo/orders' \
  -H 'Content-Type: application/json' -d '{"token":"sample1"}'
```

重复第二条命令，检查订单号保持一致。刷新 H5 后点「模拟支付成功」，再比较同一读者的摄影圈和写作圈。

```bash
curl 'http://127.0.0.1:8096/api/demo/lin/photo'
curl 'http://127.0.0.1:8096/api/demo/lin/writing'
```

模拟确认在事务内锁定会员记录，用条件更新阻止重复确认，并在同一事务内更新有效期。测试不涉及任何资金。真实业务需要独立设计登录、订单对账和可信支付通知，不能用此模拟接口收款。

[服务端源码](../src/main/java/dev/samples/circle/CircleApi.java) · [测试用例](../src/test/java/dev/samples/circle/CircleApiTest.java) · [返回项目介绍](../README.md)
