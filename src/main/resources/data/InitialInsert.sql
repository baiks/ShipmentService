-- =====================================================
-- 1. INSERT CARRIERS
-- =====================================================

-- UPS Carrier (REST API)
INSERT INTO carriers (carrier_code, carrier_name, description, connection_type, is_active, priority, created_at, updated_at)
VALUES (
    'UPS',
    'United Parcel Service',
    'UPS is a global leader in logistics, offering a broad range of solutions including package and freight transportation',
    'REST_API',
    true,
    10,
    NOW(),
    NOW()
);

-- DHL Carrier (REST API)
INSERT INTO carriers (carrier_code, carrier_name, description, connection_type, is_active, priority, created_at, updated_at)
VALUES (
    'DHL',
    'DHL Express',
    'DHL Express is a division of the German logistics company Deutsche Post DHL providing international courier, parcel, and express mail services',
    'REST_API',
    true,
    20,
    NOW(),
    NOW()
);

-- PostNL Carrier (SFTP)
INSERT INTO carriers (carrier_code, carrier_name, description, connection_type, is_active, priority, created_at, updated_at)
VALUES (
    'POSTNL',
    'PostNL',
    'PostNL is the postal service provider in the Netherlands, offering mail and parcel delivery services',
    'SFTP',
    true,
    30,
    NOW(),
    NOW()
);

-- =====================================================
-- 2. INSERT REST API CONFIGURATIONS
-- =====================================================

-- UPS REST API Configuration
INSERT INTO carrier_rest_configs (
    carrier_id,
    config_name,
    base_url,
    shipment_endpoint,
    tracking_endpoint,
    auth_type,
    api_key,
    auth_username,
    auth_password,
    bearer_token,
    oauth_client_id,
    oauth_client_secret,
    oauth_token_url,
    custom_headers,
    timeout_seconds,
    retry_attempts,
    is_active,
    created_at,
    updated_at
)
VALUES (
    (SELECT id FROM carriers WHERE carrier_code = 'UPS'),
    'UPS Production API',
    'https://onlinetools.ups.com/api',
    '/shipments/v1/ship',
    '/track/v1/details/{trackingNumber}',
    'OAUTH2',
    NULL,
    NULL,
    NULL,
    NULL,
    'your_ups_client_id',
    'your_ups_client_secret',
    'https://onlinetools.ups.com/security/v1/oauth/token',
    '{"Content-Type": "application/json", "transId": "string", "transactionSrc": "testing"}',
    45,
    3,
    true,
    NOW(),
    NOW()
);

-- DHL REST API Configuration
INSERT INTO carrier_rest_configs (
    carrier_id,
    config_name,
    base_url,
    shipment_endpoint,
    tracking_endpoint,
    auth_type,
    api_key,
    auth_username,
    auth_password,
    bearer_token,
    oauth_client_id,
    oauth_client_secret,
    oauth_token_url,
    custom_headers,
    timeout_seconds,
    retry_attempts,
    is_active,
    created_at,
    updated_at
)
VALUES (
    (SELECT id FROM carriers WHERE carrier_code = 'DHL'),
    'DHL Express API',
    'https://express.api.dhl.com',
    '/mydhlapi/shipments',
    '/mydhlapi/shipments/{shipmentTrackingNumber}/tracking',
    'BASIC',
    NULL,
    'your_dhl_api_username',
    'your_dhl_api_password',
    NULL,
    NULL,
    NULL,
    NULL,
    '{"Content-Type": "application/json", "Accept": "application/json"}',
    60,
    3,
    true,
    NOW(),
    NOW()
);

-- =====================================================
-- 3. INSERT SFTP CONFIGURATION
-- =====================================================

-- PostNL SFTP Configuration
INSERT INTO carrier_sftp_configs (
    carrier_id,
    config_name,
    host,
    port,
    username,
    password,
    remote_path,
    download_path,
    file_name_pattern,
    connection_type,
    private_key_path,
    connection_timeout,
    session_timeout,
    is_active,
    created_at,
    updated_at
)
VALUES (
    (SELECT id FROM carriers WHERE carrier_code = 'POSTNL'),
    'PostNL SFTP Production',
    'sftp.postnl.nl',
    22,
    'your_postnl_username',
    'your_postnl_password',
    '/outbound/shipments',
    '/var/shipment-service/downloads/postnl',
    'POSTNL_SHIPMENT_*.csv',
    'PASSWORD',
    NULL,
    30000,
    60000,
    true,
    NOW(),
    NOW()
);

-- =====================================================
-- ALTERNATIVE: Using PASSWORD_AND_KEY for PostNL
-- =====================================================

-- PostNL SFTP Configuration with Private Key
INSERT INTO carrier_sftp_configs (
    carrier_id,
    config_name,
    host,
    port,
    username,
    password,
    remote_path,
    download_path,
    file_name_pattern,
    connection_type,
    private_key_path,
    connection_timeout,
    session_timeout,
    is_active,
    created_at,
    updated_at
)
VALUES (
    (SELECT id FROM carriers WHERE carrier_code = 'POSTNL'),
    'PostNL SFTP with Key',
    'sftp.postnl.nl',
    22,
    'your_postnl_username',
    'your_postnl_password',
    '/outbound/shipments',
    '/var/shipment-service/downloads/postnl',
    'POSTNL_SHIPMENT_*.csv',
    'PASSWORD_AND_KEY',
    '/etc/shipment-service/keys/postnl_private_key.pem',
    30000,
    60000,
    true,
    NOW(),
    NOW()
);
