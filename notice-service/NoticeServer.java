import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

// 다른 팀이 만든 "공지 서비스"라고 칩니다. 스프링도 시큐리티도 없고, JWT 를 확인할 줄 모릅니다.
// 게이트웨이가 헤더에 적어 준 회원 번호만 보고 답합니다.
public class NoticeServer {

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(9000), 0);

        server.createContext("/notices", exchange -> {
            String memberId = exchange.getRequestHeaders().getFirst("X-Member-Id");
            String requestId = exchange.getRequestHeaders().getFirst("X-Request-Id");
            String authorization = exchange.getRequestHeaders().getFirst("Authorization");
            System.out.println("[" + requestId + "] [NoticeServer] " + exchange.getRequestURI()
                    + " 회원 번호 " + memberId + ", 출입증 " + (authorization == null ? "없음" : "있음"));

            String body = "{\"memberId\":" + memberId + ",\"notices\":[\"서버 점검 안내\",\"새 기능 안내\"]}\n";
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json;charset=UTF-8");
            exchange.getResponseHeaders().set("X-Powered-By", "NoticeServer/0.1");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });

        server.start();
        System.out.println("[NoticeServer] 9000 포트에서 기다립니다");
    }
}
