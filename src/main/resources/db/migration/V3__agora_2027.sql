-- Nouveau sondage : préparation de la première Agora (janvier 2027).
-- Remplace complètement le sondage « vacances d'été » : ses réponses sont supprimées.
DELETE FROM survey_response;
ALTER TABLE survey_response DROP COLUMN IF EXISTS away_weeks;

ALTER TABLE survey_response
    ADD COLUMN join_reasons TEXT,
    ADD COLUMN welcome_score INTEGER,
    ADD COLUMN welcome_comment TEXT,
    ADD COLUMN shopping_share TEXT,
    ADD COLUMN elsewhere_products TEXT,
    ADD COLUMN shopping_levers TEXT,
    ADD COLUMN shopping_levers_other TEXT,
    ADD COLUMN service_score INTEGER,
    ADD COLUMN service_supported TEXT,
    ADD COLUMN service_tasks_accessible TEXT,
    ADD COLUMN service_improvements TEXT,
    ADD COLUMN info_channel TEXT,
    ADD COLUMN info_channel_other TEXT,
    ADD COLUMN final_remarks TEXT;
