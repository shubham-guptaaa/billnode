CREATE SCHEMA IF NOT EXISTS app;

CREATE OR REPLACE FUNCTION app.current_tenant_id()
RETURNS UUID
LANGUAGE SQL
STABLE
AS $$
SELECT NULLIF(
               current_setting('app.current_tenant', true),
               ''
       )::UUID;
$$;

GRANT USAGE ON SCHEMA app TO billnode_app;

GRANT EXECUTE ON FUNCTION app.current_tenant_id()
TO billnode_app;