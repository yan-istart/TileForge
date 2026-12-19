# TileForge

把一张特别大的静态图片切成多级小图，再在浏览器里按地图方式缩放、拖动查看。

普通网页和看图软件会直接打开整张图。NASA 星空图、医院影像这类单张图可以到几百 GB，在线通常打不开，本机一次加载也容易卡死。TileForge 先切片，浏览器只取当前看到的那一块。

[English](#english) | [中文](#chinese)

## 中文 {#chinese}

### 它解决什么问题

- **适合**：一张图大到无法直接在线预览，例如超大星空图、扫描长图、医学影像
- **第一次成功**：切完一张本地图后，打开查看页，能拖动和缩放这张图
- **不适合**：普通小图，或需要在线地图底图的 GIS 项目

当前版本会先把整张原图读进内存再切片。几百 GB 的原图还不能直接交给这一版处理。能在本机打开、并且内存放得下的大图，可以按下面的步骤预览。

### 使用前准备

- **JDK 8**。这个工程按 Java 8 编译和启动。
- **Gradle 4.x**。仓库里没有 `gradlew`。本机用 Gradle 4.10.3 验证过。更新的 Gradle 不一定能构建这个旧工程。
- 一张边长大于 256 像素的本地图片。
- 一个已经存在的输出目录，用来存放切好的瓦片。

服务端口是 **8080**。

### 启动服务

```bash
git clone https://github.com/yan-istart/TileForge.git
cd TileForge/tile.server
gradle bootRun
```

看到 `Started Application` 后，服务已经起来。

### 第一次切片并查看

1. 建一个输出目录，例如 `/tmp/tileforge-tiles`。
2. 提交切片。把路径换成你的图片和目录：

```bash
mkdir -p /tmp/tileforge-tiles
curl "http://127.0.0.1:8080/source/tiles/handleImage?localFilePath=/path/to/source.jpg&baseDir=/tmp/tileforge-tiles"
```

3. 接口会马上返回。等到状态变成完成：

```bash
curl "http://127.0.0.1:8080/source/current"
```

看到 `"status":"ready"` 后，打开：

```text
http://127.0.0.1:8080/index
```

页面上方应显示正在查看的图片名。你可以拖动、缩放。工具栏可以标绘，也可以上传当前画面截图。

如果页面还提示正在切片，等几秒再刷新。服务重启后需要重新切片，查看页才会重新知道当前图片。

### 常用接口

| 接口 | 作用 |
| --- | --- |
| `GET /source/tiles/handleImage?localFilePath=...&baseDir=...` | 按本机路径切片，瓦片写到 `baseDir` |
| `GET /source/current` | 查看当前图片名、最大层级和是否切完 |
| `GET /source/tiles/{imageId}/{zLevel}/{xy}` | 读取一张本地瓦片 |
| `GET /area` | 读取已保存的标注区域 |
| `POST /area/save` | 保存标注区域 |
| `GET /area/del?areaId=...` | 删除标注区域 |
| `POST /snapshot/upload` | 接收查看页截图 |

`baseDir` 必须是已存在的目录。`imageId` 是文件名去掉后缀。标注和截图目前保存在服务内存中，重启后会丢失。

### 目录说明

```text
TileForge/
├── tile.server/     # Java 服务、切片和查看页
├── view/            # 另一份前端，接口地址已改为 8080
└── README.md
```

优先打开服务自带的 `http://127.0.0.1:8080/index`。

`Dockerfile` 仍引用缺失的 `gradlew`，并把构建文件写成了 `gradle.build`。`docker-compose.yml` 还挂载了缺失的 `application-prod.properties` 和 `redis.conf`。它们还不能当作直接安装方式。

### 支持

- Issues: https://github.com/yan-istart/TileForge/issues
- QQ：410561938
- 邮箱：410561938@qq.com

如果这个项目帮到了你，欢迎自愿请我喝杯咖啡。打赏完全自愿。

<table>
  <tr>
    <th align="center">微信</th>
    <th align="center">支付宝</th>
  </tr>
  <tr>
    <td align="center"><img src="./docs/sponsor/wechat.png" alt="微信" width="180" /></td>
    <td align="center"><img src="./docs/sponsor/alipay.png" alt="支付宝" width="180" /></td>
  </tr>
</table>

更多说明见 [SUPPORT.md](./SUPPORT.md)。

许可证：[MIT License](LICENSE)

---

## English {#english}

TileForge cuts one very large static image into tiles, then lets you pan and zoom it in the browser like a map.

A normal web page or image viewer tries to open the whole file. A single NASA sky image or hospital scan can be hundreds of gigabytes, which usually cannot be previewed online. TileForge serves only the tiles in the current view.

### What success looks like

Cut one local image, wait until `/source/current` reports `ready`, then open `/index` and pan the picture.

This version still loads the whole source image into memory before cutting. A hundreds-of-gigabytes file is the problem this design is for, but this version cannot ingest that file yet.

### Requirements

- JDK 8
- Gradle 4.x. This repository does not include `gradlew`. Gradle 4.10.3 was used for the local check.
- A source image larger than 256 pixels on the long side
- An existing output directory

The default port is **8080**.

### Start, cut, and view

```bash
git clone https://github.com/yan-istart/TileForge.git
cd TileForge/tile.server
gradle bootRun
```

```bash
mkdir -p /tmp/tileforge-tiles
curl "http://127.0.0.1:8080/source/tiles/handleImage?localFilePath=/path/to/source.jpg&baseDir=/tmp/tileforge-tiles"
curl "http://127.0.0.1:8080/source/current"
```

When the status is `ready`, open `http://127.0.0.1:8080/index`.

| Endpoint | Purpose |
| --- | --- |
| `GET /source/tiles/handleImage` | Cut a local image into `baseDir` |
| `GET /source/current` | Show the current image and whether cutting finished |
| `GET /source/tiles/{imageId}/{zLevel}/{xy}` | Read one local tile |
| `GET /area` / `POST /area/save` / `GET /area/del` | Read, save, or delete annotations |
| `POST /snapshot/upload` | Accept a viewer screenshot |

Annotations and screenshots stay in memory and disappear after restart. Docker and CI files are still not a working install path.

### Support

- Issues: https://github.com/yan-istart/TileForge/issues
- QQ: 410561938
- Email: 410561938@qq.com

Details: [SUPPORT.md](./SUPPORT.md)

License: [MIT License](LICENSE)
