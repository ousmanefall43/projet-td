-- Modèle logique (MLD) — MySQL
-- Clés primaires soulignées dans le TD, clés étrangères préfixées par #

CREATE TABLE clients (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    firstname  VARCHAR(100) NOT NULL,
    lastname   VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE products (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(150)   NOT NULL,
    price  DECIMAL(12, 2) NOT NULL CHECK (price > 0)
);

-- "order" est un mot réservé SQL : la table s'appelle "orders"
CREATE TABLE orders (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    date       DATETIME NOT NULL,
    client_id  BIGINT   NOT NULL,
    CONSTRAINT fk_orders_client FOREIGN KEY (client_id) REFERENCES clients (id)
);

CREATE TABLE order_details (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    prix        DECIMAL(12, 2) NOT NULL,
    quantite    INT            NOT NULL CHECK (quantite >= 1),
    order_id    BIGINT         NOT NULL,
    product_id  BIGINT         NOT NULL,
    CONSTRAINT fk_details_order   FOREIGN KEY (order_id)   REFERENCES orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_details_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT uk_order_product UNIQUE (order_id, product_id)
);

-- La quantité totale et le prix total d'une commande se calculent :
-- SELECT o.id, SUM(d.quantite) AS quantity, SUM(d.prix * d.quantite) AS total_price
-- FROM orders o JOIN order_details d ON d.order_id = o.id
-- GROUP BY o.id;
