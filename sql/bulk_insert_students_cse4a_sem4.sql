SET SERVEROUTPUT ON;

DECLARE
    v_section_id   SECTIONS.SECTION_ID%TYPE;

    FUNCTION next_id(
        p_sequence_name IN VARCHAR2,
        p_table_name    IN VARCHAR2,
        p_column_name   IN VARCHAR2
    ) RETURN NUMBER IS
        v_count NUMBER := 0;
        v_value NUMBER := 0;
    BEGIN
        SELECT COUNT(*)
          INTO v_count
          FROM USER_SEQUENCES
         WHERE SEQUENCE_NAME = UPPER(p_sequence_name);

        IF v_count > 0 THEN
            IF UPPER(p_sequence_name) = 'USERS_SEQ' THEN
                SELECT USERS_SEQ.NEXTVAL INTO v_value FROM DUAL;
            ELSIF UPPER(p_sequence_name) = 'STUDENTS_SEQ' THEN
                SELECT STUDENTS_SEQ.NEXTVAL INTO v_value FROM DUAL;
            ELSE
                RAISE_APPLICATION_ERROR(-20003, 'Unsupported sequence: ' || p_sequence_name);
            END IF;
        ELSE
            IF UPPER(p_table_name) = 'USERS' AND UPPER(p_column_name) = 'USER_ID' THEN
                SELECT NVL(MAX(USER_ID), 0) + 1 INTO v_value FROM USERS;
            ELSIF UPPER(p_table_name) = 'STUDENTS' AND UPPER(p_column_name) = 'STUDENT_ID' THEN
                SELECT NVL(MAX(STUDENT_ID), 0) + 1 INTO v_value FROM STUDENTS;
            ELSE
                RAISE_APPLICATION_ERROR(-20004, 'Unsupported incremental target: ' || p_table_name || '.' || p_column_name);
            END IF;
        END IF;

        RETURN v_value;
    END next_id;

    PROCEDURE upsert_student(
        p_roll_number IN VARCHAR2,
        p_full_name   IN VARCHAR2
    ) IS
        v_user_id    USERS.USER_ID%TYPE;
        v_student_id STUDENTS.STUDENT_ID%TYPE;
        v_email      STUDENTS.EMAIL%TYPE;
    BEGIN
        v_email := LOWER(REPLACE(p_full_name, ' ', '')) || '@gmail.com';

        BEGIN
            SELECT USER_ID
              INTO v_user_id
              FROM USERS
             WHERE USERNAME = p_roll_number;

            UPDATE USERS
               SET PASSWORD = 'eswar123',
                   ROLE = 'STUDENT'
             WHERE USER_ID = v_user_id;
        EXCEPTION
            WHEN NO_DATA_FOUND THEN
                v_user_id := next_id('USERS_SEQ', 'USERS', 'USER_ID');

                INSERT INTO USERS (
                    USER_ID,
                    USERNAME,
                    PASSWORD,
                    ROLE
                ) VALUES (
                    v_user_id,
                    p_roll_number,
                    'eswar123',
                    'STUDENT'
                );
        END;

        BEGIN
            SELECT STUDENT_ID
              INTO v_student_id
              FROM STUDENTS
             WHERE USER_ID = v_user_id
                OR ROLL_NUMBER = p_roll_number;

            UPDATE STUDENTS
               SET USER_ID = v_user_id,
                   ROLL_NUMBER = p_roll_number,
                   FULL_NAME = p_full_name,
                   EMAIL = v_email,
                   SECTION_ID = v_section_id,
                   SEMESTER = 4
             WHERE STUDENT_ID = v_student_id;
        EXCEPTION
            WHEN NO_DATA_FOUND THEN
                v_student_id := next_id('STUDENTS_SEQ', 'STUDENTS', 'STUDENT_ID');

                INSERT INTO STUDENTS (
                    STUDENT_ID,
                    USER_ID,
                    ROLL_NUMBER,
                    FULL_NAME,
                    EMAIL,
                    SECTION_ID,
                    SEMESTER
                ) VALUES (
                    v_student_id,
                    v_user_id,
                    p_roll_number,
                    p_full_name,
                    v_email,
                    v_section_id,
                    4
                );
        END;
    END upsert_student;

