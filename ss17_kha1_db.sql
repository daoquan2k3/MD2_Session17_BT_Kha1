create table movies
(
    movie_id       serial primary key,
    movie_title    varchar(100) not null,
    movie_director varchar(50),
    movie_year     int
);

create procedure add_movie(
    title_in varchar(100),
    director_id varchar(50),
    year_in int
)
    language plpgsql
as
$$
begin
    insert into movies (movie_title, movie_director, movie_year)
    values (title_in, director_id, year_in);
end;
$$;

create procedure list_movies()
    language plpgsql
as
$$
declare
    r RECORD;
begin
    raise notice 'ID | Tên Phim | Đạo Diễn | Năm sản xuất';
    raise notice '-----------------------------------------';

    for r in SELECT * from movies
        loop
            raise notice '% | % | % | %',
                r.movie_id, r.movie_title, r.movie_director, r.movie_year;
        end loop;
end;
$$;


create procedure update_movie(
    id_in int,
    title_in varchar(100),
    director_in varchar(50),
    year_in int
)
    language plpgsql
as
$$
begin
    update movies
    set movie_title    = title_in,
        movie_director = director_in,
        movie_year     = year_in
    where movie_id = id_in;
end;
$$;

create procedure delete_movie(
    id_in int
)
    language plpgsql
as
$$
begin
    delete from movies where movie_id = id_in;
end;
$$;

create or replace function find_movie_by_id(id_in int)
    returns table
            (
                movie_id       int,
                movie_title    varchar(100),
                movie_director varchar(50),
                movie_year     int
            )
as
$$
begin
    return query
        select *
        from movies m
        where m.movie_id = id_in;
end;
$$ language plpgsql;