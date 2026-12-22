-- "Manter conectado": a sessão marcada dura 30 dias desde o último uso; a desmarcada,
-- um dia, e o navegador a descarta ao fechar. A renovação herda a escolha do login,
-- por isso ela fica guardada no próprio refresh token.
--
-- Os tokens que já existem nasceram com 7 dias e o navegador os guarda até expirarem:
-- é o comportamento de "manter conectado", e assim ficam.
ALTER TABLE refresh_tokens ADD COLUMN persistent BOOLEAN NOT NULL DEFAULT TRUE;
