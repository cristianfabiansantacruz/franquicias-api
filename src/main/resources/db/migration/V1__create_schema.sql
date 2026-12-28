CREATE TABLE franchises (
    id   UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE branches (
    id           UUID PRIMARY KEY,
    franchise_id UUID         NOT NULL REFERENCES franchises (id),
    name         VARCHAR(100) NOT NULL
);

CREATE TABLE products (
    id        UUID PRIMARY KEY,
    branch_id UUID         NOT NULL REFERENCES branches (id),
    name      VARCHAR(100) NOT NULL,
    stock     INTEGER      NOT NULL CHECK (stock >= 0)
);

CREATE INDEX idx_branches_franchise ON branches (franchise_id);
CREATE INDEX idx_products_branch_stock ON products (branch_id, stock DESC);
