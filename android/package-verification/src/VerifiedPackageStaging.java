package io.technovalabsx.novaorbit;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.channels.FileChannel;
import java.nio.channels.Channels;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermissions;

/** Stages authenticated package bytes. Does not unpack, install, or execute them. */
final class VerifiedPackageStaging {
    private VerifiedPackageStaging() {}

    static Path stage(Path privateDirectory, SignedPackageCatalog.Entry entry, InputStream body)
        throws IOException, GeneralSecurityException {
        if(entry==null||body==null)throw new IOException("Unknown package or no package data");
        Path root=privateDirectory.toAbsolutePath().normalize();
        if(!Files.isDirectory(root,LinkOption.NOFOLLOW_LINKS)||!root.equals(root.toRealPath()))
            throw new IOException("Invalid package staging directory");
        Path incoming=Files.createTempFile(root,".incoming-",".data",
            PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
        try {
            try(FileChannel file=FileChannel.open(incoming,StandardOpenOption.WRITE)){
                entry.verifyTo(body,Channels.newOutputStream(file));
                file.force(true);
            }
            Path verified=root.resolve(incoming.getFileName().toString().replace(".incoming-","ready-"));
            // Same-directory hard link exposes a complete verified file, never overwriting.
            // No extracted or executable files are placed in Android's writable app folder.
            Files.createLink(verified,incoming);
            return verified;
        } finally {
            Files.deleteIfExists(incoming);
        }
    }
}
