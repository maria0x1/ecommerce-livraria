-- Conta administrativa exclusiva para demonstração local.
-- Altere a senha após o primeiro acesso; nunca use esta conta em produção.
INSERT INTO usuario (id, email, senha_hash, papel, ativo, criado_em)
VALUES (1, 'admin@livraria.local',
'pbkdf2-sha256$210000$eEoc9rKjQVLD_8H0PF9J_g$pCz9S2GSNLqh7rf4AKEPvEWNlLfU1EpaOqd3bKCJuNk',
'ADMIN', TRUE, CURRENT_TIMESTAMP);

INSERT INTO editora (id, nome, cnpj, telefone, email)
VALUES (1, 'Alta Books', '11222333000181', '(11) 3000-1000', 'contato@altabooks.example');
INSERT INTO editora (id, nome, cnpj, telefone, email)
VALUES (2, 'Bookman', '11444777000161', '(51) 3000-2000', 'contato@bookman.example');

INSERT INTO categoria (id, nome, descricao, ativo)
VALUES (1, 'Tecnologia', 'Livros sobre tecnologia e desenvolvimento.', TRUE);
INSERT INTO categoria (id, nome, descricao, ativo)
VALUES (2, 'Literatura', 'Ficção e literatura geral.', TRUE);


INSERT INTO livro (id, titulo, autor, isbn, preco, data_publicacao, id_editora, status_catalogo)
VALUES (1, 'Clean Code', 'Robert C. Martin', '9780132350884', 199.90, DATE '2008-08-01', 1, 'RASCUNHO');
INSERT INTO livro (id, titulo, autor, isbn, preco, data_publicacao, id_editora, status_catalogo)
VALUES (2, 'O Programador Pragmático', 'Andrew Hunt', '9788575224151', 149.90, DATE '1999-10-20', 2, 'RASCUNHO');

INSERT INTO livro_fisico (id, peso_kg, quantidade_estoque, tipo_capa)
VALUES (1, 0.8, 10, 'BROCHURA');
INSERT INTO livro_digital (id, formato_arquivo, tamanho_mb, licenca_drm)
VALUES (2, 'PDF', 12.5, 'SEM-DRM');

INSERT INTO historico_preco_livro (id_livro, preco_anterior, preco_novo, data_alteracao)
VALUES (1, NULL, 199.90, TIMESTAMP '2026-01-01 00:00:00');
INSERT INTO historico_preco_livro (id_livro, preco_anterior, preco_novo, data_alteracao)
VALUES (2, NULL, 149.90, TIMESTAMP '2026-01-01 00:00:00');

INSERT INTO livro_categoria (id_livro, id_categoria) VALUES (1, 1);
INSERT INTO livro_categoria (id_livro, id_categoria) VALUES (2, 1);
INSERT INTO livro_categoria (id_livro, id_categoria) VALUES (2, 2);

SELECT setval(pg_get_serial_sequence('editora', 'id'), (SELECT MAX(id) FROM editora), TRUE);
SELECT setval(pg_get_serial_sequence('categoria', 'id'), (SELECT MAX(id) FROM categoria), TRUE);
SELECT setval(pg_get_serial_sequence('livro', 'id'), (SELECT MAX(id) FROM livro), TRUE);

SELECT setval(pg_get_serial_sequence('usuario', 'id'), (SELECT MAX(id) FROM usuario), TRUE);
