-- Senhas erradas, para barrar adivinhação de senha. No banco, e não na memória do
-- servidor: a contagem sobrevive a reinício e vale para todas as instâncias.
--
-- A chave (e-mail + IP) é guardada como SHA-256: a tabela não precisa saber quem
-- errou a senha, só contar — e assim não junta e-mail com endereço de IP.
CREATE TABLE login_failures (
    id         BIGSERIAL    PRIMARY KEY,
    key_hash   CHAR(64)     NOT NULL,
    failed_at  TIMESTAMPTZ  NOT NULL
);

-- Contar as falhas de uma chave na janela.
CREATE INDEX idx_login_failures_key_time ON login_failures (key_hash, failed_at);
-- Apagar as vencidas.
CREATE INDEX idx_login_failures_time ON login_failures (failed_at);
