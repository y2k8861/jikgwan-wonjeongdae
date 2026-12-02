INSERT INTO stadiums (id, name, city) VALUES
    (1, '잠실야구장', '서울'),
    (2, '고척스카이돔', '서울'),
    (3, '인천SSG랜더스필드', '인천'),
    (4, '수원KT위즈파크', '수원'),
    (5, '대전한화생명볼파크', '대전'),
    (6, '대구삼성라이온즈파크', '대구'),
    (7, '광주기아챔피언스필드', '광주'),
    (8, '사직야구장', '부산'),
    (9, '창원NC파크', '창원');
SELECT setval('stadiums_id_seq', 9);

INSERT INTO teams (code, name, home_stadium_id) VALUES
    ('LG', 'LG 트윈스', 1),
    ('DOOSAN', '두산 베어스', 1),
    ('KIWOOM', '키움 히어로즈', 2),
    ('SSG', 'SSG 랜더스', 3),
    ('KT', 'KT 위즈', 4),
    ('HANWHA', '한화 이글스', 5),
    ('SAMSUNG', '삼성 라이온즈', 6),
    ('KIA', 'KIA 타이거즈', 7),
    ('LOTTE', '롯데 자이언츠', 8),
    ('NC', 'NC 다이노스', 9);

-- 거래와 외부 연락을 막는 기본 금칙어. 관리자 API로 바꿀 수 있습니다.
INSERT INTO banned_words (word, action) VALUES
    ('양도', 'BLOCK'),
    ('판매', 'BLOCK'),
    ('웃돈', 'BLOCK'),
    ('계좌', 'BLOCK'),
    ('오픈채팅', 'BLOCK'),
    ('카톡아이디', 'BLOCK'),
    ('시발', 'MASK'),
    ('병신', 'MASK');
