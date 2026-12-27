CREATE TABLE IF NOT EXISTS users (
  username      VARCHAR(30) PRIMARY KEY,
  password_hash VARCHAR(200) NOT NULL
);
CREATE TABLE IF NOT EXISTS accounts (
  account_no BIGINT AUTO_INCREMENT PRIMARY KEY,
  holder     VARCHAR(60)   NOT NULL,
  phone      CHAR(10)      NOT NULL,
  pan        CHAR(10)      NULL,
  type       VARCHAR(10)   NOT NULL,
  balance    DECIMAL(15,2) NOT NULL,
  active     BOOLEAN       NOT NULL DEFAULT TRUE,
  CHECK (balance >= 0)
) AUTO_INCREMENT = 100001;
CREATE TABLE IF NOT EXISTS transactions (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  account_no    BIGINT        NOT NULL,
  type          VARCHAR(20)   NOT NULL,
  amount        DECIMAL(15,2) NOT NULL,
  balance_after DECIMAL(15,2) NOT NULL,
  teller        VARCHAR(30)   NOT NULL,
  created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (account_no) REFERENCES accounts(account_no)
);
