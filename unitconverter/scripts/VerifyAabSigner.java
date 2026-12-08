import java.io.*;
import java.security.*;
import java.util.*;
import java.util.jar.*;
import java.util.regex.Pattern;
class VerifyAabSigner {
  public static void main(String[] args) throws Exception {
    if (args.length != 1) throw new IllegalArgumentException("One artifact required");
    Pattern metadata = Pattern.compile("META-INF/(MANIFEST\\.MF|[^/]+\\.(SF|RSA|DSA|EC)|SIG-[^/]+)", Pattern.CASE_INSENSITIVE);
    String expected = null;
    int count = 0;
    Set<String> seen = new HashSet<>();
    try (JarFile jar = new JarFile(new File(args[0]), true)) {
      var entries = jar.entries();
      while(entries.hasMoreElements()) {
        JarEntry entry=entries.nextElement();
        if(!seen.add(entry.getName())) throw new SecurityException("Duplicate entry");
        if(entry.isDirectory() || metadata.matcher(entry.getName()).matches()) continue;
        try (InputStream in=jar.getInputStream(entry)) { in.transferTo(OutputStream.nullOutputStream()); }
        CodeSigner[] signers=entry.getCodeSigners();
        if(signers==null || signers.length!=1) throw new SecurityException("Unsigned or multiple-signer entry: "+entry.getName());
        byte[] leaf=signers[0].getSignerCertPath().getCertificates().get(0).getEncoded();
        String cert=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(leaf));
        if(expected==null) expected=cert;
        else if(!expected.equals(cert)) throw new SecurityException("Inconsistent signer");
        count++;
      }
    }
    if(count==0 || expected==null) throw new SecurityException("No signed payload");
    System.out.println(expected);
  }
}
