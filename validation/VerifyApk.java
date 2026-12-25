import com.android.apksig.ApkVerifier;
import java.io.File;
import java.security.MessageDigest;
import java.security.cert.X509Certificate;
import java.util.HexFormat;

public class VerifyApk {
    public static void main(String[] args) throws Exception {
        ApkVerifier.Result result = new ApkVerifier.Builder(new File(args[0])).build().verify();
        System.out.println("verified=" + result.isVerified());
        System.out.println("v2=" + result.isVerifiedUsingV2Scheme());
        System.out.println("v3=" + result.isVerifiedUsingV3Scheme());
        System.out.println("errors=" + result.getErrors());
        System.out.println("warnings=" + result.getWarnings());
        for (X509Certificate certificate : result.getSignerCertificates()) {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(certificate.getEncoded());
            System.out.println("certificateSha256=" + HexFormat.of().formatHex(hash));
        }
        if (!result.isVerified() || !result.isVerifiedUsingV2Scheme()) {
            throw new IllegalStateException("APK signature verification failed");
        }
    }
}
