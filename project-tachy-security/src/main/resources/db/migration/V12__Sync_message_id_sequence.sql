-- Resynchronize the message_id_seq sequence with the actual max ID in the messages table.
-- This prevents "duplicate key" errors when the sequence is out of sync with manually inserted data.
SELECT setval('messages_id_seq', (SELECT MAX(id) FROM messages), true); 