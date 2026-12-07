INSERT INTO message (id, message, sender, receiver, doc_type, status, created_at)
VALUES (nextval('message_seq'), 'UNH+1+INVOIC:D:96A:UN', 'ACME_GMBH', 'RETAIL_AG', 'INVOICE', 'RECEIVED', TIMESTAMP WITH TIME ZONE '2026-12-05 09:00:00+00');

INSERT INTO message (id, message, sender, receiver, doc_type, status, created_at)
VALUES (nextval('message_seq'), 'UNH+1+ORDERS:D:96A:UN', 'RETAIL_AG', 'ACME_GMBH', 'ORDER', 'SENT', TIMESTAMP WITH TIME ZONE '2026-12-05 09:01:00+00');

INSERT INTO message (id, message, sender, receiver, doc_type, status, created_at)
VALUES (nextval('message_seq'), 'UNH+1+INVOIC:D:96A:UN', 'BETA_KG', 'RETAIL_AG', 'INVOICE', 'FAILED', TIMESTAMP WITH TIME ZONE '2026-12-05 09:02:00+00');
