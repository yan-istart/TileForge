先启动 tile.server，默认端口是 8080。

1. 建一个已存在的输出目录。
2. 调用切片接口：
   http://127.0.0.1:8080/source/tiles/handleImage?localFilePath=/path/to/source.jpg&baseDir=/path/to/tiles
3. 查询状态：
   http://127.0.0.1:8080/source/current
   看到 status 为 ready 后，打开：
   http://127.0.0.1:8080/index

查看页会读取当前切片任务，并从 /source/tiles/{imageId}/{zLevel}/{xy} 加载本地瓦片。

view/ 目录里的独立前端也会请求 8080。优先使用服务自带的 /index。
