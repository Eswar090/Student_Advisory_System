SET SERVEROUTPUT ON;

PROMPT Cleaning orphan STUDENT users without STUDENTS rows...

DELETE FROM USERS u
WHERE UPPER(NVL(u.ROLE, '')) = 'STUDENT'
  AND NOT EXISTS (
      SELECT 1
      FROM STUDENTS s
      WHERE s.USER_ID = u.USER_ID
  );

COMMIT;

PROMPT Orphan STUDENT user cleanup completed.
