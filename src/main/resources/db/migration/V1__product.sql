create table product
(
    id    bigserial primary key,
    sku   varchar(64)    not null unique,
    name  varchar(200)   not null,
    price numeric(12, 2) not null check (price >= 0)
);
