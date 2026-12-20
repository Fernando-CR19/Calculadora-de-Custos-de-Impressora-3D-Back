DROP INDEX "uq_impressora_usuario_nome";

CREATE UNIQUE INDEX "uq_impressora_usuario_nome" ON "impressora" ("usuario_id", (lower(nome))) WHERE deleted = false;