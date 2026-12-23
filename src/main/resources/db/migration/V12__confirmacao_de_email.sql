-- Confirmação de e-mail: exigida para anunciar e comprar, nunca para entrar e navegar.
-- Colunas em users, e não tabela própria: só o último link vale, como na redefinição de
-- senha planejada em "Perfil, recebimento e reputação" (§3).
ALTER TABLE users ADD COLUMN email_verified_at TIMESTAMPTZ;
ALTER TABLE users ADD COLUMN email_verification_token_hash VARCHAR(64);
ALTER TABLE users ADD COLUMN email_verification_expires_at TIMESTAMPTZ;
-- Garante o intervalo mínimo entre dois envios para a mesma conta.
ALTER TABLE users ADD COLUMN email_verification_sent_at TIMESTAMPTZ;

CREATE UNIQUE INDEX uk_users_email_verification_token_hash
    ON users (email_verification_token_hash)
    WHERE email_verification_token_hash IS NOT NULL;
