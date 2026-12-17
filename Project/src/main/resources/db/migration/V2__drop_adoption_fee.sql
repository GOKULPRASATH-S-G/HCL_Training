ALTER TABLE public.pet DROP CONSTRAINT IF EXISTS chk_pet_adoption_fee;
ALTER TABLE public.pet DROP COLUMN IF EXISTS adoption_fee;
