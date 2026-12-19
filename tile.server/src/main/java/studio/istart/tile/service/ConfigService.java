package studio.istart.tile.service;

/**
 * 保存当前切片任务的本地目录和查看状态。
 *
 * @author DongYan
 * @version 1.0.0
 * @since 1.8
 */
public class ConfigService {

    /** 当前瓦片根目录。未开始切片时为空。 */
    public static String baseDir;

    /** 当前图片去掉后缀后的名称。未开始切片时为空。 */
    public static String imageId;

    /** 当前图片的最大缩放层级。未开始切片时为 0。 */
    public static int maxZoomLevel;

    /** 当前任务状态：idle、cutting、ready、failed。 */
    public static String status = "idle";

    /** 给查看页看的状态说明。 */
    public static String message = "还没有切片任务";

    private ConfigService() {
    }

    /**
     * 记录一次已经接受、即将在后台执行的切片任务。
     *
     * @param nextBaseDir 已存在的瓦片根目录
     * @param nextImageId 图片名称，不含后缀
     * @param nextMaxZoomLevel 原图对应的最大层级
     */
    public static synchronized void markCutting(String nextBaseDir, String nextImageId, int nextMaxZoomLevel) {
        baseDir = nextBaseDir;
        imageId = nextImageId;
        maxZoomLevel = nextMaxZoomLevel;
        status = "cutting";
        message = "正在切片，完成后刷新查看页";
    }

    /**
     * 标记当前切片任务已经写完本地瓦片。
     */
    public static synchronized void markReady() {
        status = "ready";
        message = "切片完成，可以打开查看页";
    }

    /**
     * 标记当前切片任务失败。
     *
     * @param reason 失败原因，供查看页和日志对照
     */
    public static synchronized void markFailed(String reason) {
        status = "failed";
        message = reason == null ? "切片失败" : reason;
    }
}
