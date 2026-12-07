DROP INDEX "uq_material_usuario_nome";

CREATE UNIQUE INDEX "uq_material_usuario_nome" ON "material" ("usuario_id", (lower(nome))) WHERE deleted = false;
