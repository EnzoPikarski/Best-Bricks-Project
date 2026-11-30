package com.projeto.Best.Bricks.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Service
public class PixQrService {

    /**
     * Gera payload EMV/BR Code com CRC16-CCITT valido para leitura de QR Code PIX no checkout.
     */
    public String buildDemonstrativePixPayload(String orderNumber, BigDecimal amount) {
        String formattedAmount = amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
        String merchantAccount = tlv("00", "br.gov.bcb.pix")
                + tlv("01", "pix@bestbricks.local")
                + tlv("02", "PEDIDO " + orderNumber);

        StringBuilder payload = new StringBuilder();
        payload.append(tlv("00", "01"));
        payload.append(tlv("26", merchantAccount));
        payload.append(tlv("52", "0000"));
        payload.append(tlv("53", "986"));
        payload.append(tlv("54", formattedAmount));
        payload.append(tlv("58", "BR"));
        payload.append(tlv("59", "BEST BRICKS"));
        payload.append(tlv("60", "SAO PAULO"));
        payload.append(tlv("62", tlv("05", orderNumber.replaceAll("[^A-Za-z0-9]", ""))));
        payload.append("6304");
        payload.append(crc16Ccitt(payload.toString()));
        return payload.toString();
    }

    public String generateQrCodeBase64DataUri(String content, int sizePx) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    sizePx,
                    sizePx,
                    Map.of(EncodeHintType.CHARACTER_SET, "UTF-8", EncodeHintType.MARGIN, 1)
            );
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception ex) {
            throw new IllegalStateException("Não foi possível gerar a imagem do QR Code PIX.", ex);
        }
    }

    private String tlv(String id, String value) {
        String len = String.format("%02d", value.length());
        return id + len + value;
    }

    private String crc16Ccitt(String input) {
        int crc = 0xFFFF;
        byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
        for (byte b : bytes) {
            crc ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) {
                if ((crc & 0x8000) != 0) {
                    crc = (crc << 1) ^ 0x1021;
                } else {
                    crc <<= 1;
                }
            }
        }
        return String.format("%04X", crc & 0xFFFF);
    }
}
