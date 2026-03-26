create table chapters (
    id bigint not null,
    title varchar(100) not null,
    primary key (id)
);

create table problems (
    id bigint not null auto_increment,
    chapter_id bigint not null,
    content varchar(1000) not null,
    explanation varchar(2000) not null,
    problem_type varchar(20) not null,
    primary key (id),
    constraint fk_problems_chapter
        foreign key (chapter_id)
        references chapters (id)
);

create table problem_choices (
    id bigint not null auto_increment,
    problem_id bigint not null,
    choice_number integer not null,
    content varchar(255) not null,
    primary key (id),
    constraint fk_problem_choices_problem
        foreign key (problem_id)
        references problems (id)
);

create table problem_correct_choices (
    choice_number integer not null,
    problem_id bigint not null,
    primary key (choice_number, problem_id),
    constraint fk_problem_correct_choices_problem
        foreign key (problem_id)
        references problems (id)
);

create table problem_subjective_answers (
    problem_id bigint not null,
    accepted_answer varchar(255) not null,
    primary key (problem_id, accepted_answer),
    constraint fk_problem_subjective_answers_problem
        foreign key (problem_id)
        references problems (id)
);

create table presented_problems (
    chapter_id bigint not null,
    user_id bigint not null,
    problem_id bigint not null,
    primary key (chapter_id, user_id)
);

create table quiz_submissions (
    id bigint not null auto_increment,
    user_id bigint not null,
    chapter_id bigint not null,
    problem_id bigint not null,
    answer_status varchar(20) not null,
    subjective_answer varchar(1000),
    submitted_at timestamp(6) not null,
    primary key (id),
    constraint uk_submission_user_problem unique (user_id, problem_id)
);

create table quiz_submission_choices (
    choice_number integer not null,
    submission_id bigint not null,
    primary key (choice_number, submission_id),
    constraint fk_quiz_submission_choices_submission
        foreign key (submission_id)
        references quiz_submissions (id)
);

create table problem_statistics (
    problem_id bigint not null,
    solved_user_count bigint not null,
    correct_user_count bigint not null,
    primary key (problem_id)
);
