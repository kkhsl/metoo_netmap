DELETE FROM metoo_probe_bck
WHERE id NOT IN (
    SELECT MIN(id)
    FROM metoo_probe_bck
    GROUP BY
        CASE WHEN ip_addr IS NULL THEN 'NULL_IP' ELSE ip_addr END,
        CASE WHEN port_num IS NULL THEN 'NULL_PORT' ELSE port_num END,
        CASE WHEN ipv6 IS NULL THEN 'NULL_IPV6' ELSE ipv6 END
)
AND id IN (
    SELECT id
    FROM metoo_probe_bck
    WHERE (CASE WHEN ip_addr IS NULL THEN 'NULL_IP' ELSE ip_addr END,
           CASE WHEN port_num IS NULL THEN 'NULL_PORT' ELSE port_num END,
           CASE WHEN ipv6 IS NULL THEN 'NULL_IPV6' ELSE ipv6 END) IN (
        SELECT
            CASE WHEN ip_addr IS NULL THEN 'NULL_IP' ELSE ip_addr END,
            CASE WHEN port_num IS NULL THEN 'NULL_PORT' ELSE port_num END,
            CASE WHEN ipv6 IS NULL THEN 'NULL_IPV6' ELSE ipv6 END
        FROM metoo_probe_bck
        GROUP BY
            CASE WHEN ip_addr IS NULL THEN 'NULL_IP' ELSE ip_addr END,
            CASE WHEN port_num IS NULL THEN 'NULL_PORT' ELSE port_num END,
            CASE WHEN ipv6 IS NULL THEN 'NULL_IPV6' ELSE ipv6 END
        HAVING COUNT(*) > 1
    )
);
delete from metoo_probe_bck where ip_addr is null and ipv6 is null;
delete from metoo_probe_bck where ip_addr = 'show';
update metoo_probe_bck set os_gen = null, vendor = null, port_num = null where port_num = 2;
UPDATE metoo_probe_bck
SET tag1 = 'udesktop'
WHERE EXISTS (
    SELECT 1
    FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (445, 139, 135)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1
                FROM metoo_probe_bck t2
                WHERE
                    (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                    AND t2.port_num NOT IN (445, 139, 135)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 3
    ) AS t2
    WHERE
        (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
        OR
        (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck set tag2 = 'Windows' where tag1 = 'udesktop';
UPDATE metoo_probe_bck set tag1 = 'desktop' where tag1 = 'udesktop';
UPDATE metoo_probe_bck
SET tag1 = 'udesktop'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (445, 135)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1 FROM metoo_probe_bck t2
                WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (445, 135)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 2
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'udevice'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6 FROM metoo_probe_bck
        WHERE tag1 = 'udesktop' AND (vendor NOT LIKE 'microsoft' OR vendor IS NULL)
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck SET tag2 = 'Windows' WHERE tag1 = 'udesktop';
UPDATE metoo_probe_bck SET tag1 = 'desktop' WHERE tag1 = 'udesktop';

UPDATE metoo_probe_bck
SET tag1 = 'udesktop'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (445, 139)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1 FROM metoo_probe_bck t2
                WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (445, 139)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 2
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'udevice'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6 FROM metoo_probe_bck
        WHERE tag1 = 'udesktop' AND (vendor NOT LIKE 'microsoft' OR vendor IS NULL)
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck SET tag2 = 'Windows' WHERE tag1 = 'udesktop';
UPDATE metoo_probe_bck SET tag1 = 'desktop' WHERE tag1 = 'udesktop';
UPDATE metoo_probe_bck
SET tag1 = 'udesktop'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (139, 135)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1 FROM metoo_probe_bck t2
                WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (139, 135)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 2
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck SET tag2 = 'Windows' WHERE tag1 = 'udesktop';
UPDATE metoo_probe_bck SET tag1 = 'desktop' WHERE tag1 = 'udesktop';
UPDATE metoo_probe_bck
SET tag1 = 'udesktop'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (445, 139, 135, 3389)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1 FROM metoo_probe_bck t2
                WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (445, 139, 135, 3389)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 4
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck SET tag2 = 'Windows' WHERE tag1 = 'udesktop';
UPDATE metoo_probe_bck SET tag1 = 'desktop' WHERE tag1 = 'udesktop';

UPDATE metoo_probe_bck
SET tag1 = 'udesktop'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (22, 445, 139)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1 FROM metoo_probe_bck t2
                WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (22, 445, 139)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 3
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck SET tag2 = 'Cos' WHERE tag1 = 'udesktop';
UPDATE metoo_probe_bck SET tag1 = 'desktop' WHERE tag1 = 'udesktop';
UPDATE metoo_probe_bck
SET tag1 = 'udevice'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (110, 25)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1 FROM metoo_probe_bck t2
                WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (110, 25)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 2
    ) AS t2
    WHERE metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6
);
UPDATE metoo_probe_bck
SET tag1 = '2225110'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (22, 25, 110)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1 FROM metoo_probe_bck t2
                WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (22, 25, 110)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 3
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);
UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (80, 53)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1 FROM metoo_probe_bck t2
                WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (80, 53)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 2
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (443, 53)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1 FROM metoo_probe_bck t2
                WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (443, 53)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 2
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE
            port_num IN (443, 80, 53)
            AND tag1 IS NULL
            AND NOT EXISTS (
                SELECT 1 FROM metoo_probe_bck t2
                WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (443, 80, 53)
            )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 3
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);
UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 22) > 0
           AND SUM(port_num = 53) > 0
           AND COUNT(DISTINCT port_num) >= 2
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE (t2.application_protocol LIKE '%telnet%' OR t2.port_num = 23)
      AND t2.tag1 IS NULL
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag1 = 'server'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag1 IS NULL
      AND t2.port_num IN (1433, 1521, 6379, 27017, 9200, 9300, 9090, 9080, 9001, 8888, 2049, 2181)
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag1 = 'server'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag1 IS NULL
      AND t2.mac_vendor LIKE '%VMware%'
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag1 = 'server'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 445) > 0
           AND SUM(port_num = 135) > 0
           AND COUNT(DISTINCT port_num) >= 3
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 139) > 0
           AND SUM(port_num = 135) > 0
           AND COUNT(DISTINCT port_num) >= 3
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'uprinter'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag1 IS NULL
      AND (t2.device_type = '打印或复印机'
           OR t2.port_num = 515
           OR t2.mac_vendor LIKE '%sharp%'
           OR t2.mac_vendor LIKE '%brother%'
           OR t2.mac_vendor LIKE '%cannon%'
           OR t2.mac_vendor LIKE '%RICOH%')
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag1 = 'ucamera'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag1 IS NULL
      AND t2.device_type = '摄像头'
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.ttl > 250
      AND t2.tag1 IS NULL
      AND (t2.device_type != '摄像头' OR t2.device_type IS NULL)
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck t3
        WHERE port_num IN (53)
          AND tag1 IS NULL
          AND NOT EXISTS (
              SELECT 1 FROM metoo_probe_bck t2
              WHERE (t2.ip_addr = t3.ip_addr OR t2.ipv6 = t3.ipv6)
                AND t2.port_num NOT IN (53)
          )
        GROUP BY ip_addr, ipv6
        HAVING COUNT(DISTINCT port_num) = 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag2 = 'kylin'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE (LOWER(t2.service_output) LIKE '%kylin%'
           OR LOWER(t2.port_service_version) LIKE '%kylin%')
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag2 = 'Ubuntu'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag2 IS NULL
      AND LOWER(t2.service_output) LIKE '%ubuntu%'
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag2 = 'Debian'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag2 IS NULL
      AND LOWER(t2.service_output) LIKE '%debian%'
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag2 = 'Uos'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE LOWER(t2.service_output) LIKE '%deepin%'
      AND LOWER(t2.service_output) LIKE '%uos%'
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag2 = 'Uos'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag2 IS NULL
      AND (LOWER(t2.port_service_cpe) LIKE '%deepin%'
           OR LOWER(t2.port_service_version) LIKE '%deepin%')
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag1 IS NULL
      AND (LOWER(t2.mac_vendor) LIKE '%Guangzhou BaoLun%'
           OR LOWER(t2.mac_vendor) LIKE '%Hangzhou Anheng%'
           OR LOWER(t2.mac_vendor) LIKE '%SHENZHEN FAST%'
           OR LOWER(t2.mac_vendor) LIKE '%maxtopic%'
           OR LOWER(t2.mac_vendor) LIKE '%Hangzhou DPtech%'
           OR LOWER(t2.mac_vendor) LIKE '%Hillstone%'
           OR LOWER(t2.mac_vendor) LIKE '%Maipu%'
           OR LOWER(t2.mac_vendor) LIKE '%Ruijie%'
           OR LOWER(t2.mac_vendor) LIKE '%Tenda%'
           OR LOWER(t2.mac_vendor) LIKE '%TP-LINK%'
           OR LOWER(t2.mac_vendor) LIKE '%mercury%'
           OR LOWER(t2.mac_vendor) LIKE '%Zioncom Electronics%'
           OR LOWER(t2.mac_vendor) LIKE '%Shenzhen WiSiYiLink Technology%'
           OR LOWER(t2.mac_vendor) LIKE '%Raisecom%'
           OR LOWER(t2.mac_vendor) LIKE '%Sundray%'
           OR LOWER(t2.mac_vendor) LIKE '%zte corporation%'
           OR LOWER(t2.mac_vendor) LIKE '%Jiangsu Lemote%'
           OR LOWER(t2.mac_vendor) LIKE '%D-Link%'
           OR LOWER(t2.mac_vendor) LIKE '%Shenzhen Decnta%'
           OR LOWER(t2.mac_vendor) LIKE '%UTT Technologies%')
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck SET tag1 = 'noport' WHERE port_num IS NULL;

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 53) > 0
           AND SUM(port_num = 25) > 0
           AND COUNT(DISTINCT port_num) > 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 21) > 0
           AND SUM(port_num = 25) > 0
           AND SUM(port_num = 110) > 0
           AND COUNT(DISTINCT port_num) >= 3
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 143) > 0
           AND SUM(port_num = 25) > 0
           AND SUM(port_num = 110) > 0
           AND COUNT(DISTINCT port_num) >= 3
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 3389) > 0
           AND COUNT(DISTINCT port_num) > 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 3389) > 0
           AND COUNT(DISTINCT port_num) = 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'camera'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag1 IS NULL
      AND (
          t2.mac_vendor LIKE '%Hangzhou Hikvision%'
          OR t2.mac_vendor LIKE '%DAHUA%'
          OR t2.mac_vendor LIKE '%tiandy%'
          OR t2.mac_vendor LIKE '%Zhejiang Uniview%'
          OR t2.mac_vendor LIKE '%DH TECHNOLOGY%'
      )
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag1 IS NULL
      AND (
          t2.mac_vendor LIKE '%New H3C%'
          OR t2.mac_vendor LIKE '%HUAWEI TECHNOLOGIES%'
      )
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);
UPDATE metoo_probe_bck
SET reliability = NULL,
    fingerIdOsScan = NULL,
    vendor = NULL,
    os_family = NULL,
    os_gen = NULL
