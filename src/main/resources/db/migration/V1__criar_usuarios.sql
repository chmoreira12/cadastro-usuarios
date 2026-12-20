-- A chave identifica a conta mesmo depois de uma mudança de e-mail.
CREATE TABLE usuarios (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    -- O valor armazenado é o hash BCrypt.
    senha_hash VARCHAR(100) NOT NULL,
    perfil VARCHAR(20) NOT NULL CHECK (perfil IN ('ADMIN', 'GERENTE', 'USUARIO'))
);

-- O banco também garante que existe no máximo um administrador.
CREATE UNIQUE INDEX admin_unico ON usuarios (perfil) WHERE perfil = 'ADMIN';
