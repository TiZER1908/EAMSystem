CREATE TABLE requests (
	id BIGSERIAL PRIMARY KEY,
	asset_id BIGINT NOT NULL,
	author_id BIGINT NOT NULL,
	description TEXT NOT NULL,
	priority VARCHAR(20) NOT NULL,
	status VARCHAR(20) NOT NULL,
	rejection_reason TEXT NULL,
	is_deleted BOOLEAN NOT NULL DEFAULT false,
	deleted_at TIMESTAMP NULL,
	deleted_by BIGINT NULL,
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	CONSTRAINT check_priority
		CHECK (priority IN (
			'LOW', 
			'NORMAL', 
			'HIGH', 
			'CRITICAL'
		)),
	CONSTRAINT check_status
		CHECK (status IN (
			'NEW', 
			'ACCEPTED', 
			'IN_PROGRESS', 
			'CLOSED', 
			'REJECTED', 
			'CANCELLED'
		)),
	CONSTRAINT fk_asset_id 
        FOREIGN KEY (asset_id) 
        REFERENCES assets (id)
        ON DELETE RESTRICT, 
    CONSTRAINT fk_author_id 
        FOREIGN KEY (author_id) 
        REFERENCES users (id)
        ON DELETE RESTRICT,
	CONSTRAINT fk_deleted_by 
        FOREIGN KEY (deleted_by) 
        REFERENCES users (id)
        ON DELETE RESTRICT
);