WHERE reliability < 0.93;

UPDATE metoo_probe_bck
SET fingerIdOsScan = NULL,
    vendor = NULL,
    os_family = NULL,
    os_gen = NULL
WHERE reliability IS NULL;

UPDATE metoo_probe_bck
SET tag1 = 'camera'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL AND vendor = 'google'
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 8899) > 0
           AND COUNT(DISTINCT port_num) >= 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag1 IS NULL AND t2.vendor = 'ipfire'
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 25) > 0
           AND SUM(port_num = 110) > 0
           AND COUNT(DISTINCT port_num) >= 2
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM metoo_probe_bck t2
    WHERE t2.tag1 IS NULL
      AND t2.reliability > 0.93
      AND (t2.fingerIdOsScan LIKE '%OpenWrt%' OR t2.fingerIdOsScan LIKE '%mikrotik%')
      AND (metoo_probe_bck.ip_addr = t2.ip_addr OR metoo_probe_bck.ipv6 = t2.ipv6)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 135) > 0
           AND COUNT(DISTINCT port_num) = 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 135) > 0
           AND COUNT(DISTINCT port_num) > 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 5800) > 0
           AND SUM(port_num = 5900) > 0
           AND COUNT(DISTINCT port_num) >= 2
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'device'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
        GROUP BY ip_addr, ipv6, vendor
        HAVING vendor LIKE '%google%'
           AND COUNT(DISTINCT port_num) = 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop', tag2 = 'Windows'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL AND ttl > 125 AND ttl < 129
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 445) > 0
           AND COUNT(DISTINCT port_num) = 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server', tag2 = 'Windows'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL AND ttl > 125 AND ttl < 129
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 445) > 0
           AND COUNT(DISTINCT port_num) > 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server', tag2 = 'Windows'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL AND ttl > 125 AND ttl < 129
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 IS NULL
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck SET tag1 = 'camera' WHERE tag1 = 'ucamera';
UPDATE metoo_probe_bck SET tag1 = 'printer' WHERE tag1 = 'uprinter';

