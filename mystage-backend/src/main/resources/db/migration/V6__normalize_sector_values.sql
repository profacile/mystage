UPDATE internships
SET sector = 'Informatique / IT'
WHERE sector IS NOT NULL
  AND lower(trim(sector)) IN (
      'it',
      'ict',
      'informatique',
      'informatique / it',
      'software',
      'developpement',
      'développement'
  );

UPDATE internships
SET sector = 'Comptabilite / Finance'
WHERE sector IS NOT NULL
  AND lower(trim(sector)) IN (
      'finance',
      'comptabilite',
      'comptabilité',
      'comptable',
      'accounting',
      'comptabilite / finance',
      'comptabilité / finance'
  );

UPDATE internships
SET sector = 'Marketing / Communication'
WHERE sector IS NOT NULL
  AND lower(trim(sector)) IN ('marketing', 'communication', 'marketing / communication');

UPDATE internships
SET sector = 'Vente / Commerce'
WHERE sector IS NOT NULL
  AND lower(trim(sector)) IN ('vente', 'commerce', 'commercial', 'vente / commerce');

UPDATE internships
SET sector = 'Administration / Secretariat'
WHERE sector IS NOT NULL
  AND lower(trim(sector)) IN (
      'administration',
      'secretariat',
      'secrétariat',
      'administration / secretariat',
      'administration / secrétariat'
  );

UPDATE internships
SET sector = 'Logistique / Supply chain'
WHERE sector IS NOT NULL
  AND lower(trim(sector)) IN ('logistique', 'supply chain', 'logistique / supply chain');

UPDATE internships
SET sector = 'Ingenierie / Technique'
WHERE sector IS NOT NULL
  AND lower(trim(sector)) IN (
      'ingenierie',
      'ingénierie',
      'technique',
      'ingenierie / technique',
      'ingénierie / technique'
  );

UPDATE companies
SET sector = 'Informatique / IT'
WHERE sector IS NOT NULL
  AND lower(trim(sector)) IN ('it', 'ict', 'informatique', 'informatique / it', 'software');

UPDATE companies
SET sector = 'Comptabilite / Finance'
WHERE sector IS NOT NULL
  AND lower(trim(sector)) IN (
      'finance',
      'comptabilite',
      'comptabilité',
      'comptable',
      'accounting',
      'comptabilite / finance',
      'comptabilité / finance'
  );
