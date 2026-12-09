CREATE TABLE IF NOT EXISTS usuario (
    id_usuario        SERIAL PRIMARY KEY,
    nome_usuario      VARCHAR(50)  NOT NULL,
    email_usuario     VARCHAR(254) NOT NULL UNIQUE,
    senha_usuario     VARCHAR(72)  NOT NULL,
    datanasc_usuario  DATE         NOT NULL
);

CREATE TABLE IF NOT EXISTS categorias (
    id_categoria    SERIAL PRIMARY KEY,
    nome_categoria  VARCHAR(255) NOT NULL,
    tipo_categoria  VARCHAR(10)  NOT NULL CHECK (tipo_categoria IN ('RECEITA', 'DESPESA'))
);

CREATE TABLE IF NOT EXISTS receita (
    id_receita          SERIAL PRIMARY KEY,
    nome_receita        VARCHAR(100)   NOT NULL,
    valor_receita       NUMERIC(12, 2) NOT NULL,
    data_receita        DATE           NOT NULL,
    observacao_receita  VARCHAR(500),
    categoria_id        INTEGER        NOT NULL REFERENCES categorias (id_categoria),
    usuario_id          INTEGER        NOT NULL REFERENCES usuario (id_usuario)
);

CREATE TABLE IF NOT EXISTS despesa (
    id_despesa          SERIAL PRIMARY KEY,
    nome_despesa        VARCHAR(100)   NOT NULL,
    valor_despesa       NUMERIC(12, 2) NOT NULL,
    data_despesa        DATE           NOT NULL,
    observacao_despesa  VARCHAR(500),
    categoria_id        INTEGER        NOT NULL REFERENCES categorias (id_categoria),
    usuario_id          INTEGER        NOT NULL REFERENCES usuario (id_usuario)
);
