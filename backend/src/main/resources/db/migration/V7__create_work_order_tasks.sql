CREATE TABLE work_order_tasks (
	id BIGSERIAL PRIMARY KEY,
	work_order_id BIGINT NOT NULL,
	name VARCHAR(255) NOT NULL,
	volume VARCHAR(100) NULL,
	is_completed BOOLEAN NOT NULL DEFAULT false,
	completed_at TIMESTAMP NULL,
	sort_order INT NOT NULL,
	is_deleted BOOLEAN NOT NULL DEFAULT false,
	deleted_at TIMESTAMP NULL,
	deleted_by BIGINT NULL,
	CONSTRAINT fk_work_order_id
        FOREIGN KEY (work_order_id) 
        REFERENCES work_orders (id)
        ON DELETE RESTRICT
);