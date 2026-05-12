package com.metoo.sqlite.manager.utils.jx;

import com.metoo.sqlite.entity.Sysconfig;
import com.metoo.sqlite.service.ISysconfigService;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.crypto.BufferedBlockCipher;
import org.bouncycastle.crypto.InvalidCipherTextException;
import org.bouncycastle.crypto.engines.SM4Engine;
import org.bouncycastle.crypto.modes.CBCBlockCipher;
import org.bouncycastle.crypto.paddings.PaddedBufferedBlockCipher;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.params.ParametersWithIV;
import org.bouncycastle.util.encoders.Hex;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;

/**
 * SM4是一种对称加密算法，也称为国密算法，由中国国家密码管理局设计。
 * 它是一种轻量级块密码算法，适用于多种加密场景，包括数据传输和存储安全等。
 * SM4算法具有高效、安全等特点，适合于在各种软硬件环境中使用
 *
 * 实现步骤：
 * 1，导入相应的加密库，比如Bouncy Castle。
 * 2，创建一个SM4加密/解密的实例。
 * 3，设置密钥和初始化向量（IV）。
 * 4，使用实例进行数据加密和解密操作
 *
 * 使用Bouncy Castle库来实现SM4加密算法。
 * 使用了128位的密钥和初始化向量（IV）。
 * 使用CBC模式进行加密，并且采用了填充方式（PaddedBufferedBlockCipher）来处理数据块大小不足的情况
 */
@Slf4j
@Component
public class EncrypUtils {

    private static ISysconfigService sysconfigService;

    @Autowired
    private ISysconfigService service;

    @PostConstruct
    public void init() {
        sysconfigService = service;
    }

    //    // 128位密钥
////    private static byte[] keyHex = Hex.decode("8521479630bacefc9517463820aaffef");
////    // 128位初始化向量
////    private static byte[] ivHex = Hex.decode("badefc96374185207abcdef357984610");

//    private static String keyHex = "3451276098bacefc7723456789aaffef";
//    private static String ivHex = "badefc33214568704abcdef564980721";

    /**
     * 自动从数据库获取密钥进行加密
     */
    public static String encrypt(String plainText) {
        String keyHex = getValueByKey("key-hex");
        String ivHex = getValueByKey("iv-hex");
        return encrypt(keyHex, ivHex, plainText);
    }

    /**
     * 自动从数据库获取密钥进行解密
     */
    public static String decrypt(String encryptedText) {
        String keyHex = getValueByKey("key-hex");
        String ivHex = getValueByKey("iv-hex");
        return decrypt(keyHex, ivHex, encryptedText);
    }

    public static String encrypt(String keyHex, String ivHex, String plainText) {
        try {
            byte[] keyBytes = Hex.decode(keyHex);
            byte[] ivBytes = Hex.decode(ivHex);
            byte[] input = plainText.getBytes(StandardCharsets.UTF_8);

            BufferedBlockCipher cipher = getCipher(true, keyBytes, ivBytes);
            byte[] output = new byte[cipher.getOutputSize(input.length)];
            int len = cipher.processBytes(input, 0, input.length, output, 0);
            int finalLen = cipher.doFinal(output, len);
            byte[] actualOutput = new byte[len + finalLen];
            System.arraycopy(output, 0, actualOutput, 0, len + finalLen);

            return Hex.toHexString(actualOutput).toUpperCase();
        } catch (Exception e) {
            log.error("SM4加密失败: {}", e.getMessage());
            throw new RuntimeException("Encryption failed", e);
        }
    }

    public static String decrypt(String keyHex, String ivHex, String encryptedText) {
        try {
            byte[] keyBytes = Hex.decode(keyHex);
            byte[] ivBytes = Hex.decode(ivHex);
            byte[] input = Hex.decode(encryptedText);

            BufferedBlockCipher cipher = getCipher(false, keyBytes, ivBytes);
            byte[] output = new byte[cipher.getOutputSize(input.length)];
            int len = cipher.processBytes(input, 0, input.length, output, 0);
            int finalLen = cipher.doFinal(output, len);
            return new String(output, 0, len + finalLen, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("SM4解密失败: {}", e.getMessage());
            throw new RuntimeException("Decryption failed", e);
        }
    }

    private static BufferedBlockCipher getCipher(boolean forEncryption, byte[] key, byte[] iv) {
        SM4Engine engine = new SM4Engine();
        // CBC 模式 + PKCS7 填充 (Bouncy Castle 默认使用 PKCS7)
        PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(new CBCBlockCipher(engine));
        cipher.init(forEncryption, new ParametersWithIV(new KeyParameter(key), iv));
        return cipher;
    }

    private static String getValueByKey(String key) {
        if (sysconfigService == null) {
            throw new RuntimeException("EncrypUtils未初始化，sysconfigService为null");
        }
        Sysconfig sysconfig = sysconfigService.getByKey(key);
        if (sysconfig == null || sysconfig.getConfigValue() == null || sysconfig.getConfigValue().isEmpty()) {
            log.error("系统配置项 {} 缺失", key);
            throw new RuntimeException("系统配置密钥为空");
        }
        return sysconfig.getConfigValue();
    }

}