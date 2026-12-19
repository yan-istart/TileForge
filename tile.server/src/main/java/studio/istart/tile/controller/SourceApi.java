package studio.istart.tile.controller;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.web.bind.annotation.*;
import studio.istart.framework.service.BaseServiceResult;
import studio.istart.framework.service.ResultTypeEnum;
import studio.istart.tile.component.ImageLoader;
import studio.istart.tile.model.ZoomLevel;
import studio.istart.tile.service.ConfigService;
import studio.istart.tile.storage.ImageStore;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.nio.file.Paths;

/**
 * @author DongYan
 * @version 1.0.0
 * @since 1.8
 */
@Log4j2
@RestController
@RequestMapping("/source")
public class SourceApi {

    /**
     * 处理图片，（切图）
     *
     * @param localFilePath 文件的本地地址
     * @param baseDir       要切图的根目录
     * @return
     * @throws Exception
     */
    @RequestMapping(value = "/tiles/handleImage", method = RequestMethod.GET)
    public BaseServiceResult handleImage(@RequestParam String localFilePath,
                                         @RequestParam String baseDir) throws Exception {
        File baseDirFile = new File(baseDir);
        if (!baseDirFile.isDirectory()) {
            return BaseServiceResult.builder().build(ResultTypeEnum.PARAM_IS_ILLEGALITY, "baseDir 不是目录");
        }
        if (!baseDirFile.exists()) {
            return BaseServiceResult.builder().build(ResultTypeEnum.PARAM_IS_ILLEGALITY, "baseDir 不存在");
        }

        File sourceFile = new File(localFilePath);
        if (!sourceFile.exists()) {
            return BaseServiceResult.builder()
                    .build(ResultTypeEnum.FILE_IS_NOT_FOUND, "", "图片不存在");
        }
        ImageLoader imageLoader = ImageLoader.builder(sourceFile);
        final String imageId = imageLoader.getName();
        final int maxZoomLevel = imageLoader.getMaxZoomLevel();
        ConfigService.markCutting(baseDir, imageId, maxZoomLevel);
        new Thread(() -> {
            try {
                imageLoader.cut(new ZoomLevel(1), new ImageStore(baseDir));
                ConfigService.markReady();
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                ConfigService.markFailed(e.getMessage());
            }
        }).start();

        return BaseServiceResult.builder()
                .build(ResultTypeEnum.SUCCESS,
                        new ImageInfo(imageId, maxZoomLevel, maxZoomLevel, ConfigService.status, ConfigService.message),
                        "图片正在处理，请查看服务器日志");
    }

    /**
     * 返回当前切片任务，供查看页决定加载哪一张图。
     *
     * @return 当前图片名、最大层级和任务状态
     */
    @RequestMapping(value = "/current", method = RequestMethod.GET)
    public BaseServiceResult current() {
        if (ConfigService.imageId == null) {
            return BaseServiceResult.builder()
                    .build(ResultTypeEnum.SUCCESS,
                            new ImageInfo("", 0, 0, ConfigService.status, ConfigService.message),
                            ConfigService.message);
        }
        return BaseServiceResult.builder()
                .build(ResultTypeEnum.SUCCESS,
                        new ImageInfo(ConfigService.imageId, ConfigService.maxZoomLevel, ConfigService.maxZoomLevel,
                                ConfigService.status, ConfigService.message),
                        ConfigService.message);
    }

    /**
     * 获取瓦片
     *
     * @param imageId  图片名称（无后缀）且不包含特殊符号
     * @param zLevel
     * @param xy
     * @param response
     * @throws IOException
     */
    @RequestMapping(value = "/tiles/{imageId}/{zLevel}/{xy}", method = RequestMethod.GET)
    public void tiles(@PathVariable String imageId,
                      @PathVariable String zLevel, @PathVariable String xy,
                      HttpServletResponse response) throws IOException {
        if (ConfigService.baseDir == null) {
            throw new IllegalStateException("ConfigService.baseDir is BLANK!");
        }
        //将图片输出给浏览器
        URI fileUri = Paths.get(ConfigService.baseDir, imageId, zLevel, xy + ".jpg").toUri();
        log.info("img uri:{}", fileUri);
        File file = new File(fileUri);
        if (!file.isFile()) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try (FileInputStream inputStream = new FileInputStream(file)) {
            byte[] data = new byte[(int) file.length()];
            inputStream.read(data);

            response.setContentType("image/jpg");
            response.setHeader("Access-Control-Allow-Origin", "*");

            OutputStream stream = response.getOutputStream();
            stream.write(data);
            stream.flush();
        }
    }
}

/**
 * 当前查看任务的图片信息。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
class ImageInfo {
    /** 图片名称，不含后缀。 */
    private String name;
    /** 最大缩放层级。查看页沿用这个字段名读取。 */
    private int maxLevel;
    /** 与 {@code maxLevel} 相同，兼容切片接口原先返回的字段名。 */
    private int maxZoomLevel;
    /** 任务状态：idle、cutting、ready、failed。 */
    private String status;
    /** 给查看页显示的说明。 */
    private String message;
}
