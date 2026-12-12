package io.technovalabsx.novaorbit;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPairGenerator;
import java.security.KeyPair;
import java.security.MessageDigest;
import java.security.Signature;
import java.util.Arrays;
import java.util.stream.Stream;

public final class VerifiedPackageStagingSmoke {
    public static void main(String[] args)throws Exception{
        Path root=Files.createTempDirectory("orbit-stage-").toRealPath();
        byte[] good="Nova Orbit package fixture".getBytes(StandardCharsets.US_ASCII);
        StringBuilder sha=new StringBuilder();
        for(byte b:MessageDigest.getInstance("SHA-256").digest(good))sha.append(String.format("%02x",b&255));
        String catalog="nova-pkg-v1\nruntime=android-arm64-v8a\nfixture\t1\t"+good.length+"\t"+sha+"\n";
        KeyPairGenerator keygen=KeyPairGenerator.getInstance("RSA");
        keygen.initialize(2048);
        KeyPair pair=keygen.generateKeyPair();
        Signature signer=Signature.getInstance("SHA256withRSA");
        signer.initSign(pair.getPrivate());
        byte[] payload=catalog.getBytes(StandardCharsets.US_ASCII);
        signer.update(payload);
        SignedPackageCatalog parsed=SignedPackageCatalog.verify(payload,signer.sign(),pair.getPublic(),"android-arm64-v8a");
        SignedPackageCatalog.Entry entry=parsed.entry("fixture");
        byte[] bad=good.clone();bad[0]^=1;
        try {
            try{VerifiedPackageStaging.stage(root,entry,new ByteArrayInputStream(bad));throw new AssertionError("Bad payload accepted");}
            catch(IOException expected){}
            try(Stream<Path> files=Files.list(root)){if(files.findAny().isPresent())throw new AssertionError("Bad stage persisted");}
            Path first=VerifiedPackageStaging.stage(root,entry,new ByteArrayInputStream(good));
            Path second=VerifiedPackageStaging.stage(root,entry,new ByteArrayInputStream(good));
            if(first.equals(second)||Files.isExecutable(first)||!Arrays.equals(Files.readAllBytes(first),good))
                throw new AssertionError("Incorrect staged package");
            try(Stream<Path> files=Files.list(root)){if(files.anyMatch(p->p.getFileName().toString().startsWith(".incoming-")))
                throw new AssertionError("Temporary artifact left behind");}
            System.out.println("PASS host fixture: signed payload staged atomically, corrupt bytes cleaned, no executable installed");
        }finally{
            try(Stream<Path> files=Files.list(root)){
                for(Path path:(Iterable<Path>)files::iterator)Files.delete(path);
            }
            Files.delete(root);
        }
    }
}
