package com.mastercard.mcs.securecardonfile_reference_app.service;

import java.io.File;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.ResourceUtils;

import com.mastercard.developer.encryption.EncryptionException;
import com.mastercard.developer.encryption.JweConfig;
import com.mastercard.developer.encryption.JweConfigBuilder;
import com.mastercard.developer.interceptors.OkHttpOAuth1Interceptor;
import com.mastercard.developer.utils.AuthenticationUtils;
import com.mastercard.developer.utils.EncryptionUtils;

import okhttp3.OkHttpClient;

@Service
public class MasterCardCommonService {

    private static final Logger LOGGER = LoggerFactory.getLogger(MasterCardCommonService.class);

    public static final String ENCRYPTED_PAYLOAD = "encryptedPayload";

    @Value("${production}")
    public boolean production;

    @Value("${signing.consumerKey}")
    public String consumerKey;

    @Value("${signing.pkcs12KeyFile}")
    public String pkcs12KeyFile;

    @Value("${signing.keyAlias}")
    public String signingKeyAlias;

    @Value("${signing.keyPassword}")
    public String signingKeyPassword;

    @Value("${mastercard.encryption.pkcs12KeyFile:defaultValue}")
	public String mastercardEncryptionPkcs12KeyFile;

	@Value("${mastercard.encryption.keyAlias:defaultValue}")
	public String mastercardEncryptionKeyAlias;

	@Value("${mastercard.encryption.keyPassword:defaultValue}")
	public String mastercardEncryptionKeyPassword;

    @Value("${mastercard.api.base-url.production}")
    public String productionBaseUrl;

    @Value("${mastercard.api.base-url.sandbox}")
    public String sandboxBaseUrl;

    private JweConfig decryptionConfig;

    PrivateKey getSigningKey() throws IOException, GeneralSecurityException {
        File signingKey = ResourceUtils.getFile(ResourceUtils.CLASSPATH_URL_PREFIX + pkcs12KeyFile);
        LOGGER.debug("Loading signing key from: {}", signingKey.getAbsolutePath());

        return AuthenticationUtils.loadSigningKey(signingKey.getPath(), signingKeyAlias, signingKeyPassword);
    }

    public com.mcs.securecardonfile.merchantregistration.invoker.ApiClient getMerchantRegistrationApiClient()
            throws IOException, GeneralSecurityException {
        String basePath = production ? productionBaseUrl : sandboxBaseUrl;

        com.mcs.securecardonfile.merchantregistration.invoker.ApiClient apiClient = new com.mcs.securecardonfile.merchantregistration.invoker.ApiClient();
        apiClient.setBasePath(basePath + "/src/onboarding");
        apiClient.setDebugging(true);

        OkHttpClient client = apiClient.getHttpClient()
                .newBuilder()
                .addInterceptor(new OkHttpOAuth1Interceptor(consumerKey, getSigningKey()))
                .build();

        apiClient.setHttpClient(client);

        return apiClient;
    }

    public com.mcs.securecardonfile.checkoutcard.invoker.ApiClient getCardApiClient()
            throws IOException, GeneralSecurityException {
        String basePath = production ? productionBaseUrl : sandboxBaseUrl;

        com.mcs.securecardonfile.checkoutcard.invoker.ApiClient apiClient = new com.mcs.securecardonfile.checkoutcard.invoker.ApiClient();
        apiClient.setBasePath(basePath + "/src/api/digital/payments");
        apiClient.setDebugging(true);

        OkHttpClient client = apiClient.getHttpClient()
                .newBuilder()
                .addInterceptor(new OkHttpOAuth1Interceptor(consumerKey, getSigningKey()))
                .build();
        apiClient.setHttpClient(client);

        return apiClient;
    }

    public com.mcs.securecardonfile.checkout.invoker.ApiClient getCheckoutApiClient()
            throws IOException, GeneralSecurityException {
        String basePath = production ? productionBaseUrl : sandboxBaseUrl;

        com.mcs.securecardonfile.checkout.invoker.ApiClient apiClient = new com.mcs.securecardonfile.checkout.invoker.ApiClient();
        apiClient.setBasePath(basePath + "/src/api/digital/payments");
        apiClient.setDebugging(true);

        OkHttpClient client = apiClient.getHttpClient().newBuilder()
                .addInterceptor(new OkHttpOAuth1Interceptor(consumerKey, getSigningKey()))
                .build();

        apiClient.setHttpClient(client);

        return apiClient;
    }

    public JweConfig getDecryptionConfig() throws GeneralSecurityException, IOException, EncryptionException {
        if (ObjectUtils.isEmpty(decryptionConfig)) {
            File decryptionCert = ResourceUtils.getFile("classpath:" + mastercardEncryptionPkcs12KeyFile); // .p12 file
            PrivateKey decryptionKey = EncryptionUtils.loadDecryptionKey(decryptionCert.getPath(),
                    mastercardEncryptionKeyAlias, mastercardEncryptionKeyPassword);
            decryptionConfig = JweConfigBuilder.aJweEncryptionConfig()
                    .withEncryptionPath("undefined", "undefined")
                    .withDecryptionKey(decryptionKey)
                    .withDecryptionPath("$.encryptedPayload", "$")
                    .withEncryptedValueFieldName(ENCRYPTED_PAYLOAD)
                    .build();
        }

        return decryptionConfig;
    }
}
