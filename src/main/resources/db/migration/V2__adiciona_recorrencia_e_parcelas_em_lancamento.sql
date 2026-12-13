-- Campo "pago" saiu da entidade Lancamento
ALTER TABLE lancamento DROP COLUMN pago;

-- data_vencimento passa a se chamar data_pagamento e vira obrigatória
ALTER TABLE lancamento RENAME COLUMN data_vencimento TO data_pagamento;
UPDATE lancamento SET data_pagamento = criado_em::date WHERE data_pagamento IS NULL;
ALTER TABLE lancamento ALTER COLUMN data_pagamento SET NOT NULL;

-- recorrencia obrigatória; linhas antigas viram AVULSA
ALTER TABLE lancamento ADD COLUMN recorrencia character varying(255) NOT NULL DEFAULT 'AVULSA';
ALTER TABLE lancamento ALTER COLUMN recorrencia DROP DEFAULT;
ALTER TABLE lancamento ADD CONSTRAINT lancamento_recorrencia_check
    CHECK (recorrencia IN ('AVULSA', 'FIXA', 'PARCELADA'));

-- numero_parcelas: obrigatório (1 a 24) só quando PARCELADA; nulo nos demais casos
ALTER TABLE lancamento ADD COLUMN numero_parcelas integer;
ALTER TABLE lancamento ADD CONSTRAINT lancamento_numero_parcelas_check
    CHECK (
        (recorrencia = 'PARCELADA' AND numero_parcelas BETWEEN 1 AND 24)
        OR (recorrencia <> 'PARCELADA' AND numero_parcelas IS NULL)
    );
