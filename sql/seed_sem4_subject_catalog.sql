SET SERVEROUTPUT ON;

DECLARE
    v_subjects_count NUMBER := 0;
    v_courses_count NUMBER := 0;
BEGIN
    SELECT COUNT(*) INTO v_subjects_count FROM USER_TABLES WHERE TABLE_NAME = 'SUBJECTS';
    SELECT COUNT(*) INTO v_courses_count FROM USER_TABLES WHERE TABLE_NAME = 'COURSES';

    IF v_subjects_count > 0 THEN
        MERGE INTO SUBJECTS dst
        USING (
            SELECT 1 AS SUBJECT_ID, 'COSM' AS SUBJECT_CODE, 'Computer Oriented Statistical Methods' AS SUBJECT_NAME, 4 AS SEMESTER FROM DUAL UNION ALL
            SELECT 2, 'FCA', 'Fundamentals of Computer Algorithms', 4 FROM DUAL UNION ALL
            SELECT 3, 'DBMS', 'Database Management Systems', 4 FROM DUAL UNION ALL
            SELECT 4, 'PY', 'Programming in Python', 4 FROM DUAL UNION ALL
            SELECT 5, 'WT', 'Web Technologies', 4 FROM DUAL UNION ALL
            SELECT 6, 'ARCS', 'Advanced Reading Comprehension Skills', 4 FROM DUAL UNION ALL
            SELECT 7, 'QALR-II', 'Quantitative Aptitude and Logical Reasoning-II', 4 FROM DUAL UNION ALL
            SELECT 8, 'DBMS-LAB', 'DBMS Lab', 4 FROM DUAL UNION ALL
            SELECT 9, 'PY-LAB', 'Python Lab', 4 FROM DUAL UNION ALL
            SELECT 10, 'WT-LAB', 'Web Technologies Lab', 4 FROM DUAL UNION ALL
            SELECT 11, 'IP-II', 'Integrated Project-II', 4 FROM DUAL UNION ALL
            SELECT 12, 'TT', 'Technical Training', 4 FROM DUAL
        ) src
        ON (UPPER(dst.SUBJECT_CODE) = UPPER(src.SUBJECT_CODE))
        WHEN NOT MATCHED THEN
            INSERT (SUBJECT_ID, SUBJECT_CODE, SUBJECT_NAME, SEMESTER)
            VALUES (src.SUBJECT_ID, src.SUBJECT_CODE, src.SUBJECT_NAME, src.SEMESTER);

        DBMS_OUTPUT.PUT_LINE('SUBJECTS catalog seeded.');
    ELSIF v_courses_count > 0 THEN
        MERGE INTO COURSES dst
        USING (
            SELECT 1 AS COURSE_ID, 'COSM' AS COURSE_NAME, 'Semester 4' AS DEPARTMENT, 4 AS CREDITS FROM DUAL UNION ALL
            SELECT 2, 'FCA', 'Semester 4', 4 FROM DUAL UNION ALL
            SELECT 3, 'DBMS', 'Semester 4', 4 FROM DUAL UNION ALL
            SELECT 4, 'PY', 'Semester 4', 4 FROM DUAL UNION ALL
            SELECT 5, 'WT', 'Semester 4', 4 FROM DUAL UNION ALL
            SELECT 6, 'ARCS', 'Semester 4', 4 FROM DUAL UNION ALL
            SELECT 7, 'QALR-II', 'Semester 4', 4 FROM DUAL UNION ALL
            SELECT 8, 'DBMS-LAB', 'Semester 4', 4 FROM DUAL UNION ALL
            SELECT 9, 'PY-LAB', 'Semester 4', 4 FROM DUAL UNION ALL
            SELECT 10, 'WT-LAB', 'Semester 4', 4 FROM DUAL UNION ALL
            SELECT 11, 'IP-II', 'Semester 4', 4 FROM DUAL UNION ALL
            SELECT 12, 'TT', 'Semester 4', 4 FROM DUAL
        ) src
        ON (dst.COURSE_ID = src.COURSE_ID OR UPPER(dst.COURSE_NAME) = UPPER(src.COURSE_NAME))
        WHEN NOT MATCHED THEN
            INSERT (COURSE_ID, COURSE_NAME, DEPARTMENT, CREDITS)
            VALUES (src.COURSE_ID, src.COURSE_NAME, src.DEPARTMENT, src.CREDITS);

        DBMS_OUTPUT.PUT_LINE('COURSES catalog seeded.');
    ELSE
        DBMS_OUTPUT.PUT_LINE('Neither SUBJECTS nor COURSES table exists in the current schema.');
    END IF;

    COMMIT;
END;
/
