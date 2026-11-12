BEGIN;
CREATE TABLE seller_application (
    id BIGINT NOT NULL AUTO_INCREMENT,
    applicant_user_id BIGINT NOT NULL,
    shop_name VARCHAR(150) NOT NULL,
    business_contact VARCHAR(255) NOT NULL,
    description VARCHAR(1000) NULL,
    status VARCHAR(20) NOT NULL,
    submitted_at DATETIME(6) NOT NULL,
    reviewed_by_user_id BIGINT NULL,
    reviewed_at DATETIME(6) NULL,
    rejection_reason VARCHAR(1000) NULL,
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    INDEX idx_seller_application_applicant (applicant_user_id),
    INDEX idx_seller_application_status_submitted (status, submitted_at),
    CONSTRAINT fk_seller_application_applicant
        FOREIGN KEY (applicant_user_id) REFERENCES user_account (id),
    CONSTRAINT fk_seller_application_reviewer
        FOREIGN KEY (reviewed_by_user_id) REFERENCES user_account (id),
    CONSTRAINT chk_seller_application_status
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);
COMMIT;