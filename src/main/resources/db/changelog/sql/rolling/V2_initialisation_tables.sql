insert into manager (guid)
values ('e7b3c5f4-8c2d-4a3b-bf5e-0c6a9d8e1f2a'),
       ('a1f5e6b7-9c8d-4e3f-bb2a-1d0e3f4a5b6c');

insert into contact_details(detail)
values ('Contact details 1'),
       ('Contact details 2');

insert into country(name)
values ('USA'),
       ('PHP');

insert into customer(name, surname, country_code_id, contact_details_id, profile_ref_id)
values ('Andrew', 'Brin', 1, 1, 1),
       ('Larisa', 'Konandoil', 2, 2, 2);

insert into product(guid, summary, description, price, currency, duration, active)
values ('b3f5e6b7-9c8d-4e3f-bb2a-1d0e3f4a5b7e', 'Summary 1', 'Description 1', 100.0, 'GBR', '1000', 'true'),
       ('c3f5e6b7-9c8d-4e3f-bb2a-1d0e3f4a5b7d', 'Summary 2', 'Description 2', 200.0, 'FRN', '2000', 'false')