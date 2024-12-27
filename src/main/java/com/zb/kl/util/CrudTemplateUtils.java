package com.zb.kl.util;


import com.zb.util.generatorcrud.GenUtils;
import com.zb.util.generatorcrud.GeneratorBuilder;
import com.zb.util.generatorcrud.TemplateConfig;

public class CrudTemplateUtils {

    public static void main(String[] args){

        //构建配置属性
        GeneratorBuilder builder = GeneratorBuilder.builder()
                .driverName(TemplateConfig.DRIVERNAME)
                .url("jdbc:mysql://192.168.5.163:3306/kl_dt_builder?useUnicode=true&characterEncoding=UTF-8&useSSL=true&allowMultiQueries=true&&serverTimezone=GMT%2b8")
                .username("root")
                .password("Jd2019")
                .author("qianyue")
                .outPutPath("D:\\sources2\\kl-dt-builder")
//                .classComment("自定义模型中的属性定义表")
                .packages("com.zb.kl.busi.builder")
                .tablename("builder_data_table")
                .schema("kl_dt_builder")
                .build();

//        GeneratorBuilder builder = GeneratorBuilder.builder()
//                .driverName("org.apache.ignite.IgniteJdbcThinDriver")
//                .url("jdbc:ignite:thin://192.168.6.104/BUILDER?useUnicode=true&characterEncoding=UTF-8&useSSL=true&allowMultiQueries=true&&serverTimezone=GMT%2b8")
//                .username("")
//                .password("")
//                .author("qianyue")
//                .outPutPath("D:\\sources2\\kl-dt-builder")
////                .classComment("自定义模型中的属性定义表")
//                .packages("com.zb.kl.busi.builder")
//                .tablename("builder_data_schema")
//                .schema("kl_dt_builder")
//                .build();

        //生成CRUD以及导入导出文件

        GenUtils genUtils=new GenUtils();
        genUtils.generatorCrud(builder);

    }
}
