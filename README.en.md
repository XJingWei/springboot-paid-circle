# Membership circles and paid article previews

Preview a lesson, create a mock order, simulate a 30-day membership and renew it. Access is scoped to a reader and a circle. The demonstration uses fictional prices and does not process payments.

This standalone learning project pairs a uni-app / Vue 3 frontend with a Spring Boot and H2 service. It uses synthetic data and local demo identities. Use it on your development machine only.

[Full Youmao product](https://www.chongyou.info/) · [Mobile web](https://m.youmao.pro/) · [App download](https://app.youmao.pro/) · [体验二维码与中文介绍](README.md#友猫产品演示与体验)

## Run locally

Start the Java 17 API with `mvn spring-boot:run`. In the same directory in another terminal, run `npm ci` and `npm run dev:h5` using Node.js 22+. Open http://127.0.0.1:4186/. The service listens on port 8096.

Run `mvn verify`, `npm run build:h5` and `npm run build:mp-weixin` to test and compile both clients.

[Technical notes](docs/design.md) · [MIT sample code](LICENSE). Product imagery, QR codes and the hosted service are excluded.
