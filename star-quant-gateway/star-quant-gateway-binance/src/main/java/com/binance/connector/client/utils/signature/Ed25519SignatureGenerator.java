package com.binance.connector.client.utils.signature;

import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters;
import org.bouncycastle.crypto.signers.Ed25519Signer;
import org.bouncycastle.crypto.util.PrivateKeyFactory;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.io.pem.PemObject;
import org.bouncycastle.util.io.pem.PemReader;

import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Security;
import java.util.Base64;
import java.util.Objects;

public final class Ed25519SignatureGenerator implements SignatureGenerator {

    private final Ed25519PrivateKeyParameters privateKey;

    public Ed25519SignatureGenerator(String privateKey) throws IOException {
        if (Objects.isNull(privateKey) || privateKey.isEmpty()) {
            throw new IllegalArgumentException("privateKey must not be empty.");
        }
        Security.addProvider(new BouncyCastleProvider());
        PemReader pemReader = new PemReader(new FileReader(privateKey));
        PemObject pemObject = pemReader.readPemObject();
        byte[] privateKeyBytes = pemObject.getContent();
        this.privateKey = (Ed25519PrivateKeyParameters) PrivateKeyFactory.createKey(privateKeyBytes);
        pemReader.close();
    }

    public String getSignature(String data) {
        byte[] dataBytes = data.getBytes(StandardCharsets.UTF_8);
        Ed25519Signer signer = new Ed25519Signer();
        signer.init(true, this.privateKey);
        signer.update(dataBytes, 0, dataBytes.length);
        byte[] signatureBytes = signer.generateSignature();
        return Base64.getEncoder().encodeToString(signatureBytes);
    }
}
