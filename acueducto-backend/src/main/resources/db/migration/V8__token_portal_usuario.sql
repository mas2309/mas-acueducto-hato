-- Token del portal del usuario. El QR del recibo impreso lleva a /portal/{token}, donde el usuario
-- consulta su historial de facturas y las descarga sin iniciar sesión. Es aleatorio para que nadie
-- pueda llegar al de otro usuario cambiando un número en el enlace.
ALTER TABLE acueducto.usuarios ADD COLUMN IF NOT EXISTS token_portal VARCHAR(36);

UPDATE acueducto.usuarios SET token_portal = gen_random_uuid()::text WHERE token_portal IS NULL;

ALTER TABLE acueducto.usuarios ALTER COLUMN token_portal SET NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uk_usuarios_token_portal ON acueducto.usuarios(token_portal);
