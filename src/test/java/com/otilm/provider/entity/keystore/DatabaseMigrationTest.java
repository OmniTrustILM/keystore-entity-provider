package com.otilm.provider.entity.keystore;

import com.otilm.core.util.DatabaseMigrationUtils;
import com.otilm.provider.entity.keystore.enums.JavaMigrationChecksums;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Simple tests for calculating checksums and validating the migration scripts integrity.
 */
public class DatabaseMigrationTest {

    /** Checksum that databases migrated by an earlier release have stored. It must never change. */
    private static final int PUBLISHED_CHECKSUM = 349471228;

    /** Checksum of the current source. Record a new value here after a deliberate edit of the migration. */
    private static final int SOURCE_CHECKSUM = 324311347;

    @Test
    void publishedChecksumStaysTheSame() {
        Assertions
                .assertEquals(PUBLISHED_CHECKSUM,
                        JavaMigrationChecksums.V202211031300__AttributeV2Changes.getChecksum());
    }

    @Test
    void migrationSourceMatchesTheRecordedChecksum() {
        int checksum = DatabaseMigrationUtils
                .calculateChecksum("src/main/java/db/migration/V202211031300__AttributeV2Changes.java");

        Assertions.assertEquals(SOURCE_CHECKSUM, checksum);
    }

}
