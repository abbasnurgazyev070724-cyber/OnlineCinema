MERGE INTO viewers KEY(login) VALUES ('viewer'), ('guest');
INSERT INTO movies (id,title,release_year,rating,price,genre,clip)
SELECT * FROM (VALUES
 (1,'За горизонтом',2026,9.2,350,'Драма',1),
 (2,'Тихая орбита',2025,8.7,300,'Фантастика',2),
 (3,'Окна на запад',2024,8.1,250,'Драма',3),
 (4,'Спутник',2026,8.9,400,'Фантастика',4),
 (5,'Синий час',2023,8.4,200,'Путешествия',5),
 (6,'Последний рейс',2025,8.6,320,'Драма',6)
) WHERE NOT EXISTS (SELECT 1 FROM seed_history WHERE version_id=1);
MERGE INTO seed_history KEY(version_id) VALUES (1);
