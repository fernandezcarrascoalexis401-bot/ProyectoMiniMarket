create table rol
(
    id bigint auto_increment,
    nombre varchar(32) not null,
    descripcion varchar(255),
    primary key(id)
);

create table usuario
(
    id bigint auto_increment,
    id_rol bigint,
    username varchar(255) not null,
    password varchar(255) not null,
    nombres varchar(255) not null,
    apellidos varchar(255) not null,
    activo boolean default true,
    primary key(id),
    foreign key(id_rol) references rol(id)
);

/*INSERT INTO rol(nombre, descripcion)
    VALUES ('ADMIN', 'Administrador del sistema');

INSERT INTO usuario(
    id_rol,
    username,
    password,
    nombres,
    apellidos
)
VALUES (
    1,
    'admin',
    '$2a$10$XQuIIvDce7gmvxvuHi6Zxez08lTVVG24bUk0uUOEL7wFYD0GBoU6i',
    'Alexis',
    'Administrador'
);*/