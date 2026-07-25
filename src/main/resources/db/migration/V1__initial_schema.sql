create table claim_documents (
    deleted bit not null,
    claim_id bigint not null,
    created_at datetime(6),
    id bigint not null auto_increment,
    modified_at datetime(6),
    created_by varchar(255),
    document_url varchar(255),
    modified_by varchar(255),
    document_type enum ('INVOICE','MEDICAL_BILL','POLICE_REPORT') not null,
    primary key (id)
) engine=InnoDB;

create table claims (
    claim_amount decimal(38,2) not null,
    deleted bit not null,
    status integer not null,
    created_at datetime(6),
    id bigint not null auto_increment,
    modified_at datetime(6),
    description varchar(1000),
    claimant_name varchar(255) not null,
    created_by varchar(255),
    modified_by varchar(255),
    policy_number varchar(255),
    claim_type enum ('AUTO','HEALTH','PROPERTY') not null,
    primary key (id)
) engine=InnoDB;

create table policy (
    total_claims integer,
    id bigint not null auto_increment,
    policy_number varchar(255),
    primary key (id)
) engine=InnoDB;

create index idx_claim_docs_claim_deleted
   on claim_documents (claim_id, deleted);

create index idx_claims_deleted_modified
   on claims (deleted, modified_at desc);

alter table claims
   add constraint FK2_policyNo_of_C_unique unique (policy_number);

alter table claim_documents
   add constraint FK1_claimId_of_CD_ref_claims_id
   foreign key (claim_id)
   references claims (id);
