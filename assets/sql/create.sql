DROP DATABASE IF EXISTS ifpr_sistema_hotel_database;

CREATE DATABASE ifpr_sistema_hotel_database
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ifpr_sistema_hotel_database;


CREATE TABLE pessoas
(
  id              INT          PRIMARY KEY AUTO_INCREMENT,
  tipo            VARCHAR(20)  NOT NULL,
  nome            VARCHAR(100) NOT NULL,
  cpf             VARCHAR(11)  NOT NULL    UNIQUE,
  telefone        VARCHAR(20),
  placa_veiculo   VARCHAR(8),
  matricula       VARCHAR(10),
  turno           VARCHAR(10),
  ativo           TINYINT(1)   NOT NULL    DEFAULT 1,

  CONSTRAINT chk_pessoas_tipo
    CHECK (tipo IN ('CLIENTE', 'ATENDENTE')),
  CONSTRAINT chk_pessoas_turno
    CHECK (turno IN ('MANHA', 'TARDE', 'NOITE'))
);


CREATE TABLE suites
(
  id               INT          PRIMARY KEY AUTO_INCREMENT,
  numero           INT          NOT NULL    UNIQUE,
  categoria        VARCHAR(20)  NOT NULL,
  valor_diaria     DECIMAL(8,2) NOT NULL,
  situacao         VARCHAR(20)  NOT NULL    DEFAULT 'DISPONIVEL',

  CONSTRAINT chk_suites_categoria
    CHECK (categoria IN ('STANDARD', 'LUXO', 'MASTER')),
  CONSTRAINT chk_suites_situacao
    CHECK (situacao IN ('DISPONIVEL', 'OCUPADA', 'MANUTENCAO'))
);


CREATE TABLE estadias
(
  id           INT          PRIMARY KEY AUTO_INCREMENT,
  suite_id     INT          NOT NULL,
  cliente_id   INT          NOT NULL,
  atendente_id INT          NOT NULL,
  entrada      DATE         NOT NULL,
  saida        DATE         NOT NULL,
  valor_total  DECIMAL(8,2) NOT NULL,
  cancelada    TINYINT(1)   NOT NULL    DEFAULT 0,

  FOREIGN KEY (suite_id)     REFERENCES suites(id),
  FOREIGN KEY (cliente_id)   REFERENCES pessoas(id),
  FOREIGN KEY (atendente_id) REFERENCES pessoas(id),

  CONSTRAINT chk_estadias_saida
    CHECK (saida > entrada),
  CONSTRAINT chk_estadias_valor_total
    CHECK (valor_total >= 0)
);


DROP USER IF EXISTS  'ifpr_sistema_hotel_username'@'localhost';

CREATE USER 'ifpr_sistema_hotel_username'@'localhost'
  IDENTIFIED BY 'ifpr_sistema_hotel_password';

GRANT ALL PRIVILEGES ON ifpr_sistema_hotel_database.*
  TO 'ifpr_sistema_hotel_username'@'localhost';


INSERT INTO
  suites (numero, categoria, valor_diaria, situacao)
VALUES
  (101, 'STANDARD', 150.00, 'DISPONIVEL'),
  (102, 'STANDARD', 150.00, 'DISPONIVEL'),
  (201, 'LUXO',     380.00, 'DISPONIVEL'),
  (202, 'LUXO',     340.00, 'DISPONIVEL'),
  (301, 'MASTER',   800.00, 'DISPONIVEL'),
  (302, 'MASTER',   850.00, 'MANUTENCAO');


INSERT INTO
  pessoas (tipo, nome, cpf, telefone, placa_veiculo, matricula, turno)
VALUES
  ('ATENDENTE', 'Carla Menezes',  '11122233344', '46999010001', NULL,     'A001', 'NOITE'),
  ('ATENDENTE', 'Rafael Duarte',  '22233344455', '46999010002', NULL,     'A002', 'TARDE'),
  ('CLIENTE',   'João Pereira',   '33344455566', '46999020003', 'ABC1D23', NULL,   NULL  ),
  ('CLIENTE',   'Mariana Lopes',  '44455566677', '46999020004', 'QWE4R56', NULL,   NULL  ),
  ('CLIENTE',   'Pedro Alves',    '55566677788', '46999020005', NULL,      NULL,   NULL  ),
  ('CLIENTE',   'Lucas Ferreira', '66677788899', '46999020006', NULL,      NULL,   NULL  );


INSERT INTO
  estadias (suite_id, cliente_id, atendente_id, entrada, saida, valor_total, cancelada)
VALUES
  (4, 3, 1, '2026-12-07', '2026-12-20', 2860.00, 0),
  (5, 4, 2, '2026-12-06', '2026-12-07',  350.00, 0),
  (1, 5, 2, '2026-12-25', '2026-12-27',  300.00, 0);
