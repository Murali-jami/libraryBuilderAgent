package com.xius.librarybuilder.repository;

import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UsageTypeRepository {

    private static final Logger log =
            LoggerFactory.getLogger(UsageTypeRepository.class);

    private final JdbcTemplate jdbcTemplate;

    public List<Long> findUsageBinaryIdsByBalanceCategory(String balanceCategory) {

        log.debug("Fetching usage binary ids. balanceCategory={}",
                balanceCategory);

        String sql;

        // DATA rows are stored separately in DB
        if ("DATA".equalsIgnoreCase(balanceCategory)) {

            sql = """
                    SELECT USAGE_BINARY_ID
                    FROM BNDL_MT_BUCKET_USAGE_TYPES
                    WHERE UPPER(BALANCE_CATEGORY) = 'DATA'
                    ORDER BY USAGE_BINARY_ID
                    """;

            List<Long> ids = jdbcTemplate.query(
                    sql,
                    (rs, rowNum) -> rs.getLong("USAGE_BINARY_ID"));

            log.info("Usage binary ids fetched. balanceCategory={}, count={}",
                    balanceCategory, ids.size());

            return ids;
        }

        // VOICE/SMS/MMS are stored as SMS/MMS/VOICE
        if ("VOICE".equalsIgnoreCase(balanceCategory)
                || "SMS".equalsIgnoreCase(balanceCategory)
                || "MMS".equalsIgnoreCase(balanceCategory)) {

            sql = """
                    SELECT USAGE_BINARY_ID
                    FROM BNDL_MT_BUCKET_USAGE_TYPES
                    WHERE UPPER(BALANCE_CATEGORY)
                          LIKE '%' || UPPER(?) || '%'
                    ORDER BY USAGE_BINARY_ID
                    """;

            List<Long> ids = jdbcTemplate.query(
                    sql,
                    (rs, rowNum) -> rs.getLong("USAGE_BINARY_ID"),
                    balanceCategory);

            log.info("Usage binary ids fetched. balanceCategory={}, count={}",
                    balanceCategory, ids.size());

            return ids;
        }

        log.warn("No usage types configured for balanceCategory={}",
                balanceCategory);

        return Collections.emptyList();
    }
}