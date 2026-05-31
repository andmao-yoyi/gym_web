package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Course;
import com.gym.entity.CourseSelection;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.CourseSelectionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/course-selection")
public class CourseSelectionController {

    @Autowired private CourseSelectionMapper selMapper;
    @Autowired private CourseMapper courseMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String userName,
                     @RequestParam(required = false) String courseName) {
        QueryWrapper<CourseSelection> w = new QueryWrapper<>();
        if (userName != null && !userName.isEmpty()) w.like("user_name", userName);
        if (courseName != null && !courseName.isEmpty()) w.like("course_name", courseName);
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null) {
            if ("user".equals(lu.getRole())) w.eq("user_id", lu.getId());
            else if ("coach".equals(lu.getRole())) w.eq("coach_id", lu.getId());
        }
        w.orderByDesc("id");
        return R.ok(selMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @PostMapping
    public R<?> select(@RequestBody CourseSelection s) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        Course c = courseMapper.selectById(s.getCourseId());
        if (c == null) throw new BizException("课程不存在");
        if (c.getQuota() != null && c.getEnrolled() != null && c.getEnrolled() >= c.getQuota())
            throw new BizException("课程已满");

        Long exist = selMapper.selectCount(new QueryWrapper<CourseSelection>()
                .eq("user_id", lu.getId()).eq("course_id", s.getCourseId())
                .ne("status", "已退课"));
        if (exist > 0) throw new BizException("您已选择该课程");

        s.setUserId(lu.getId());
        s.setUserName(lu.getUsername());
        s.setCourseName(c.getName());
        s.setCoachId(c.getCoachId());
        s.setCoachName(c.getCoachName());
        s.setPrice(c.getPrice());
        s.setStatus("已选课");
        selMapper.insert(s);

        c.setEnrolled((c.getEnrolled() == null ? 0 : c.getEnrolled()) + 1);
        courseMapper.updateById(c);
        return R.ok();
    }

    @PutMapping("/drop/{id}")
    public R<?> drop(@PathVariable Long id) {
        CourseSelection s = selMapper.selectById(id);
        if (s == null) throw new BizException("记录不存在");
        if ("已退课".equals(s.getStatus())) return R.ok();
        s.setStatus("已退课");
        selMapper.updateById(s);
        Course c = courseMapper.selectById(s.getCourseId());
        if (c != null && c.getEnrolled() != null && c.getEnrolled() > 0) {
            c.setEnrolled(c.getEnrolled() - 1);
            courseMapper.updateById(c);
        }
        return R.ok();
    }

    @PutMapping("/complete/{id}")
    public R<?> complete(@PathVariable Long id) {
        CourseSelection s = selMapper.selectById(id);
        if (s == null) throw new BizException("记录不存在");
        s.setStatus("已完成");
        selMapper.updateById(s);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { selMapper.deleteById(id); return R.ok(); }
}
