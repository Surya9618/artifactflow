package com.packageimport.backend.source;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.packageimport.backend.config.ApplicationProperties;
import com.packageimport.backend.dto.SourceRequest;
import com.packageimport.backend.exception.BadRequestException;
import com.packageimport.backend.model.ResolvedPackageFile;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

@Component
public class SftpPackageSourceAdapter implements PackageSourceAdapter {

    private final ApplicationProperties properties;

    public SftpPackageSourceAdapter(ApplicationProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean supports(String sourceType) {
        return "sftp".equalsIgnoreCase(sourceType);
    }

    @Override
    public ResolvedPackageFile resolvePackage(SourceRequest sourceRequest) {
        validate(sourceRequest);

        Path tempDir = Path.of(properties.getStorage().getTempDir()).toAbsolutePath().normalize();
        String fileName = sourceRequest.getFileName() != null && !sourceRequest.getFileName().isBlank()
                ? sourceRequest.getFileName()
                : Path.of(sourceRequest.getRemotePath()).getFileName().toString();
        Path targetFile = tempDir.resolve(System.currentTimeMillis() + "-" + fileName);

        try {
            Files.createDirectories(tempDir);
            downloadFromSftp(sourceRequest, targetFile);
            return new ResolvedPackageFile(
                    targetFile,
                    fileName,
                    true,
                    Map.of(
                            "type", "sftp",
                            "host", sourceRequest.getHost(),
                            "port", sourceRequest.getPort() == null ? 22 : sourceRequest.getPort(),
                            "remotePath", sourceRequest.getRemotePath()
                    )
            );
        } catch (Exception e) {
            throw new IllegalStateException("Failed to download package from SFTP.", e);
        }
    }

    private void downloadFromSftp(SourceRequest sourceRequest, Path targetFile) throws JSchException, com.jcraft.jsch.SftpException {
        JSch jsch = new JSch();
        if (sourceRequest.getPrivateKeyPath() != null && !sourceRequest.getPrivateKeyPath().isBlank()) {
            jsch.addIdentity(sourceRequest.getPrivateKeyPath());
        }

        Session session = jsch.getSession(
                sourceRequest.getUsername(),
                sourceRequest.getHost(),
                sourceRequest.getPort() == null ? 22 : sourceRequest.getPort()
        );

        if (sourceRequest.getPassword() != null && !sourceRequest.getPassword().isBlank()) {
            session.setPassword(sourceRequest.getPassword());
        }

        Properties sessionConfig = new Properties();
        if (properties.getSftp().isAllowUnknownHosts()) {
            sessionConfig.put("StrictHostKeyChecking", "no");
        }
        session.setConfig(sessionConfig);

        ChannelSftp channel = null;
        try {
            session.connect(10000);
            channel = (ChannelSftp) session.openChannel("sftp");
            channel.connect(10000);
            channel.get(sourceRequest.getRemotePath(), targetFile.toString());
        } finally {
            if (channel != null && channel.isConnected()) {
                channel.disconnect();
            }
            if (session.isConnected()) {
                session.disconnect();
            }
        }
    }

    private void validate(SourceRequest sourceRequest) {
        if (sourceRequest == null) {
            throw new BadRequestException("sftp source configuration is required.");
        }
        if (sourceRequest.getHost() == null || sourceRequest.getHost().isBlank()) {
            throw new BadRequestException("sftp source requires source.host.");
        }
        if (sourceRequest.getUsername() == null || sourceRequest.getUsername().isBlank()) {
            throw new BadRequestException("sftp source requires source.username.");
        }
        if (sourceRequest.getRemotePath() == null || sourceRequest.getRemotePath().isBlank()) {
            throw new BadRequestException("sftp source requires source.remotePath.");
        }
        boolean hasPassword = sourceRequest.getPassword() != null && !sourceRequest.getPassword().isBlank();
        boolean hasKey = sourceRequest.getPrivateKeyPath() != null && !sourceRequest.getPrivateKeyPath().isBlank();
        if (!hasPassword && !hasKey) {
            throw new BadRequestException("sftp source requires either source.password or source.privateKeyPath.");
        }
        if (hasKey) {
            Path keyPath = Path.of(sourceRequest.getPrivateKeyPath()).toAbsolutePath().normalize();
            if (!Files.exists(keyPath)) {
                throw new BadRequestException("SFTP private key does not exist: " + keyPath);
            }
        }
    }
}
