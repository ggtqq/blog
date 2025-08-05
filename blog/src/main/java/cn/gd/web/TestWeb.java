package cn.gd.web;

import cn.gd.dao.TestDao;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")

public class TestWeb {
    @Autowired
    private TestDao testDao;

    @RequestMapping("/hello")
    public int hello(){
        return testDao.getCount();

    }
    @RequestMapping("/name")
    public String name(int id) {
        return testDao.getNameId(id);
    }
}
