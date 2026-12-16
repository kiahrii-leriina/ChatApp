CREATE TABLE users (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       created_at TIMESTAMP NOT NULL
);

CREATE TABLE chat_messages (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               sender_id BIGINT NOT NULL,
                               receiver_id BIGINT NOT NULL,
                               conversation_id VARCHAR(100) NOT NULL,
                               content VARCHAR(1000) NOT NULL,
                               sent_at TIMESTAMP NOT NULL,

                               CONSTRAINT fk_sender
                                   FOREIGN KEY (sender_id)
                                       REFERENCES users(id),

                               CONSTRAINT fk_receiver
                                   FOREIGN KEY (receiver_id)
                                       REFERENCES users(id)
);