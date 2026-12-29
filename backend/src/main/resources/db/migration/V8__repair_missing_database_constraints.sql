-- V8: Repair constraints missing from the database.

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_campaign_round_campaign' AND conrelid = 'public.campaign_rounds'::regclass) THEN
        ALTER TABLE public.campaign_rounds
        ADD CONSTRAINT fk_campaign_round_campaign
        FOREIGN KEY (campaign_id) REFERENCES public.campaigns(id);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_winner_round' AND conrelid = 'public.winners'::regclass) THEN
        ALTER TABLE public.winners
        ADD CONSTRAINT fk_winner_round
        FOREIGN KEY (round_id) REFERENCES public.campaign_rounds(id);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_winner_campaign' AND conrelid = 'public.winners'::regclass) THEN
        ALTER TABLE public.winners
        ADD CONSTRAINT fk_winner_campaign
        FOREIGN KEY (campaign_id) REFERENCES public.campaigns(id);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_winner_participation' AND conrelid = 'public.winners'::regclass) THEN
        ALTER TABLE public.winners
        ADD CONSTRAINT fk_winner_participation
        FOREIGN KEY (participation_id) REFERENCES public.participations(id);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_winner_user' AND conrelid = 'public.winners'::regclass) THEN
        ALTER TABLE public.winners
        ADD CONSTRAINT fk_winner_user
        FOREIGN KEY (user_id) REFERENCES public.users(id);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_winner_payment' AND conrelid = 'public.winners'::regclass) THEN
        ALTER TABLE public.winners
        ADD CONSTRAINT fk_winner_payment
        FOREIGN KEY (payment_id) REFERENCES public.payments(id);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uq_winner_per_round' AND conrelid = 'public.winners'::regclass) THEN
        ALTER TABLE public.winners
        ADD CONSTRAINT uq_winner_per_round UNIQUE (round_id);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uq_winner_participation' AND conrelid = 'public.winners'::regclass) THEN
        ALTER TABLE public.winners
        ADD CONSTRAINT uq_winner_participation UNIQUE (participation_id);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uq_winner_payment' AND conrelid = 'public.winners'::regclass) THEN
        ALTER TABLE public.winners
        ADD CONSTRAINT uq_winner_payment UNIQUE (payment_id);
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'uq_payment_participation' AND conrelid = 'public.payments'::regclass) THEN
        ALTER TABLE public.payments
        ADD CONSTRAINT uq_payment_participation UNIQUE (participation_id);
    END IF;
END $$;