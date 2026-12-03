DROP TABLE IF EXISTS votes;
DROP TABLE IF EXISTS candidates;
DROP TABLE IF EXISTS polls;

CREATE TABLE polls (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    owner_name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE candidates (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    poll_id BIGINT NOT NULL REFERENCES polls(id) ON DELETE CASCADE,
    name VARCHAR(150) NOT NULL,
    votes_count INT NOT NULL DEFAULT 0
);

CREATE TABLE votes (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    poll_id BIGINT NOT NULL REFERENCES polls(id) ON DELETE CASCADE,
    candidate_id BIGINT NOT NULL REFERENCES candidates(id) ON DELETE CASCADE,
    voter_name VARCHAR(100) NOT NULL,
    voted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_poll_voter UNIQUE (poll_id, voter_name)
);

INSERT INTO polls (title, owner_name, active) VALUES
    ('Яка мова краща?', 'Артем', TRUE),
    ('Куди йдемо після пар?', 'Ваня', FALSE),
    ('Улюблений фреймворк Java?', 'Діма', TRUE);

INSERT INTO candidates (poll_id, name, votes_count) VALUES
    (1, 'Java', 2),
    (1, 'Python', 1),
    (1, 'C++', 0),
    (2, 'На Поляну', 3),
    (2, 'Додому', 1),
    (3, 'Spring Boot', 5),
    (3, 'Quarkus', 1);

INSERT INTO votes (poll_id, candidate_id, voter_name) VALUES
    (1, 1, 'Артем'),
    (1, 1, 'Діма'),
    (1, 2, 'Ваня');