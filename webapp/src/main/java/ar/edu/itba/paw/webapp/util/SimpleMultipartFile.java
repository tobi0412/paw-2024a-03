package ar.edu.itba.paw.webapp.util;

import org.springframework.lang.NonNull;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;

public class SimpleMultipartFile implements MultipartFile {
    
    private final String name;
    private final String originalFilename;
    private final String contentType;
    private final byte[] content;
    
    public SimpleMultipartFile(String name, String originalFilename, String contentType, byte[] content) {
        this.name = name;
        this.originalFilename = originalFilename;
        this.contentType = contentType;
        this.content = content;
    }
    
    @Override
    @NonNull
    public String getName() {
        return name;
    }
    
    @Override
    public String getOriginalFilename() {
        return originalFilename;
    }
    
    @Override
    public String getContentType() {
        return contentType;
    }
    
    @Override
    public boolean isEmpty() {
        return content == null || content.length == 0;
    }
    
    @Override
    public long getSize() {
        return content != null ? content.length : 0;
    }
    
    @Override
    @NonNull
    public byte[] getBytes() throws IOException {
        return content != null ? content : new byte[0];
    }
    
    @Override
    @NonNull
    public InputStream getInputStream() throws IOException {
        return new ByteArrayInputStream(content != null ? content : new byte[0]);
    }
    
    @Override
    public void transferTo(@NonNull File dest) throws IOException, IllegalStateException {
        if (content == null) {
            return;
        }
        try (FileOutputStream fos = new FileOutputStream(dest)) {
            fos.write(content);
        }
    }
}
