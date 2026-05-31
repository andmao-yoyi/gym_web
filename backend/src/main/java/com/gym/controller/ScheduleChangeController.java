package com.gym.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gym.common.BizException;
import com.gym.common.R;
import com.gym.common.UserHolder;
import com.gym.entity.Course;
import com.gym.entity.ScheduleChange;
import com.gym.mapper.CourseMapper;
import com.gym.mapper.ScheduleChangeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/schedule-change")
public class ScheduleChangeController {

    @Autowired private ScheduleChangeMapper scMapper;
    @Autowired private CourseMapper courseMapper;

    @GetMapping("/page")
    public R<?> page(@RequestParam(defaultValue = "1") Integer pageNum,
                     @RequestParam(defaultValue = "10") Integer pageSize,
                     @RequestParam(required = false) String status,
                     @RequestParam(required = false) String courseName) {
        QueryWrapper<ScheduleChange> w = new QueryWrapper<>();
        if (status != null && !status.isEmpty()) w.eq("status", status);
        if (courseName != null && !courseName.isEmpty()) w.like("course_name", courseName);
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu != null && "coach".equals(lu.getRole())) w.eq("coach_id", lu.getId());
        w.orderByDesc("id");
        return R.ok(scMapper.selectPage(new Page<>(pageNum, pageSize), w));
    }

    @PostMapping
    public R<?> apply(@RequestBody ScheduleChange s) {
        UserHolder.LoginUser lu = UserHolder.get();
        if (lu == null) throw new BizException(401, "未登录");
        Course c = courseMapper.selectById(s.getCourseId());
        if (c == null) throw new BizException("课程不存在");
        s.setCourseName(c.getName());
        s.setCoachId(c.getCoachId());
        s.setCoachName(c.getCoachName());
        s.setOldTime(c.getStartTime());
        s.setStatus("待审核");
        scMapper.insert(s);
        return R.ok();
    }

    @PutMapping("/audit")
    public R<?> audit(@RequestBody ScheduleChange body) {
        ScheduleChange s = scMapper.selectById(body.getId());
        if (s == null) throw new BizException("记录不存在");
        s.setStatus(body.getStatus());
        s.setHandleRemark(body.getHandleRemark());
        scMapper.updateById(s);
        if ("已通过".equals(body.getStatus()) && s.getNewTime() != null) {
            Course c = courseMapper.selectById(s.getCourseId());
            if (c != null) {
                c.setStartTime(s.getNewTime());
                courseMapper.updateById(c);
            }
        }
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { scMapper.deleteById(id); return R.ok(); }
}
