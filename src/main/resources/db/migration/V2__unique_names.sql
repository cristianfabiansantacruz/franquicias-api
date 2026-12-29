-- Los nombres no se repiten dentro de su ámbito, sin distinguir mayúsculas
CREATE UNIQUE INDEX uq_franchises_name ON franchises (lower(name));
CREATE UNIQUE INDEX uq_branches_franchise_name ON branches (franchise_id, lower(name));
CREATE UNIQUE INDEX uq_products_branch_name ON products (branch_id, lower(name));

-- El índice único de sucursales ya cubre las búsquedas por franquicia
DROP INDEX idx_branches_franchise;