UPDATE metoo_probe_bck
SET tag1 = 'desktop', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE ttl = 205 AND mac_vendor LIKE '%Jiangsu Lemote%' AND tag1 = 'noport' AND tag2 IS NULL
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE ttl = 205 AND mac_vendor LIKE '%Jiangsu Lemote%' AND tag1 = 'noport'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE ttl = 205 AND mac_vendor LIKE '%Jiangsu Lemote%' AND tag1 = 'device'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE ttl = 204 AND mac_vendor LIKE '%Jiangsu Lemote%' AND tag1 = 'noport'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE mac_vendor LIKE '%Jiangsu Lemote%' AND tag1 = 'noport'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 = 'device' AND mac_vendor LIKE '%Jiangsu Lemote%'
        GROUP BY ip_addr, ipv6
        HAVING SUM(port_num = 139) > 0 AND COUNT(DISTINCT port_num) = 1
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server', tag2 = 'kylin'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 = 'device' AND mac_vendor LIKE '%Jiangsu Lemote%'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop', tag2 = 'kylin'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 = 'noport' AND mac_vendor LIKE '%Phytium%'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server', tag2 = 'kylin'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE (tag1 = 'udevice' OR tag1 = '2225110') AND mac_vendor LIKE '%Phytium%'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 = 'noport' AND mac_vendor LIKE '%Hefei Bitland%'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE (tag1 = 'udevice' OR tag1 = '2225110') AND mac_vendor LIKE '%Hefei Bitland%'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 = 'noport' AND mac_vendor LIKE '%IEIT SYSTEMS%'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE (tag1 = 'udevice' OR tag1 = '2225110') AND mac_vendor LIKE '%IEIT SYSTEMS%'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'desktop', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 = 'noport' AND mac_vendor LIKE '%Tongfang%'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'server', tag2 = 'Cos'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE (tag1 = 'udevice' OR tag1 = '2225110') AND mac_vendor LIKE '%Tongfang%'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);

