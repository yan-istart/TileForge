package studio.istart.tile.controller;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @author DongYan
 * @version 1.0.0
 * @since 1.8
 */
@Log4j2
@Controller
public class IndexController {

    /**
     * 打开查看页。页面文件是静态资源 {@code index.html}，这里转到真实地址。
     *
     * @return 查看页跳转
     */
    @GetMapping("/index")
    public String index(){
        return "redirect:/index.html";
    }
}
