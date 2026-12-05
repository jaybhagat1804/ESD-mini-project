-- =====================================================================
-- Academic ERP - Slice 8.4 Placement Add Offer
-- alter_tables.sql : foreign key constraints
-- Run after create_tables.sql
-- =====================================================================

USE academic_erp;

-- employee belongs to a department (department cannot be deleted while it has employees)
ALTER TABLE employees
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department_id) REFERENCES departments (department_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

-- offer belongs to an organisation (organisation cannot be deleted while it has offers)
ALTER TABLE placement
    ADD CONSTRAINT fk_placement_organisation
        FOREIGN KEY (organisation_id) REFERENCES organisations (id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

-- filters live and die with their offer
ALTER TABLE placement_filter
    ADD CONSTRAINT fk_placement_filter_placement
        FOREIGN KEY (placement_id) REFERENCES placement (id)
        ON UPDATE CASCADE ON DELETE CASCADE;

-- deleting a domain / specialisation used by an offer is blocked,
-- otherwise the offer would silently become open to everyone
ALTER TABLE placement_filter
    ADD CONSTRAINT fk_placement_filter_domain
        FOREIGN KEY (domain_id) REFERENCES domains (domain_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

ALTER TABLE placement_filter
    ADD CONSTRAINT fk_placement_filter_specialisation
        FOREIGN KEY (specialisation_id) REFERENCES specialisation (specialisation_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;
