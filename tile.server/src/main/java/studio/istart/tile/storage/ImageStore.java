package studio.istart.tile.storage;

import lombok.extern.log4j.Log4j2;
import studio.istart.tile.component.ImageLoader;
import studio.istart.tile.model.ZoomLevel;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;

/**
 * 把瓦片写到本地目录，并按同一目录读回。
 * 下级金字塔依赖上级瓦片文件，所以保存和读取必须走同一套本地路径。
 *
 * @author DongYan
 * @version 1.0.0
 * @since 1.8
 */
@Log4j2
public class ImageStore implements BaseTileImageStoreService {

    private final String baseDir;

    /**
     * 使用调用方传入的本地根目录保存和读取瓦片。
     *
     * @param baseDir 已存在的瓦片根目录
     */
    public ImageStore(String baseDir) {
        this.baseDir = baseDir;
    }

    /**
     * 将一张瓦片写成 {@code baseDir/imageId/z/x_y.jpg}。
     *
     * @param tileImage 瓦片图像
     * @param imageId 图片名称，不含后缀
     * @param z 缩放层级
     * @param x 横向瓦片序号
     * @param y 纵向瓦片序号
     */
    @Override
    public void save(BufferedImage tileImage, String imageId, ZoomLevel z, int x, int y) {
        log.info("save :{},{},{},{}", imageId, z.getLevel(), x, y);
        File dir = ImageLoader.tilesDir(baseDir, imageId, z);
        File target = Paths.get(dir.getPath(), x + "_" + y + ".jpg").toFile();
        try {
            if (!ImageIO.write(tileImage, "JPG", target)) {
                throw new IllegalStateException("无法写出瓦片 " + target.getPath());
            }
        } catch (IOException e) {
            throw new IllegalStateException("无法写出瓦片 " + target.getPath(), e);
        }
    }

    /**
     * 读取先前保存的本地瓦片，供下级缩放合并使用。
     *
     * @param imageId 图片名称，不含后缀
     * @param z 缩放层级
     * @param x 横向瓦片序号
     * @param y 纵向瓦片序号
     * @return 瓦片文件流；调用方负责关闭
     */
    @Override
    public InputStream load(String imageId, ZoomLevel z, int x, int y) {
        File file = Paths.get(baseDir, imageId, String.valueOf(z.getLevel()), x + "_" + y + ".jpg").toFile();
        try {
            return new FileInputStream(file);
        } catch (IOException e) {
            throw new IllegalStateException("找不到瓦片 " + file.getPath(), e);
        }
    }
}
