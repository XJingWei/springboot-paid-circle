CREATE TABLE IF NOT EXISTS memberships (
  reader VARCHAR(16), club VARCHAR(16), until_ms BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY(reader,club)
);
CREATE TABLE IF NOT EXISTS orders (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  reader VARCHAR(16) NOT NULL, club VARCHAR(16) NOT NULL, token VARCHAR(64) NOT NULL,
  cents INT NOT NULL, confirmed BOOLEAN NOT NULL DEFAULT FALSE,
  UNIQUE(reader, club, token),
  FOREIGN KEY(reader,club) REFERENCES memberships(reader,club)
);
INSERT INTO memberships(reader,club)
SELECT reader,club FROM (VALUES ('lin'),('yu')) AS readers(reader)
CROSS JOIN (VALUES ('photo'),('writing')) AS clubs(club)
WHERE NOT EXISTS (SELECT 1 FROM memberships m WHERE m.reader=readers.reader AND m.club=clubs.club);
