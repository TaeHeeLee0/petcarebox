DROP DATABASE IF EXISTS petcare_box;

CREATE DATABASE IF NOT EXISTS petcare_box
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE petcare_box;

-- -----------------------------
-- 1) USER
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_user (
  id        VARCHAR(50) PRIMARY KEY,
  name      VARCHAR(50) NOT NULL,
  pass      VARCHAR(255) NOT NULL,
  stamps    INT NOT NULL DEFAULT 0,

  -- [NEW] FCM Token
  fcm_token VARCHAR(255) NULL,
  fcm_token_updated_at BIGINT NULL,

  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;


-- -----------------------------
-- 2) STORE (제휴 병원/샵/매장)
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_store (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  name       VARCHAR(100) NOT NULL,
  type       VARCHAR(30) NOT NULL,
  phone      VARCHAR(30),
  address    VARCHAR(255),
  lat        DECIMAL(10,7),
  lng        DECIMAL(10,7),
  open_time  VARCHAR(10),
  close_time VARCHAR(10),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE INDEX idx_store_type ON t_store(type);

-- -----------------------------
-- 3) PRODUCT
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_product (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  name       VARCHAR(120) NOT NULL,
  type       VARCHAR(50)  NOT NULL,
  price      INT NOT NULL,
  img        VARCHAR(255) NOT NULL,
  is_active  TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE INDEX idx_product_type ON t_product(type);

-- -----------------------------
-- 4) PET (반려동물 정보) - [수정됨] breed 컬럼 포함
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_pet (
    id INT AUTO_INCREMENT PRIMARY KEY,
    owner_id VARCHAR(50) NOT NULL,
    name VARCHAR(50) NOT NULL,
    type VARCHAR(20) DEFAULT 'DOG',   -- DOG / CAT
    breed VARCHAR(50) DEFAULT '믹스',  -- [New] 품종 추가됨!
    age INT DEFAULT 1,
    weight DECIMAL(4,1) DEFAULT 0.0,
    health_issue VARCHAR(255) DEFAULT '',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pet_owner FOREIGN KEY (owner_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- -----------------------------
-- 5) ORDER (헤더)
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_order (
  o_id        BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id     VARCHAR(50) NOT NULL,
  store_id    BIGINT NULL,
  order_type  VARCHAR(20) NOT NULL DEFAULT 'DELIVERY',
  order_table VARCHAR(30),
  order_time  BIGINT NOT NULL,
  completed   CHAR(1) NOT NULL DEFAULT 'N',
  status      VARCHAR(20) NOT NULL DEFAULT 'CREATED',
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_order_store FOREIGN KEY (store_id) REFERENCES t_store(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE INDEX idx_order_user_time  ON t_order(user_id, order_time);
CREATE INDEX idx_order_store_time ON t_order(store_id, order_time);

-- -----------------------------
-- 6) ORDER_DETAIL (상세)
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_order_detail (
  d_id       BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id   BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity   INT NOT NULL DEFAULT 1,
  CONSTRAINT fk_detail_order FOREIGN KEY (order_id) REFERENCES t_order(o_id) ON DELETE CASCADE,
  CONSTRAINT fk_detail_product FOREIGN KEY (product_id) REFERENCES t_product(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_order_detail_order ON t_order_detail(order_id);

-- -----------------------------
-- 7) STAMP (적립 이력)
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_stamp (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    VARCHAR(50) NOT NULL,
  order_id   BIGINT NOT NULL,
  quantity   INT NOT NULL DEFAULT 1,
  created_at BIGINT NOT NULL,
  CONSTRAINT fk_stamp_user FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_stamp_order FOREIGN KEY (order_id) REFERENCES t_order(o_id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_stamp_user ON t_stamp(user_id);

-- -----------------------------
-- 8) COMMENT (리뷰)
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_comment (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    VARCHAR(50) NOT NULL,
  product_id BIGINT NOT NULL,
  rating     DECIMAL(2,1) NOT NULL DEFAULT 1.0,
  comment    VARCHAR(255),
  created_at BIGINT NOT NULL,
  updated_at BIGINT NULL,
  CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_comment_product FOREIGN KEY (product_id) REFERENCES t_product(id) ON DELETE CASCADE,
  UNIQUE KEY uk_comment_user_product (user_id, product_id)
) ENGINE=InnoDB;

CREATE INDEX idx_comment_product ON t_comment(product_id);

-- -----------------------------
-- 9) DEVICE_TOKEN (FCM 토큰)
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_device_token (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    VARCHAR(50) NOT NULL,
  token      VARCHAR(255) NOT NULL,
  platform   VARCHAR(20) NOT NULL DEFAULT 'ANDROID',
  created_at BIGINT NOT NULL,
  updated_at BIGINT NULL,
  CONSTRAINT fk_token_user FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
  UNIQUE KEY uk_user_token (user_id, token)
) ENGINE=InnoDB;

-- -----------------------------
-- 10) NOTICE (알림 저장)
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_notice (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id    VARCHAR(50) NOT NULL,
  title      VARCHAR(100),
  body       VARCHAR(255) NOT NULL,
  type       VARCHAR(20) NOT NULL DEFAULT 'INFO',
  is_read    TINYINT(1) NOT NULL DEFAULT 0,
  created_at BIGINT NOT NULL,
  is_deleted TINYINT(1) NOT NULL DEFAULT 0,
  CONSTRAINT fk_notice_user FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_notice_user_time ON t_notice(user_id, created_at);

-- -----------------------------
-- 11) NFC_TAG (태그 UID -> 매장/테이블)
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_nfc_tag (
  id         BIGINT AUTO_INCREMENT PRIMARY KEY,
  store_id   BIGINT NOT NULL,
  tag_uid    VARCHAR(100) NOT NULL,
  table_no   VARCHAR(30) NOT NULL,
  created_at BIGINT NOT NULL,
  CONSTRAINT fk_nfc_store FOREIGN KEY (store_id) REFERENCES t_store(id) ON DELETE CASCADE,
  UNIQUE KEY uk_tag_uid (tag_uid)
) ENGINE=InnoDB;

-- -----------------------------
-- 12) RESERVATION (예약)
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_reservation (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id     VARCHAR(50) NOT NULL,
  store_id    BIGINT NOT NULL,
  service     VARCHAR(50) NOT NULL,
  reserved_at BIGINT NOT NULL,
  status      VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
  memo        VARCHAR(255),
  created_at  BIGINT NOT NULL,
  CONSTRAINT fk_resv_user FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_resv_store FOREIGN KEY (store_id) REFERENCES t_store(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE INDEX idx_resv_user_time ON t_reservation(user_id, reserved_at);

-- 예약 아이템 테이블 생성
CREATE TABLE IF NOT EXISTS t_reservation_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    created_at BIGINT NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_reservation_id (reservation_id),
    CONSTRAINT fk_res_item_reservation FOREIGN KEY (reservation_id) REFERENCES t_reservation(id) ON DELETE CASCADE,
    CONSTRAINT fk_res_item_product FOREIGN KEY (product_id) REFERENCES t_product(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- -----------------------------
-- 13) RESERVATION_NOTIFICATION (예약 알림 스케줄)
-- -----------------------------
CREATE TABLE IF NOT EXISTS t_reservation_notification (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  reservation_id BIGINT NOT NULL,
  user_id VARCHAR(50) NOT NULL,

  send_at BIGINT NOT NULL,              -- epoch millis
  type VARCHAR(20) NOT NULL,            -- THREE_HOURS / TWO_HOURS / ONE_HOUR
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING / SENT / FAILED
  retry_count INT NOT NULL DEFAULT 0,

  sent_at BIGINT NULL,
  last_error VARCHAR(500) NULL,

  created_at BIGINT NOT NULL,
  updated_at BIGINT NOT NULL,

  INDEX idx_send_at_status (status, send_at),
  INDEX idx_user (user_id),
  INDEX idx_reservation (reservation_id),

  CONSTRAINT fk_resv_notif_reservation FOREIGN KEY (reservation_id) REFERENCES t_reservation(id) ON DELETE CASCADE,
  CONSTRAINT fk_resv_notif_user FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB;



-- -----------------------------
-- 초기 데이터 (Data Seeding)
-- -----------------------------

INSERT INTO t_user (id, name, pass, stamps) VALUES
('user01', '보호자01', 'pass01', 4),
('user02', '보호자02', 'pass02', 1),
('user03', '보호자03', 'pass03', 0),
('user04', '보호자04', 'pass04', 0),
('user05', '보호자05', 'pass05', 0),
('user06', '보호자06', 'pass06', 0),
('user07', '보호자07', 'pass07', 0),
('user08', '보호자08', 'pass08', 0),
('user09', '보호자09', 'pass09', 0)
ON DUPLICATE KEY UPDATE name=VALUES(name);

INSERT INTO t_store (name, type, phone, address, lat, lng, open_time, close_time) VALUES
('인동동물병원', 'HOSPITAL', '054-473-5175', '경북 구미시 인동북길 9', 36.104879, 128.421193, '10:00', '20:00'),
('사랑동물병원', 'HOSPITAL', '054-473-7080', '경북 구미시 인동북길 25', 36.103663, 128.422279, '10:00', '19:00'),
('베스트동물병원', 'HOSPITAL', '054-476-8274', '경북 구미시 인동남길 66', 36.100168, 128.424260, '09:00', '20:00'),
('다온동물병원', 'HOSPITAL', '0507-1426-0135', '경북 구미시 인동23길 2 1층', 36.096893, 128.429254, '10:00', '20:00'),
('구미JM동물메디컬센터', 'HOSPITAL', '0507-1420-0220', '경북 구미시 공단동 251', 36.102388, 128.384470, '10:00', '18:00'),
('폴리파크 진평점', 'SHOP', '054-475-5425', '경북 구미시 인동남길 50 폴리파크진평점', 36.101204, 128.423217, '00:00', '24:00'),
('포펫', 'SHOP', '0507-1318-7104', '경북 구미시 인동15길 17 502호', 36.100690, 128.426732, '00:00', '24:00'),
('아지트펫샵', 'SHOP', '0507-1436-8779', '경북 구미시 인동20길 35 도하빌딩 아지트', 36.095795, 128.424287, '10:00', '19:00'),
('구미TOP동물의료센터', 'HOSPITAL', '054-443-7582', '경상북도 구미시 도량동 야은로 387', 36.137820, 128.325551, '00:00', '24:00');



INSERT INTO t_product (name, type, price, img) VALUES
('대형견 사료 퍼피 10kg', 'food', 88500, 'large_dog_puppy.png'),
('대형견 사료 어덜트 10kg', 'food', 90700, 'large_dog_adult.png'),
('소형견 사료 퍼피 3kg', 'food', 39900, 'small_dog_puppy.png'),
('소형견 사료 어덜트 3kg', 'food', 41800, 'small_dog_adult.png'),
('소형견 사료 시니어 3kg', 'food', 41800, 'small_dog_senior.png'),
('고양이 사료 4kg', 'food', 61500, 'cat.png'),
('고양이 사료 어덜트 3.5kg', 'food', 54800, 'cat_adult.png'),
('고양이 사료 시니어 4kg', 'food', 65500, 'cat_senior.png'),
('사슴고기 져키 10봉', 'snack', 19800, 'deer_snack.png'),
('말고기 육포 10봉', 'snack', 9920, 'horse_snack.png'),
('명태칩스 10봉', 'snack', 24800, 'pollack_snack.png'),
('소고기볼 10봉', 'snack', 19800, 'cow_snack.png');

INSERT INTO t_comment (user_id, product_id, rating, comment, created_at) VALUES
('user01', 1, 5.0, '우리집 댕댕이가 환장하고 먹어요! 🐶 사료 냄새도 안 나고 좋습니다.', 1702950000000),
('user02', 1, 4.5, '배송도 빠르고 포장도 꼼꼼하네요. 재구매 의사 있습니다.', 1702960000000),
('user03', 1, 3.5, '기호성은 좋은데 가격이 조금 비싼 감이 있네요 ㅠㅠ', 1702970000000),
('user04', 2, 5.0, '항상 먹이던 거라 믿고 주문합니다.', 1702980000000),
('user05', 6, 5.0, '주인님(고양이)이 이것만 드십니다.. 츄르보다 더 좋아해요', 1702990000000),
('user01', 6, 4.0, '입맛 까다로운 냥이인데 잘 먹어서 다행이에요.', 1703000000000),
('user06', 9, 4.5, '훈련용 간식으로 딱입니다! 크기도 적당해요.', 1703010000000),
('user02', 9, 5.0, '강아지가 봉지 소리만 나면 달려옵니다 ㅋㅋ', 1703020000000);

-- 이제 t_pet 테이블이 제대로 만들어졌으므로 아래 데이터도 정상 입력됩니다.
INSERT INTO t_pet (owner_id, name, type, breed, age, weight, health_issue) VALUES 
('user01', '몽이', 'DOG', '포메라니안', 3, 5.2, '슬개골 탈구 초기'),
('user02', '냥이', 'CAT', '코리안 숏헤어', 2, 4.0, '특이사항 없음'),
('user03', '백구', 'DOG', '진돗개', 5, 18.5, '특이사항 없음'),
('user04', '루비', 'CAT', '먼치킨', 1, 3.1, '특이사항 없음');