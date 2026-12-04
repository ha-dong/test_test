select * from tbl_member;
select * from tbl_auth;
select * from tbl_member_setting;
select * from tbl_oauth;
select * from tbl_preference;

CREATE ROLE yeobaek LOGIN PASSWORD '1234';
CREATE DATABASE yeobaek OWNER yeobaek;
