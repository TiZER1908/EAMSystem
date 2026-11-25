CREATE TABLE assets (
	id BIGSERIAL PRIMARY KEY,
	inventory_number VARCHAR(50) UNIQUE NOT NULL,
	name VARCHAR(255) NOT NULL,
	asset_type_id BIGINT NOT NULL,
	model VARCHAR(255) NULL,
	serial_number VARCHAR(100) NULL,
	commission_date DATE NULL,
	location_id BIGINT NOT NULL,
	responsible_user_id BIGINT NULL,
	status VARCHAR(20) NOT NULL,
	is_deleted BOOLEAN NOT NULL DEFAULT false,
	deleted_at TIMESTAMP NULL,
	deleted_by BIGINT NULL,
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	CONSTRAINT fk_asset_type_id 
        FOREIGN KEY (asset_type_id) 
        REFERENCES asset_types (id)
        ON DELETE RESTRICT, 
    CONSTRAINT fk_location_id 
        FOREIGN KEY (location_id) 
        REFERENCES locations (id)
        ON DELETE RESTRICT, 
	CONSTRAINT fk_responsible_user_id 
        FOREIGN KEY (responsible_user_id) 
        REFERENCES users (id)
        ON DELETE RESTRICT, 
	CONSTRAINT fk_deleted_by 
        FOREIGN KEY (deleted_by) 
        REFERENCES users (id)
        ON DELETE RESTRICT  
);