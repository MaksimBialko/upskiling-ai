INSERT INTO students (name, surname, age, sex) VALUES ('Leo', 'Parker', 8, 'male');
INSERT INTO students (name, surname, age, sex) VALUES ('Mia', 'Chen', 7, 'female');
INSERT INTO students (name, surname, age, sex) VALUES ('Noah', 'Okafor', 10, 'male');
INSERT INTO students (name, surname, age, sex) VALUES ('Ava', 'Rossi', 6, 'female');

INSERT INTO behavior_logs (student_id, behavior_request, recommendation, day, notes)
VALUES ((SELECT id FROM students WHERE name = 'Leo' AND surname = 'Parker'),
        'Leo refuses to put away his toys at the end of free play and says "no" loudly.',
        'Give a two-minute warning before tidy-up time and turn it into a short game, such as a race to fill the toy box. Praise him as soon as he starts.',
        DATEADD('DAY', -3, CURRENT_TIMESTAMP),
        NULL);

INSERT INTO behavior_logs (student_id, behavior_request, recommendation, day, notes)
VALUES ((SELECT id FROM students WHERE name = 'Leo' AND surname = 'Parker'),
        'Leo grabbed a pencil from a classmate during drawing and pushed him when asked to give it back.',
        'Stay calm, separate the children briefly, and ask Leo to name what he felt. Practise a simple phrase like "Can I use it next?" and rehearse it before the next group activity.',
        DATEADD('DAY', -1, CURRENT_TIMESTAMP),
        'Second incident this week. Parents informed at pickup.');

INSERT INTO behavior_logs (student_id, behavior_request, recommendation, day, notes)
VALUES ((SELECT id FROM students WHERE name = 'Mia' AND surname = 'Chen'),
        'Mia cries and hides under the desk when the class gets noisy during group work.',
        'Offer a quiet corner she can choose to go to, agree a hand signal for needing a break, and reduce noise with smaller groups for a few days.',
        DATEADD('DAY', -2, CURRENT_TIMESTAMP),
        'Calmer after ten minutes in the reading corner.');
