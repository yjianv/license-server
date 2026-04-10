package com.clovsoft.license.service;

import com.clovsoft.license.helper.MatrixToImageWriter;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFPatriarch;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Hashtable;
import java.util.List;

/**
 * Created by Jesse on 2014/11/15.
 */
@Service
public class QRCodeService {
    Logger logger = LoggerFactory.getLogger(Runtime.class);

    private final Integer QRCodeWidth = 300;
    private final Integer QRCodeHeight = 300;
    private final Integer QRCodeMargin = 1;
    private final String QRCodeCharacter = "utf-8";
    private final String QRCodeFormat = "png";

    private final Integer ColumnCount = 5;
    private final Integer ColumnWidth = 8000;
    private final Short ColumnHeight = 3200;

    public void generateXsl(String fileName, List<String> rcodes) {
        Workbook wb = new HSSFWorkbook();
        Sheet sheet = wb.createSheet("QRCode");

        // 设置列宽
        for (int i = 0; i < ColumnCount; i++) {
            sheet.setColumnWidth(i, ColumnWidth);
        }
        CellStyle cellStyle = wb.createCellStyle();
        cellStyle.setAlignment(HorizontalAlignment.CENTER);

        int cIndex = 0;
        Integer rowCount = (int) Math.ceil(rcodes.size() / (double) ColumnCount);
        for (int i = 0; i < rowCount * 2; i++) {
            Row row = sheet.createRow((short) i);
            if (i % 2 == 0) {
                row.setHeight(ColumnHeight);
            }
            for (int j = 0; j < ColumnCount; j++) {
                Cell cell = row.createCell(j);
                if (i % 2 == 1) {
                    if (cIndex < rcodes.size()) {
                        cell.setCellValue(rcodes.get(cIndex));
                        cell.setCellStyle(cellStyle);
                    }
                    cIndex++;
                }
            }
        }

        for (int i = 0; i < rcodes.size(); i++) {
            int row = (int) Math.ceil(i / ColumnCount);
            int col = i % ColumnCount;

            logger.info("row:" + row + " col:" + col);

            BufferedImage bufferedImage = toBufferedImage(rcodes.get(i));
            ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream();
            try {
                ImageIO.write(bufferedImage, "png", byteArrayOut);
            } catch (IOException e) {
                e.printStackTrace();
            }

            HSSFPatriarch patri = (HSSFPatriarch) sheet.createDrawingPatriarch();
            HSSFClientAnchor anchor = new HSSFClientAnchor(100, 15, 923, 240, (short) col, row * 2, (short) col, row * 2);
            patri.createPicture(anchor, wb.addPicture(byteArrayOut.toByteArray(), HSSFWorkbook.PICTURE_TYPE_PNG));
            bufferedImage.flush();
        }

        try {
            FileOutputStream fileOut = new FileOutputStream(fileName);
            wb.write(fileOut);
            fileOut.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public BufferedImage toBufferedImage(String text) {
        Hashtable hints = new Hashtable();
        hints.put(EncodeHintType.CHARACTER_SET, QRCodeCharacter);
        hints.put(EncodeHintType.MARGIN, QRCodeMargin);
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.L);

        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, QRCodeWidth, QRCodeHeight, hints);
            return MatrixToImageWriter.toBufferedImage(bitMatrix);
        } catch (WriterException e) {
            e.printStackTrace();
        }

        return null;
    }

}
