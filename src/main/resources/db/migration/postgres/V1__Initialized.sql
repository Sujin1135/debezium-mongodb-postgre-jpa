create table users
(
    id          bigserial                           not null
        constraint users_pk
            primary key,
    email       varchar(355)                        not null,
    password    varchar(127)                        not null,
    name        varchar(30)                         not null,
    provider    varchar(15),
    created_at  timestamp default CURRENT_TIMESTAMP not null,
    modified_at timestamp default CURRENT_TIMESTAMP not null,
    deleted_at  timestamp
);

create index users_created_at_modified_at_index
    on users (created_at desc, modified_at desc);

create unique index users_email_index
    on users (email);

create index users_name_index
    on users (name);

alter table users
    add constraint users_email_key
        unique (email);
