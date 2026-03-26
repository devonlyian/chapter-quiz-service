alter table problem_choices
    add constraint uk_problem_choices_problem_choice_number
        unique (problem_id, choice_number);

create index idx_quiz_submissions_user_chapter_problem
    on quiz_submissions (user_id, chapter_id, problem_id);

alter table presented_problems
    add constraint fk_presented_problems_chapter
        foreign key (chapter_id)
        references chapters (id);

alter table presented_problems
    add constraint fk_presented_problems_problem
        foreign key (problem_id)
        references problems (id);

alter table quiz_submissions
    add constraint fk_quiz_submissions_chapter
        foreign key (chapter_id)
        references chapters (id);

alter table quiz_submissions
    add constraint fk_quiz_submissions_problem
        foreign key (problem_id)
        references problems (id);

alter table problem_statistics
    add constraint fk_problem_statistics_problem
        foreign key (problem_id)
        references problems (id);
