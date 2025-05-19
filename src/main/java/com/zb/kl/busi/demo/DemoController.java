package com.zb.kl.busi.demo;

import com.zb.kl.busi.demo.Entity.DemoVo;
import com.zb.kl.busi.demo.service.impl.DemoServiceImpl;
import com.zb.kl.common.RequestPage;
import com.zb.kl.common.Response;
import com.zb.kl.common.MyPage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "示例", description = "示例")
@RestController
@RequestMapping(value = "/demo")
public class DemoController {

    @Autowired
    private DemoServiceImpl demoServiceImpl;

    @Operation(summary = "根据id查询")
    @GetMapping (value = "/find")
    public Response<DemoVo> find(@RequestParam String  id) {
        DemoVo vo  = new DemoVo();
        vo.setId(id);
        return Response.build(demoServiceImpl.find(vo));
    }


    @Operation(summary = "新增")
    @PostMapping(value = "/add")
    public Response add(@RequestBody DemoVo demoVo) {
        return Response.build(demoServiceImpl.add(demoVo));
    }
    @Operation(summary = "分页查询")
    @PostMapping(value = "/selectPageList")
    public Response<MyPage<DemoVo>> selectPageList(@RequestBody RequestPage<DemoVo> param) {
        return Response.build(MyPage.build(demoServiceImpl.pageList(param)));
    }

}