BEGIN
    SELECT MIN(SECTION_ID)
      INTO v_section_id
      FROM SECTIONS
     WHERE UPPER(SECTION_NAME) = 'CSE-4A';

    IF v_section_id IS NULL THEN
        RAISE_APPLICATION_ERROR(-20001, 'SECTION_NAME CSE-4A not found in SECTIONS.');
    END IF;

    upsert_student('STU001', 'Aarav Reddy');
    upsert_student('STU002', 'Vihaan Rao');
    upsert_student('STU003', 'Ishaan Mehta');
    upsert_student('STU004', 'Rohan Verma');
    upsert_student('STU005', 'Aditya Naidu');
    upsert_student('STU006', 'Rahul Gupta');
    upsert_student('STU007', 'Karthik Yadav');
    upsert_student('STU008', 'Nikhil Sharma');
    upsert_student('STU009', 'Sanjay Iyer');
    upsert_student('STU010', 'Tejas Kumar');
    upsert_student('STU011', 'Maya Kapoor');
    upsert_student('STU012', 'Aisha Pillai');
    upsert_student('STU013', 'Saanvi Joshi');
    upsert_student('STU014', 'Ananya Bose');
    upsert_student('STU015', 'Kavya Patel');
    upsert_student('STU016', 'Nitya Singh');
    upsert_student('STU017', 'Priya Das');
    upsert_student('STU018', 'Ritika Jain');
    upsert_student('STU019', 'Sneha Mishra');
    upsert_student('STU020', 'Diya Chowdhury');
    upsert_student('STU021', 'Aarav Reddy');
    upsert_student('STU022', 'Vihaan Rao');
    upsert_student('STU023', 'Ishaan Mehta');
    upsert_student('STU024', 'Rohan Verma');
    upsert_student('STU025', 'Aditya Naidu');
    upsert_student('STU026', 'Rahul Gupta');
    upsert_student('STU027', 'Karthik Yadav');
    upsert_student('STU028', 'Nikhil Sharma');
    upsert_student('STU029', 'Sanjay Iyer');
    upsert_student('STU030', 'Tejas Kumar');
    upsert_student('STU031', 'Maya Kapoor');
    upsert_student('STU032', 'Aisha Pillai');
    upsert_student('STU033', 'Saanvi Joshi');
    upsert_student('STU034', 'Ananya Bose');
    upsert_student('STU035', 'Kavya Patel');
    upsert_student('STU036', 'Nitya Singh');
    upsert_student('STU037', 'Priya Das');
    upsert_student('STU038', 'Ritika Jain');
    upsert_student('STU039', 'Sneha Mishra');
    upsert_student('STU040', 'Diya Chowdhury');
    upsert_student('STU041', 'Aarav Reddy');
    upsert_student('STU042', 'Vihaan Rao');
    upsert_student('STU043', 'Ishaan Mehta');
    upsert_student('STU044', 'Rohan Verma');
    upsert_student('STU045', 'Aditya Naidu');
    upsert_student('STU046', 'Rahul Gupta');
    upsert_student('STU047', 'Karthik Yadav');
    upsert_student('STU048', 'Nikhil Sharma');
    upsert_student('STU049', 'Sanjay Iyer');
    upsert_student('STU050', 'Tejas Kumar');
    upsert_student('STU051', 'Maya Kapoor');
    upsert_student('STU052', 'Aisha Pillai');
    upsert_student('STU053', 'Saanvi Joshi');
    upsert_student('STU054', 'Ananya Bose');
    upsert_student('STU055', 'Kavya Patel');
    upsert_student('STU056', 'Nitya Singh');
    upsert_student('STU057', 'Priya Das');
    upsert_student('STU058', 'Ritika Jain');
    upsert_student('STU059', 'Sneha Mishra');
    upsert_student('STU060', 'Diya Chowdhury');

    COMMIT;
    DBMS_OUTPUT.PUT_LINE('60 student rows inserted/updated successfully for CSE-4A Semester 4.');
END;
/

PROMPT ===== Verification =====
SELECT COUNT(*) AS total_cse4a_sem4_students
  FROM STUDENTS s
  JOIN SECTIONS sec
    ON sec.SECTION_ID = s.SECTION_ID
 WHERE UPPER(sec.SECTION_NAME) = 'CSE-4A'
   AND s.SEMESTER = 4;

SELECT u.USERNAME, u.ROLE, s.ROLL_NUMBER, s.FULL_NAME, s.EMAIL, s.SEMESTER
  FROM USERS u
  JOIN STUDENTS s
    ON s.USER_ID = u.USER_ID
 WHERE s.ROLL_NUMBER BETWEEN 'STU001' AND 'STU060'
 ORDER BY s.ROLL_NUMBER;
