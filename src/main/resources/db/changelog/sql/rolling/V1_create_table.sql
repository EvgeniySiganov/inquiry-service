create table product
(
    GUID        uuid primary key not null,
    summary     varchar(100)     not null,
    description text             not null,
    price       numeric(5, 2)    not null default 0.00,
    currency    varchar(3)       not null check ( length(currency) = 3 ),
    duration    smallint         not null,
    active      boolean          not null,
    created_at  timestamptz      not null default timezone('UTC', now()),
    updated_at  timestamptz      not null default timezone('UTC', now()),

    constraint positive_price check ( price >= 0 ),
    constraint created_at_utc check ( extract(timezone_hour from created_at) = 0 ),
    constraint updated_at_utc check ( extract(timezone_hour from updated_at) = 0 )
);

create table country
(
    id   serial primary key,
    name varchar(3)
);

create table contact_details
(
    id     serial primary key,
    detail varchar(100)
);

create table customer
(
    id                 bigint generated always as identity primary key,
    name               varchar(30) not null,
    surname            varchar(30) not null,
    country_code_id    int         not null,
    contact_details_id int         not null,
    profile_ref_id     bigint      not null,
    created_at         timestamptz not null default timezone('UTC', now()),
    updated_at         timestamptz not null default timezone('UTC', now()),

    constraint fk_country_code_id foreign key (country_code_id) references country (id),
    constraint fk_contact_details_id foreign key (contact_details_id) references contact_details (id),
    constraint created_at_utc check ( extract(timezone_hour from created_at) = 0 ),
    constraint updated_at_utc check ( extract(timezone_hour from updated_at) = 0 )
);

create table manager
(
    GUID uuid primary key not null
);

create table inquiry
(
    GUID            uuid primary key not null,
    product_ref_id  uuid             not null,
    customer_ref_id bigint           not null,
    manager_ref_id  uuid             not null,
    source          varchar(100)     not null,
    comment         text,
    status          varchar(20)      not null,
    note            text,
    created_at      timestamptz      not null default timezone('UTC', now()),
    updated_at      timestamptz      not null default timezone('UTC', now()),

    constraint fk_product foreign key (product_ref_id) references product (GUID),
    constraint fk_customer foreign key (customer_ref_id) references customer (id),
    constraint fk_manager foreign key (manager_ref_id) references manager (GUID),

    constraint created_at_utc check ( extract(timezone_hour from created_at) = 0 ),
    constraint updated_at_utc check ( extract(timezone_hour from updated_at) = 0 )
)
