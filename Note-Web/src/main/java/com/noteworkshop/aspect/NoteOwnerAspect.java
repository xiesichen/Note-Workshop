package com.noteworkshop.aspect;
import com.noteworkshop.annotation.RequireNoteOwner;
import com.noteworkshop.mapper.NoteMapper;
import com.noteworkshop.pojo.Note;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
@Slf4j
@Aspect
@Component
public class NoteOwnerAspect {

    @Autowired

    private NoteMapper noteMapper;

    @Around("@annotation(ann)")
    public Object checkOwner(ProceedingJoinPoint pjp, RequireNoteOwner ann) throws Throwable {

        // ===== ① 当前用户（拦截器塞进 request 的）=====
        Integer userId = currentUserId();
        if (userId == null) {
            throw new RuntimeException("未登录");
        }


        Integer noteId = resolveNoteId(pjp, ann.idParam());
        if (noteId == null) {
            throw new RuntimeException("缺少笔记 id");
        }

        Note note = noteMapper.findById(noteId);
        if (note == null) {
            throw new RuntimeException("笔记不存在或已被删除");
        }

        if (!note.getUserId().equals(userId)) {
            log.warn("越权拦截：noteId={} 作者={} 当前用户={}", noteId, note.getUserId(), userId);
            throw new RuntimeException(ann.message());   // ★ 读注解的属性
        }

        return pjp.proceed();
    }


    private Integer currentUserId() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        return (Integer) attrs.getRequest().getAttribute("userId");
    }


    /**
     * 两条路取 id：先看参数里的 Note 对象，再取 URL 参数
     */
    private Integer resolveNoteId(ProceedingJoinPoint pjp, String idParam) {

        // 路径 A：update 方法 → 参数里有 Note，id 在对象里
        for (Object arg : pjp.getArgs()) {
            if (arg instanceof Note n && n.getId() != null) {
                return n.getId();
            }
        }

        // 路径 B：delete 方法 → id 在 URL 参数里
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return null;
        }
        String v = attrs.getRequest().getParameter(idParam);
        if (v == null) {
            return null;
        }
        try {
            return Integer.valueOf(v);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}






