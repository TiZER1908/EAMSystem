CREATE TABLE spare_parts (
	id BIGSERIAL PRIMARY KEY,
	name VARCHAR(255) NOT NULL,
	article VARCHAR(100) NULL,
	category_id BIGINT NULL,
	unit_id BIGINT NULL,
	stock_quantity INT NOT NULL DEFAULT 0,
	status VARCHAR(20) NOT NULL,
	is_deleted BOOLEAN NOT NULL DEFAULT false,
	deleted_at TIMESTAMP NULL,
	deleted_by BIGINT NULL,
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	CONSTRAINT check_status
		CHECK (status IN (
			'ACTIVE', 
			'ARCHIVED'
		)),
	CONSTRAINT fk_category_id 
        FOREIGN KEY (category_id) 
        REFERENCES spare_part_categories (id)
        ON DELETE RESTRICT, 
    CONSTRAINT fk_unit_id
        FOREIGN KEY (unit_id) 
        REFERENCES units (id)
        ON DELETE RESTRICT 
);

CREATE TABLE work_order_spare_parts (
	id BIGSERIAL PRIMARY KEY,
	work_order_id BIGINT NOT NULL,
	spare_part_id BIGINT NOT NULL,
	planned_quantity INT NULL,
	actual_quantity INT NULL,
	is_planned BOOLEAN NOT NULL DEFAULT true,
	is_deleted BOOLEAN NOT NULL DEFAULT false,
	deleted_at TIMESTAMP NULL,
	deleted_by BIGINT NULL,
	CONSTRAINT fk_work_order_id
        FOREIGN KEY (work_order_id) 
        REFERENCES work_orders (id)
        ON DELETE RESTRICT, 
    CONSTRAINT fk_spare_part_id
        FOREIGN KEY (spare_part_id) 
        REFERENCES spare_parts (id)
        ON DELETE RESTRICT
);