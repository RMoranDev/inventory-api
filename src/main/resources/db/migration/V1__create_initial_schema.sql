-- =====================================================
-- V1: schema inicial do inventory-api
-- =====================================================

CREATE TABLE categories
(
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT pk_categories PRIMARY KEY (id),
    CONSTRAINT uk_categories_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE users
(
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    name     VARCHAR(150) NOT NULL,
    email    VARCHAR(150) NOT NULL,
    active   BOOLEAN      NOT NULL DEFAULT TRUE,
    password VARCHAR(255) NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE products
(
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    name         VARCHAR(255)   NOT NULL,
    sku          VARCHAR(50)    NOT NULL,
    description  VARCHAR(255),
    price        DECIMAL(12, 2) NOT NULL,
    quantity     INT            NOT NULL,
    min_quantity INT            NOT NULL DEFAULT 0,
    category_id  BIGINT         NOT NULL,
    version      BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT pk_products PRIMARY KEY (id),
    CONSTRAINT uk_products_sku UNIQUE (sku),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT ck_products_price CHECK (price >= 0),
    CONSTRAINT ck_products_quantity CHECK (quantity >= 0),
    CONSTRAINT ck_products_min_quantity CHECK (min_quantity >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE inventory_transactions
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    product_id BIGINT      NOT NULL,
    user_id    BIGINT      NOT NULL,
    type       VARCHAR(20) NOT NULL,
    quantity   INT         NOT NULL,
    notes      VARCHAR(255),
    created_at DATETIME(6)  NOT NULL,
    CONSTRAINT pk_inventory_transactions PRIMARY KEY (id),
    CONSTRAINT fk_transactions_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT ck_transactions_type CHECK (type IN ('ENTRADA', 'SAIDA')),
    CONSTRAINT ck_transactions_quantity CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Histórico por produto, ordenado por data (usado em findByProductIdOrderByCreatedAtDesc)
CREATE INDEX idx_transactions_product_created
    ON inventory_transactions (product_id, created_at DESC);