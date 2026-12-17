-- 同一本书有两份可以借出。约束是最后一道保护，扣减的条件见图书映射.take。
CREATE TABLE books (
    id INT PRIMARY KEY,
    title VARCHAR(80) NOT NULL,
    available INT NOT NULL CHECK (available >= 0)
);

-- 练习只保留当前借阅。同一本书不接受同一读者的第二次借阅。
CREATE TABLE loans (
    book_id INT NOT NULL,
    reader VARCHAR(32) NOT NULL,
    PRIMARY KEY (book_id, reader)
);

-- 外键阻止出现没有对应图书的借阅记录。
ALTER TABLE loans ADD CONSTRAINT fk_books FOREIGN KEY (book_id) REFERENCES books(id);

INSERT INTO books VALUES (1, 'Java', 2);
