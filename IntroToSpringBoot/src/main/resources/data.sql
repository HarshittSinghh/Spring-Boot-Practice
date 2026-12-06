insert into student (rollNo, name, marks) values (101, 'Kiran', 99)
on conflict (rollNo) do nothing;
