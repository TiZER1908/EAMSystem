CREATE TABLE work_orders (
	id BIGSERIAL PRIMARY KEY,
	request_id BIGINT NULL,
	asset_id BIGINT NOT NULL,
	master_id BIGINT NOT NULL,
	technician_id BIGINT NULL,
	status VARCHAR(20) NOT NULL,
	planned_start_date DATE NULL,
	planned_end_date DATE NULL,
	actual_start_date TIMESTAMP NULL,
	actual_end_date TIMESTAMP NULL,
	cancel_reason TEXT NULL,
	is_deleted BOOLEAN NOT NULL DEFAULT false,
	deleted_at TIMESTAMP NULL,
	deleted_by BIGINT NULL,
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	CONSTRAINT check_status
		CHECK (status IN (
			'DRAFT', 
			'ASSIGNED', 
			'IN_PROGRESS', 
			'COMPLETED', 
			'CLOSED', 
			'CANCELLED'
		)),
	CONSTRAINT fk_request_id 
        FOREIGN KEY (request_id) 
        REFERENCES requests (id)
        ON DELETE RESTRICT, 
    CONSTRAINT fk_asset_id 
        FOREIGN KEY (asset_id) 
        REFERENCES assets (id)
        ON DELETE RESTRICT, 
    CONSTRAINT fk_master_id
        FOREIGN KEY (master_id) 
        REFERENCES users (id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_technician_id
        FOREIGN KEY (technician_id) 
        REFERENCES users (id)
        ON DELETE RESTRICT,
	CONSTRAINT fk_deleted_by 
        FOREIGN KEY (deleted_by) 
        REFERENCES users (id)
        ON DELETE RESTRICT
);

CREATE UNIQUE INDEX uq_work_orders_request_id_active 
ON work_orders (request_id) 
WHERE is_deleted = false AND request_id IS NOT NULL;