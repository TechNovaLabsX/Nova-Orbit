package io.technovalabsx.novaorbit;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.interfaces.RSAPublicKey;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Per-ABI trust and integrity layer. Does not extract or execute downloaded content. */
final class SignedPackageCatalog {
    private static final int LIMIT=65536, COUNT=512;
    private static final long MAX_PAYLOAD=256L*1024*1024;
    private static final String SIGNATURE_SCHEME="SHA256withRSA";
    private final Map<String,Entry> entries;
    private SignedPackageCatalog(Map<String,Entry> entries) {
        this.entries=Collections.unmodifiableMap(entries);
    }
    static final class Entry {
        final String name, version;
        final long size;
        private final byte[] digest;
        private Entry(String name,String version,long size,byte[] digest) {
            this.name=name;this.version=version;this.size=size;this.digest=digest;
        }
        // Staging output must NOT be promoted if this method throws.
        void verifyTo(InputStream input,OutputStream staging)throws IOException,GeneralSecurityException {
            long remaining=size;
            MessageDigest sha=MessageDigest.getInstance("SHA-256");
            byte[] buf=new byte[32768];
            while(remaining>0){
                int read=input.read(buf,0,(int)Math.min(remaining,buf.length));
                if(read<=0)throw new IOException("Truncated package payload");
                sha.update(buf,0,read);
                staging.write(buf,0,read);
                remaining-=read;
            }
            if(input.read()!=-1)throw new IOException("Package exceeds signed length");
            if(!MessageDigest.isEqual(digest,sha.digest()))throw new IOException("Package digest does not match");
        }
    }
    Entry entry(String name) { return entries.get(name); }
    static SignedPackageCatalog verify(byte[] catalog,byte[] signature,PublicKey pinnedKey,String expectedRuntime)
        throws IOException,GeneralSecurityException {
        if(catalog==null||signature==null||catalog.length==0||catalog.length>LIMIT
            ||!(pinnedKey instanceof RSAPublicKey))throw new GeneralSecurityException("Invalid catalog envelope");
        int keyBits=((RSAPublicKey)pinnedKey).getModulus().bitLength();
        if(keyBits<2048||keyBits>4096||signature.length!=(keyBits+7)/8)
            throw new GeneralSecurityException("Invalid signing key or signature size");
        byte[] signed=catalog.clone();
        Signature verifier=Signature.getInstance(SIGNATURE_SCHEME);
        verifier.initVerify(pinnedKey);
        verifier.update(signed);
        if(!verifier.verify(signature.clone()))throw new GeneralSecurityException("Catalog signature rejected");
        String manifest=new String(signed,StandardCharsets.US_ASCII);
        if(!Arrays.equals(signed,manifest.getBytes(StandardCharsets.US_ASCII))||!manifest.endsWith("\n"))
            throw new IOException("Catalog must use canonical ASCII lines");
        String[] lines=manifest.substring(0,manifest.length()-1).split("\n",-1);
        if(!("android-arm64-v8a".equals(expectedRuntime)||"android-x86_64".equals(expectedRuntime))||
           lines.length<3||lines.length>COUNT+2||!"nova-pkg-v1".equals(lines[0])||
           !("runtime="+expectedRuntime).equals(lines[1]))
            throw new IOException("Wrong catalog format or runtime");
        Map<String,Entry> entries=new LinkedHashMap<>();
        for(int i=2;i<lines.length;i++){
            String[] f=lines[i].split("\t",-1);
            if(f.length!=4||!f[0].matches("[a-z0-9][a-z0-9_-]{0,63}")||
                !f[1].matches("[0-9][A-Za-z0-9.+_-]{0,63}")||
                !f[2].matches("[1-9][0-9]{0,8}")||!f[3].matches("[a-f0-9]{64}"))
                throw new IOException("Invalid signed package entry");
            long size=Long.parseLong(f[2]);
            if(size>MAX_PAYLOAD||entries.containsKey(f[0]))throw new IOException("Duplicate or oversized package");
            byte[] digest=new byte[32];
            for(int b=0;b<digest.length;b++)digest[b]=(byte)Integer.parseInt(f[3].substring(2*b,2*b+2),16);
            entries.put(f[0],new Entry(f[0],f[1],size,digest));
        }
        return new SignedPackageCatalog(entries);
    }
}