UPDATE metoo_probe_bck
SET tag1 = 'printer'
WHERE EXISTS (
    SELECT 1 FROM (
        SELECT ip_addr, ipv6
        FROM metoo_probe_bck
        WHERE tag1 != 'printer' AND mac_vendor LIKE '%Zhuhai Pantum%'
        GROUP BY ip_addr, ipv6
    ) AS t2
    WHERE (metoo_probe_bck.ip_addr = t2.ip_addr AND metoo_probe_bck.ip_addr IS NOT NULL)
       OR (metoo_probe_bck.ipv6 = t2.ipv6 AND metoo_probe_bck.ip_addr IS NULL)
);


DROP TABLE IF EXISTS metoo_probe_bck_final;

CREATE TABLE IF NOT EXISTS metoo_probe_bck_final AS
SELECT
    MAX(ip_addr) AS ipv4,
    MAX(ipv6) AS ipv6,
    MAX(mac) AS mac,
    MAX(tag1) AS device_type,
    MAX(tag2) AS OS,
    MAX(mac_vendor) AS device_vendor,
    MAX(scan_time) AS time
FROM metoo_probe_bck
WHERE 1 = 0;

INSERT INTO metoo_probe_bck_final(ipv4, ipv6, mac, device_type, OS, device_vendor, time)
SELECT
    MAX(ip_addr) AS ipv4,
    MAX(ipv6) AS ipv6,
    MAX(mac) AS mac,
    MAX(tag1) AS device_type,
    MAX(tag2) AS OS,
    MAX(mac_vendor) AS device_vendor,
    MAX(scan_time) AS time
FROM metoo_probe_bck
GROUP BY COALESCE(ip_addr, ipv6)
ORDER BY ipv4 DESC;

update metoo_probe_bck_final set device_type='unknow' where device_type='noport';
