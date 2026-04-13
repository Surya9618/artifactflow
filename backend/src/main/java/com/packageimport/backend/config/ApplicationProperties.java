package com.packageimport.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class ApplicationProperties {

    private String packageEndpointBaseUrl;
    private final NexusProperties nexus = new NexusProperties();
    private final StorageProperties storage = new StorageProperties();
    private final LoggingProperties logging = new LoggingProperties();
    private final SftpProperties sftp = new SftpProperties();
    private final LdapProperties ldap = new LdapProperties();

    public String getPackageEndpointBaseUrl() {
        return packageEndpointBaseUrl;
    }

    public void setPackageEndpointBaseUrl(String packageEndpointBaseUrl) {
        this.packageEndpointBaseUrl = packageEndpointBaseUrl;
    }

    public NexusProperties getNexus() {
        return nexus;
    }

    public StorageProperties getStorage() {
        return storage;
    }

    public LoggingProperties getLogging() {
        return logging;
    }

    public SftpProperties getSftp() {
        return sftp;
    }

    public LdapProperties getLdap() {
        return ldap;
    }

    public static class NexusProperties {
        private String baseUrl;
        private String repository;
        private String username;
        private String password;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getRepository() {
            return repository;
        }

        public void setRepository(String repository) {
            this.repository = repository;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class StorageProperties {
        private String nfsRoot;
        private String tempDir;
        private String registryFile;

        public String getNfsRoot() {
            return nfsRoot;
        }

        public void setNfsRoot(String nfsRoot) {
            this.nfsRoot = nfsRoot;
        }

        public String getTempDir() {
            return tempDir;
        }

        public void setTempDir(String tempDir) {
            this.tempDir = tempDir;
        }

        public String getRegistryFile() {
            return registryFile;
        }

        public void setRegistryFile(String registryFile) {
            this.registryFile = registryFile;
        }
    }

    public static class SftpProperties {
        private boolean allowUnknownHosts = true;

        public boolean isAllowUnknownHosts() {
            return allowUnknownHosts;
        }

        public void setAllowUnknownHosts(boolean allowUnknownHosts) {
            this.allowUnknownHosts = allowUnknownHosts;
        }
    }

    public static class LoggingProperties {
        private String appFile;
        private String importAuditFile;

        public String getAppFile() {
            return appFile;
        }

        public void setAppFile(String appFile) {
            this.appFile = appFile;
        }

        public String getImportAuditFile() {
            return importAuditFile;
        }

        public void setImportAuditFile(String importAuditFile) {
            this.importAuditFile = importAuditFile;
        }
    }

    public static class LdapProperties {
        private boolean enabled;
        private String url;
        private String baseDn;
        private String userDnPatterns;
        private String groupSearchBase;
        private String managerDn;
        private String managerPassword;
        private String userIdAttribute = "uid";
        private String displayNameAttribute = "cn";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getBaseDn() {
            return baseDn;
        }

        public void setBaseDn(String baseDn) {
            this.baseDn = baseDn;
        }

        public String getUserDnPatterns() {
            return userDnPatterns;
        }

        public void setUserDnPatterns(String userDnPatterns) {
            this.userDnPatterns = userDnPatterns;
        }

        public String getGroupSearchBase() {
            return groupSearchBase;
        }

        public void setGroupSearchBase(String groupSearchBase) {
            this.groupSearchBase = groupSearchBase;
        }

        public String getManagerDn() {
            return managerDn;
        }

        public void setManagerDn(String managerDn) {
            this.managerDn = managerDn;
        }

        public String getManagerPassword() {
            return managerPassword;
        }

        public void setManagerPassword(String managerPassword) {
            this.managerPassword = managerPassword;
        }

        public String getUserIdAttribute() {
            return userIdAttribute;
        }

        public void setUserIdAttribute(String userIdAttribute) {
            this.userIdAttribute = userIdAttribute;
        }

        public String getDisplayNameAttribute() {
            return displayNameAttribute;
        }

        public void setDisplayNameAttribute(String displayNameAttribute) {
            this.displayNameAttribute = displayNameAttribute;
        }
    }
}
