import java.util.HashMap;
import java.util.Map;

/**
 * 零依赖最小演示：浏览器参数、拦截器便签、切面读取是怎么串起来的。
 * 运行方式：java Demo.java
 */
public class Demo {

    // 模拟数据库：笔记 id -> 作者 id。3 号笔记是 1 号用户写的
    static final Map<Integer, Integer> NOTES = new HashMap<>();

    static {
        NOTES.put(3, 1);
    }

    /** 模拟 request：一张纸，上面有两个互不相关的格子 */
    static class MockRequest {
        // 客人（浏览器）从网页带进来的
        private final Map<String, String> parameters = new HashMap<>();
        // 自己人（服务器内部）贴上去的
        private final Map<String, Object> attributes = new HashMap<>();

        void setParameter(String k, String v) {
            parameters.put(k, v);
        }

        String getParameter(String k) {
            return parameters.get(k);
        }

        void setAttribute(String k, Object v) {
            attributes.put(k, v);
        }

        Object getAttribute(String k) {
            return attributes.get(k);
        }
    }

    /** 模拟 Spring 的 RequestContextHolder：当前线程的私有抽屉 */
    static class RequestContextHolder {
        private static final ThreadLocal<MockRequest> DRAWER = new ThreadLocal<>();

        static void set(MockRequest r) {
            DRAWER.set(r);
        }

        static MockRequest get() {
            return DRAWER.get();
        }

        static void clear() {
            DRAWER.remove();
        }
    }

    static class LoginInterceptor {
        void preHandle(MockRequest request, int loginUserId) {
            request.setAttribute("userId", loginUserId);
            System.out.println("[拦截器] 登录通过 → setAttribute(\"userId\", " + loginUserId + ") 贴便签");
            System.out.println("[拦截器] 我手里这张纸编号 = " + System.identityHashCode(request));
        }
    }

    static class NoteOwnerAspect {
        void check() {
            MockRequest request = RequestContextHolder.get();
            System.out.println("[切面] RequestContextHolder 从线程抽屉取出 request");
            System.out.println("[切面] 我拿到这张纸编号 = " + System.identityHashCode(request));

            int userId = (int) request.getAttribute("userId");
            String noteIdStr = request.getParameter("id");
            System.out.println("[切面] getAttribute(\"userId\") = " + userId + "   ← 服务器自己贴的");
            System.out.println("[切面] getParameter(\"id\") = " + noteIdStr + "   ← 网页 URL 带来的");

            int authorId = NOTES.get(Integer.parseInt(noteIdStr));
            if (authorId != userId) {
                System.out.println("[切面] 作者是 " + authorId + "，当前用户是 " + userId + " → 越权，拦下！");
                throw new RuntimeException("只能改自己的笔记");
            }
            System.out.println("[切面] 作者就是本人 → 放行");
        }
    }

    static class NoteController {
        void delete() {
            System.out.println("[Controller] 真正执行：删除笔记 id=3");
        }
    }

    public static void main(String[] args) {
        run(1); // 本人来删，应该通过
        run(2); // 别人来删，应该被拦
    }

    static void run(int loginUserId) {
        System.out.println("===== 请求开始：/delete?id=3（当前登录用户 " + loginUserId + "）=====");

        // ① 浏览器发请求，URL 里带 id
        MockRequest request = new MockRequest();
        request.setParameter("id", "3");
        System.out.println("[浏览器] URL 带参数 id=3");

        // ② 框架把 request 放进当前线程的抽屉（真实 Spring 由 FrameworkServlet 完成）
        RequestContextHolder.set(request);

        try {
            // ③ 拦截器先跑，贴便签
            new LoginInterceptor().preHandle(request, loginUserId);

            // ④ 切面拦下目标方法，从线程抽屉里取同一个 request
            new NoteOwnerAspect().check();

            // ⑤ 全通过，Controller 才执行
            new NoteController().delete();
        } catch (RuntimeException e) {
            System.out.println("[全局异常处理] " + e.getMessage() + " → Controller 没有执行");
        } finally {
            // ⑥ 请求结束，框架清空抽屉
            RequestContextHolder.clear();
            System.out.println("===== 请求结束：线程抽屉已清空 =====");
        }
        System.out.println();
    }
}
