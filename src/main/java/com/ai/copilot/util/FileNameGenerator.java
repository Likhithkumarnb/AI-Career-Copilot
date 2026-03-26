package com.ai.copilot.util;

import org.apache.commons.io.FilenameUtils;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class FileNameGenerator {


    public String generateUniqueFileName(String originalFilename) {
        String extension = FilenameUtils.getExtension(originalFilename);
        return UUID.randomUUID() + "." + extension;
    }

    public String convertBytes(long sizeInBytes) {
        double size = sizeInBytes;
        if (size < 1024) {
            return size + " bytes";
        } else if (size < 1048576) {
            return String.format("%.2f" + "KB", size / 1024);
        } else if (size < 1073741824) {
            return String.format("%.2f" + "MB", size / 1048576);
        } else {
            return String.format("%.2f" + "GB", size / 1073741824);
        }
    }

}
