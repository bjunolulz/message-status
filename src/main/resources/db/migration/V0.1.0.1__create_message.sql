CREATE SEQUENCE message_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE message (
    id         BIGINT PRIMARY KEY,
    message    VARCHAR(255) NOT NULL,
    sender     VARCHAR(255) NOT NULL,
    receiver   VARCHAR(255) NOT NULL,
    doc_type   VARCHAR(25)  NOT NULL,
    status     VARCHAR(25)  NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);
