-- V9 only creates the conversation tables when they do not already exist.
-- Older installations may therefore retain a short ContentText column and
-- fail when an AI response is longer than that legacy limit.
ALTER TABLE AiMessage
    MODIFY COLUMN ContentText LONGTEXT NULL;

ALTER TABLE UserMessage
    MODIFY COLUMN ContentText LONGTEXT NULL;
