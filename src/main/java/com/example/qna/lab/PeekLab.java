package com.example.qna.lab;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * 손님과 서버 사이에 서서, 지나가는 글자를 화면에 찍고 그대로 전달합니다.
 * 9090 으로 온 것은 8080(HTTP)으로, 9443 으로 온 것은 8443(HTTPS)으로 넘깁니다.
 * 내 컴퓨터에서 내가 보낸 요청만 봅니다.
 */
public class PeekLab {

    public static void main(String[] args) {
        new Thread(() -> listen(9090, 8080)).start();
        new Thread(() -> listen(9443, 8443)).start();
    }

    // from 포트에서 손님을 기다리다가, 손님이 오면 to 포트의 서버에 대신 연결합니다.
    private static void listen(int from, int to) {
        try (ServerSocket door = new ServerSocket(from)) {
            print("기다립니다: " + from + " → " + to);
            while (true) {
                Socket guest = door.accept();
                connect(guest, to);
            }
        } catch (IOException e) {
            print("포트 " + from + " 을 열지 못했습니다: " + e.getMessage());
        }
    }

    private static void connect(Socket guest, int to) throws IOException {
        try {
            Socket server = new Socket("localhost", to);
            new Thread(() -> pass("손님 → 서버", guest, server)).start();
            new Thread(() -> pass("서버 → 손님", server, guest)).start();
        } catch (IOException e) {
            print(to + " 포트의 서버에 연결하지 못했습니다. 서버가 켜져 있는지 봅니다");
            guest.close();
        }
    }

    // 한쪽에서 읽은 것을 화면에 찍고, 바꾸지 않고 다른 쪽에 씁니다.
    private static void pass(String direction, Socket from, Socket to) {
        try (from; to) {
            InputStream in = from.getInputStream();
            OutputStream out = to.getOutputStream();
            byte[] buffer = new byte[8192];
            int length;
            while ((length = in.read(buffer)) != -1) {
                print("── " + direction + " (" + length + "바이트)\n" + readable(buffer, length));
                out.write(buffer, 0, length);
                out.flush();
            }
        } catch (IOException e) {
            // 한쪽이 연결을 끊으면 여기로 옵니다. 엿보기는 끝났으므로 할 일이 없습니다.
        }
    }

    // 사람이 읽을 수 있는 글자는 그대로, 읽을 수 없는 값은 점으로 바꿉니다. 길면 앞부분만 보입니다.
    private static String readable(byte[] buffer, int length) {
        String text = new String(buffer, 0, length, StandardCharsets.UTF_8)
                .replace("\r", "")
                .replaceAll("[^\\x20-\\x7E가-힣\\n]", ".");
        return text.length() > 600 ? text.substring(0, 600) + " …" : text;
    }

    private static synchronized void print(String message) {
        System.out.println(message);
    }
}
