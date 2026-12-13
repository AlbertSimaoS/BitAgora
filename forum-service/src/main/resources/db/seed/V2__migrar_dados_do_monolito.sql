-- Migracao de dados vindos do monolito (forum_topico / forum_resposta).
-- O monolito usa H2 em memoria, entao nao ha dados persistidos a transportar; este script
-- representa a carga exportada (ex.: SCRIPT TO / CSVWRITE no banco do monolito) e
-- popula o banco do forum-service. IDs gerados pelo banco; respostas ligadas pelo titulo.
INSERT INTO forum_topico (titulo, conteudo, autor_id, categoria, status, criado_em)
VALUES ('Como funciona o algoritmo de Dijkstra?', 'Nao entendi a escolha do proximo vertice.', 1, 'grafos', 'ABERTO', CURRENT_TIMESTAMP);

INSERT INTO forum_topico (titulo, conteudo, autor_id, categoria, status, criado_em)
VALUES ('Complexidade do Merge Sort', 'Por que e O(n log n)?', 2, 'ordenacao', 'FECHADO', CURRENT_TIMESTAMP);

INSERT INTO forum_resposta (topico_id, autor_id, conteudo, aceita, votos, criado_em)
SELECT id, 2, 'Use uma fila de prioridade (heap) com a menor distancia.', TRUE, 3, CURRENT_TIMESTAMP
FROM forum_topico WHERE titulo = 'Como funciona o algoritmo de Dijkstra?';

INSERT INTO forum_resposta (topico_id, autor_id, conteudo, aceita, votos, criado_em)
SELECT id, 3, 'Sao log n niveis de divisao e cada nivel faz n comparacoes.', FALSE, 1, CURRENT_TIMESTAMP
FROM forum_topico WHERE titulo = 'Complexidade do Merge Sort';
