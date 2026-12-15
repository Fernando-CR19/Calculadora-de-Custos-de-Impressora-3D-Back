DROP INDEX "uq_material_cor";

CREATE UNIQUE INDEX "uq_filamento_usuario_material_cor" ON "filamento" ("usuario_id", "material_id", (lower(cor))) WHERE deleted = false;
