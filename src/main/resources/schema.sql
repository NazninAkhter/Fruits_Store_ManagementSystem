-- ============================================================
-- Schema — CREATE TABLE IF NOT EXISTS is safe to re-run.
-- ============================================================

CREATE TABLE IF NOT EXISTS `customer` (
    id         BIGINT       PRIMARY KEY AUTO_INCREMENT,
    name       VARCHAR(100) NOT NULL,
    phone      VARCHAR(20)  NOT NULL UNIQUE,
    address    VARCHAR(255) NOT NULL,
    email      VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(20)  NOT NULL DEFAULT 'CUSTOMER',
    created_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `fruit` (
    id                 BIGINT          PRIMARY KEY AUTO_INCREMENT,
    name               VARCHAR(100)    NOT NULL UNIQUE,
    available_quantity INT             NOT NULL DEFAULT 0,
    unit_price         DECIMAL(10, 2)  NOT NULL,
    description        VARCHAR(500)    DEFAULT NULL,
    image_url          VARCHAR(500)    DEFAULT NULL,
    is_available       TINYINT(1)      NOT NULL DEFAULT 1,
    created_at         TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `orders` (
    id               BIGINT          PRIMARY KEY AUTO_INCREMENT,
    order_id         VARCHAR(50)     NOT NULL UNIQUE,
    customer_id      BIGINT          NOT NULL,
    order_date       TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    total_price      DECIMAL(10, 2)  NOT NULL,
    status           VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    payment_status   VARCHAR(20)     NOT NULL DEFAULT 'UNPAID',
    delivery_address VARCHAR(500),
    FOREIGN KEY (customer_id) REFERENCES `customer`(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS `order_item` (
    id        BIGINT         PRIMARY KEY AUTO_INCREMENT,
    order_id  BIGINT         NOT NULL,
    fruit_id  BIGINT         NOT NULL,
    quantity  INT            NOT NULL,
    price     DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES `orders`(id) ON DELETE CASCADE,
    FOREIGN KEY (fruit_id) REFERENCES `fruit`(id)  ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS `returns` (
    id             BIGINT         PRIMARY KEY AUTO_INCREMENT,
    order_item_id  BIGINT         NOT NULL,
    customer_id    BIGINT         NOT NULL,
    reason         VARCHAR(100)   NOT NULL,
    description    VARCHAR(500),
    status         VARCHAR(20)    NOT NULL DEFAULT 'PENDING',
    refund_amount  DECIMAL(10, 2),
    requested_at   TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    resolved_at    TIMESTAMP      NULL,
    FOREIGN KEY (order_item_id) REFERENCES `order_item`(id) ON DELETE CASCADE,
    FOREIGN KEY (customer_id)   REFERENCES `customer`(id)   ON DELETE CASCADE
);
