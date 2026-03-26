insert into chapters (id, title) values (1, 'Java Basics');
insert into chapters (id, title) values (2, 'Spring Fundamentals');

insert into problems (id, chapter_id, content, explanation, problem_type)
values (1, 1, 'Java에서 기본형이 아닌 것은 무엇인가요?', 'String은 참조형이며 나머지는 기본형입니다.', 'OBJECTIVE');
insert into problems (id, chapter_id, content, explanation, problem_type)
values (2, 1, '다음 중 자바의 접근 제어자가 아닌 것은 무엇인가요?', 'friend는 자바 접근 제어자가 아닙니다.', 'OBJECTIVE');
insert into problems (id, chapter_id, content, explanation, problem_type)
values (3, 2, 'Spring Boot가 내장 서버로 기본 지원하는 것은 무엇인가요?', '기본 내장 서버는 Tomcat입니다.', 'SUBJECTIVE');
insert into problems (id, chapter_id, content, explanation, problem_type)
values (4, 2, 'Spring의 DI 장점을 모두 고르세요.', '결합도 감소와 테스트 용이성 향상이 핵심입니다.', 'OBJECTIVE');

insert into problem_choices (id, problem_id, choice_number, content) values (1, 1, 1, 'int');
insert into problem_choices (id, problem_id, choice_number, content) values (2, 1, 2, 'double');
insert into problem_choices (id, problem_id, choice_number, content) values (3, 1, 3, 'boolean');
insert into problem_choices (id, problem_id, choice_number, content) values (4, 1, 4, 'String');
insert into problem_choices (id, problem_id, choice_number, content) values (5, 1, 5, 'char');

insert into problem_choices (id, problem_id, choice_number, content) values (6, 2, 1, 'public');
insert into problem_choices (id, problem_id, choice_number, content) values (7, 2, 2, 'private');
insert into problem_choices (id, problem_id, choice_number, content) values (8, 2, 3, 'protected');
insert into problem_choices (id, problem_id, choice_number, content) values (9, 2, 4, 'friend');
insert into problem_choices (id, problem_id, choice_number, content) values (10, 2, 5, 'default');

insert into problem_choices (id, problem_id, choice_number, content) values (11, 4, 1, '객체 간 결합도를 낮춘다');
insert into problem_choices (id, problem_id, choice_number, content) values (12, 4, 2, '테스트 대역 주입이 쉬워진다');
insert into problem_choices (id, problem_id, choice_number, content) values (13, 4, 3, '컴파일 시간을 항상 절반으로 줄인다');
insert into problem_choices (id, problem_id, choice_number, content) values (14, 4, 4, '구현 교체를 쉽게 한다');
insert into problem_choices (id, problem_id, choice_number, content) values (15, 4, 5, 'DB 연결을 자동으로 두 배 빠르게 만든다');

insert into problem_correct_choices (problem_id, choice_number) values (1, 4);
insert into problem_correct_choices (problem_id, choice_number) values (2, 4);
insert into problem_correct_choices (problem_id, choice_number) values (4, 1);
insert into problem_correct_choices (problem_id, choice_number) values (4, 2);
insert into problem_correct_choices (problem_id, choice_number) values (4, 4);

insert into problem_subjective_answers (problem_id, accepted_answer) values (3, 'tomcat');
insert into problem_subjective_answers (problem_id, accepted_answer) values (3, 'apache tomcat');
