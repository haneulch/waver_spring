-- MySQL 8: 배포 전에 대상 DB에서 조회하고 반환된 apply_sql을 직접 실행한다.
SHOW CREATE TABLE bucket;

WITH exposure_column AS (
  SELECT column_type,
         CASE
           WHEN data_type = 'varchar' AND character_maximum_length < 12 THEN 'varchar(16)'
           WHEN data_type = 'enum' AND LOCATE('''PARTICIPANTS''', column_type) = 0
             THEN CONCAT(LEFT(column_type, CHAR_LENGTH(column_type) - 1), ',''PARTICIPANTS'')')
         END AS new_type,
         CONCAT(' CHARACTER SET ', character_set_name, ' COLLATE ', collation_name,
                IF(is_nullable = 'YES', ' NULL', ' NOT NULL'),
                IF(column_default IS NULL, '', CONCAT(' DEFAULT ', QUOTE(column_default))),
                ' COMMENT ', QUOTE(column_comment), ';') AS attributes
  FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'bucket' AND column_name = 'exposure_status'
    AND extra = ''
)
SELECT CONCAT('ALTER TABLE bucket MODIFY COLUMN exposure_status ', new_type, attributes) AS apply_sql,
       CONCAT('ALTER TABLE bucket MODIFY COLUMN exposure_status ', column_type, attributes) AS rollback_sql
FROM exposure_column
WHERE new_type IS NOT NULL;

-- 롤백 전 아래 결과가 0인지 확인하고 변경 전에 보관한 rollback_sql을 사용한다.
SELECT COUNT(*) AS participants_count FROM bucket WHERE exposure_status = 'PARTICIPANTS';
