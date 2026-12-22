package com.example.qna.lab;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * HTTPS 가 쓰는 도구 네 가지를 하나씩 돌려 봅니다.
 * 키를 실행할 때마다 새로 만들므로, 화면에 찍히는 16진수 값은 실행할 때마다 다릅니다(해시만 늘 같습니다).
 */
public class CryptoLab {

    public static void main(String[] args) throws GeneralSecurityException {
        symmetric();
        keyAgreement();
        signature();
        hash();
    }

    // 1. 대칭 키: 잠글 때와 열 때 같은 키를 씁니다.
    private static void symmetric() throws GeneralSecurityException {
        System.out.println("[1] 대칭 키 (AES)");
        SecretKey key = KeyGenerator.getInstance("AES").generateKey();
        byte[] nonce = new byte[12];
        new SecureRandom().nextBytes(nonce);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, nonce));
        byte[] locked = cipher.doFinal(bytes("password=pass1234"));
        System.out.println("    잠근 글: " + hex(locked));

        cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, nonce));
        System.out.println("    같은 키로 연 글: " + new String(cipher.doFinal(locked), StandardCharsets.UTF_8));
    }

    // 2. 키 합의: 공개 키만 주고받아도 두 사람이 같은 비밀 값을 얻습니다.
    private static void keyAgreement() throws GeneralSecurityException {
        System.out.println("[2] 키 합의 (X25519)");
        KeyPairGenerator generator = KeyPairGenerator.getInstance("X25519");
        KeyPair guest = generator.generateKeyPair();
        KeyPair server = generator.generateKeyPair();

        System.out.println("    손님이 구한 값: " + agree(guest.getPrivate(), server.getPublic()));
        System.out.println("    서버가 구한 값: " + agree(server.getPrivate(), guest.getPublic()));
    }

    private static String agree(PrivateKey mine, PublicKey theirs) throws GeneralSecurityException {
        KeyAgreement agreement = KeyAgreement.getInstance("X25519");
        agreement.init(mine);
        agreement.doPhase(theirs, true);
        return hex(agreement.generateSecret());
    }

    // 3. 전자 서명: 개인 키로 서명하고, 공개 키로 확인합니다.
    private static void signature() throws GeneralSecurityException {
        System.out.println("[3] 전자 서명 (Ed25519)");
        KeyPair owner = KeyPairGenerator.getInstance("Ed25519").generateKeyPair();

        Signature signer = Signature.getInstance("Ed25519");
        signer.initSign(owner.getPrivate());
        signer.update(bytes("localhost"));
        byte[] signed = signer.sign();

        System.out.println("    서명한 글 그대로: " + verify(owner.getPublic(), "localhost", signed));
        System.out.println("    글을 바꾸면: " + verify(owner.getPublic(), "evil.com", signed));
    }

    private static boolean verify(PublicKey key, String text, byte[] signed) throws GeneralSecurityException {
        Signature verifier = Signature.getInstance("Ed25519");
        verifier.initVerify(key);
        verifier.update(bytes(text));
        return verifier.verify(signed);
    }

    // 4. 해시: 글이 한 글자만 달라도 전혀 다른 값이 나오고, 값에서 글을 되돌릴 수 없습니다.
    private static void hash() throws GeneralSecurityException {
        System.out.println("[4] 해시 (SHA-256)");
        System.out.println("    pass1234 → " + sha256("pass1234"));
        System.out.println("    pass1235 → " + sha256("pass1235"));
    }

    private static String sha256(String text) throws GeneralSecurityException {
        return hex(MessageDigest.getInstance("SHA-256").digest(bytes(text)));
    }

    private static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static String hex(byte[] value) {
        return HexFormat.of().formatHex(value);
    }
}
