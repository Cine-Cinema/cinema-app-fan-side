package com.cinemaapp.cinema.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import javax.imageio.ImageIO;

@Service
public class QrCodeService {

    public byte[] generateQrCode(UUID reservationId) throws WriterException, IOException {

        QRCodeWriter qrCodeWriter = new QRCodeWriter();

        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.MARGIN, 1);

        BitMatrix bitMatrix = qrCodeWriter.encode(
                reservationId.toString(),
                BarcodeFormat.QR_CODE,
                300,
                300,
                hints
        );

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        ImageIO.write(
                MatrixToImageWriter.toBufferedImage(bitMatrix),
                "PNG",
                outputStream
        );

        return outputStream.toByteArray();
    }
}