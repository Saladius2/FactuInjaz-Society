CREATE TABLE IF NOT EXISTS supplier (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    address VARCHAR(500),
    city VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    phone VARCHAR(50),
    fax VARCHAR(50),
    email VARCHAR(255),
    ice VARCHAR(50),
    identifiant_fiscal VARCHAR(50),
    registre_commerce VARCHAR(50),
    contact_person VARCHAR(255),
    contact_phone VARCHAR(50),
    bank_name VARCHAR(255),
    rib VARCHAR(50),
    notes TEXT,
    active BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

CREATE INDEX idx_supplier_name ON supplier (name);
CREATE INDEX idx_supplier_active ON supplier (active);
